/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.utils.CommonUtil;
import org.springblade.common.utils.PasswordUtil;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.CheckoutType;
import org.springblade.im.excel.BusinessAgentExcelVO;
import org.springblade.im.excel.BusinessExcelVo;
import org.springblade.im.finance.dto.BusinessAgentUpdateDTO;
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.mapper.BusinessMapper;
import org.springblade.im.model.excel.BusinessImportExcelVo;
import org.springblade.im.service.*;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.dto.BusinessAgentDTO;
import org.springblade.im.user.dto.BusinessDTO;
import org.springblade.im.user.dto.BusinessSearchDTO;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.entity.*;
import org.springblade.im.user.vo.AppUserInfo;
import org.springblade.im.user.vo.BusinessAgentVO;
import org.springblade.im.user.vo.BusinessVO;
import org.springblade.system.cache.DictCache;
import org.springblade.system.cache.ParamCache;
import org.springblade.system.entity.Dict;
import org.springblade.system.feign.ISysClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 商家表 服务实现类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Service
public class BusinessServiceImpl extends ServiceImpl<BusinessMapper, Business> implements IBusinessService {

	@Autowired
	private IUserService userService;
	@Autowired
	private IBusinessPaymentService businessPaymentService;
	@Autowired
	private ISysClient sysClient;
	@Autowired
	private IUserRoleService userRoleService;
	@Autowired
	private IWalletService walletService;
	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private IUserPayService userPayService;
	@Autowired
	private ILiveAgentService liveAgentService;
	@Autowired
	private IBusinessInvoiceService businessInvoiceService;


	@Override
	public IPage<BusinessVO> selectBusinessPage(IPage<BusinessVO> page, BusinessSearchDTO business) {
		QueryWrapper<BusinessVO> queryWrapper = getBusinessQw(business);
		return page.setRecords(baseMapper.selectBusinessPage(page, queryWrapper));
	}

	@Override
	public BusinessVO detail(Long userId) {
		BusinessVO businessVO = baseMapper.selectBusinessByUserId(userId);
		if (Func.isNotEmpty(businessVO)) {
			List<BusinessPayment> list = businessPaymentService.getBusinessPaymentListByBusinessId(businessVO.getId());
			for (BusinessPayment businessPayment : list) {
				if (businessPayment.getType() == 0) {
					businessVO.setBankPayment(businessPayment);
				} else if (businessPayment.getType() == 1) {
					businessVO.setJzPayment(businessPayment);
				} else if (businessPayment.getType() == 2) {
					businessVO.setFbsPayment(businessPayment);
				}
			}
			if (businessVO.getCreateInvoiceType() == 1) {
				businessVO.setBusinessInvoice(businessInvoiceService.lambdaQuery().eq(BusinessInvoice::getUserId, businessVO.getUserId()).last("Limit 1").one());
			}
		}
		return businessVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R toBusiness(BusinessDTO business) {
		business.setUpdateTime(System.currentTimeMillis());
		business.setCreateTime(System.currentTimeMillis());
		ImUser imUser = userService.getById(business.getUserId());
		if (Func.isEmpty(imUser)) {
			return R.fail("用户不存在");
		}
		if (!CommonUtil.checkGPS(business.getLongitude(), business.getLatitude())) {
			return R.fail("經緯度格式不正確");
		}
		if (imUser.getIsBusiness() == 1) {
			return R.fail("已经是商家");
		}
		if (Func.isBlank(business.getContact())) {
			return R.fail("请填写联系方式");
		}
		if (Func.isBlank(business.getImages())) {
			return R.fail("请上传宣传图片");
		}
		if (Func.isBlank(business.getAvatar())) {
			return R.fail("请上传商家头像");
		}
		if (Func.isBlank(business.getIntroduce())) {
			return R.fail("请填写商家介绍");
		}
		if (Func.isEmpty(business.getCheckoutPeriod())) {
			return R.fail("请选择结账期限");
		}
		String[] split = Func.split(business.getImages(), ",");
		if (split.length > 9) {
			return R.fail("最多可以上传9张图片");
		}
		R checkBusinessPayment = checkBusinessPayment(business);
		if (!checkBusinessPayment.isSuccess()) {
			return checkBusinessPayment;
		}
		Business one = this.getOne(Wrappers.lambdaQuery(Business.class).eq(Business::getUserId, business.getUserId()));
		if (Func.isNotEmpty(one)) {
			business.setId(one.getId());
		}
		LiveAgent liveAgent = liveAgentService.getByUserId(business.getUserId(),2);
		if (Func.isNotEmpty(liveAgent) && Func.isNotEmpty(business.getAgentId()) && business.getAgentId() > 0 && !business.getAgentId().equals(business.getUserId())) {
			return R.fail("商家已經成為代理商無法設置代理商ID");
		}
		business.setOperator(AuthUtil.getUserName());
		business.setStatus(1);
		this.saveOrUpdate(business);
		saveBusinessPayment(business);

		// 保存商家角色
		userRoleService.saveUserRole(imUser.getId(), "商家");

		// 更新为商家
		userService.update(Wrappers.<ImUser>lambdaUpdate()
			.set(ImUser::getIsBusiness, 1)
			.set(Func.isNotBlank(business.getMail()), ImUser::getMail, business.getMail())
			.eq(ImUser::getId, business.getUserId()));
		// 刷新用户缓存
		PGTalkUserCache.cleanCacheUser(business.getUserId());
		// 刷新商家位置
		bladeStringRedis
			.getRedisTemplate()
			.opsForGeo().add("business_geo", new Point(Double.parseDouble(business.getLongitude()), Double.parseDouble(business.getLatitude())), business.getUserId().toString());
		return R.success("成功");
	}

	/**
	 * 校验收款方式
	 *
	 * @author Tyd
	 * @date 2020/5/20 16:06
	 */
	private R checkBusinessPayment(BusinessDTO business) {
		BusinessPayment bankPayment = business.getBankPayment();
		if (Func.isBlank(bankPayment.getBankName())) {
			return R.fail("请选择收款银行");
		}
		if (Func.isBlank(bankPayment.getBankBranch())) {
			return R.fail("请填写银行分行");
		}
		if (Func.isBlank(bankPayment.getAccount())) {
			return R.fail("请填写银行账户");
		}
		if (Func.isBlank(bankPayment.getBankBranch())) {
			return R.fail("请填写收款人");
		}
		return R.success("成功");
	}

	/**
	 * 保存收款方式
	 *
	 * @author Tyd
	 * @date 2020/5/20 16:15
	 */
	private void saveBusinessPayment(BusinessDTO business) {
		BusinessPayment bankPayment = business.getBankPayment();
		BusinessPayment oldBankPayment = businessPaymentService.getBusinessPayment(business.getUserId(), bankPayment.getType());
		if (Func.isEmpty(oldBankPayment)) {
			bankPayment.setUserId(business.getUserId());
			bankPayment.setBusinessId(business.getId());
			businessPaymentService.save(bankPayment);
		} else {
			oldBankPayment.setAccount(bankPayment.getAccount());
			oldBankPayment.setBankBranch(bankPayment.getBankBranch());
			oldBankPayment.setBankName(bankPayment.getBankName());
			oldBankPayment.setPayee(bankPayment.getPayee());
			businessPaymentService.updateById(oldBankPayment);
		}
		BusinessPayment jzPayment = business.getJzPayment();
		BusinessPayment oldJzPayment = businessPaymentService.getBusinessPayment(business.getUserId(), jzPayment.getType());
		if (Func.isEmpty(oldJzPayment)) {
			jzPayment.setUserId(business.getUserId());
			jzPayment.setBusinessId(business.getId());
			businessPaymentService.save(jzPayment);
		} else {
			oldJzPayment.setAccount(jzPayment.getAccount());
			oldJzPayment.setPayee(jzPayment.getPayee());
			businessPaymentService.updateById(oldJzPayment);
		}
		BusinessPayment fbsPayment = business.getFbsPayment();
		BusinessPayment oldFbsPayment = businessPaymentService.getBusinessPayment(business.getUserId(), fbsPayment.getType());
		if (Func.isEmpty(oldFbsPayment)) {
			fbsPayment.setUserId(business.getUserId());
			fbsPayment.setBusinessId(business.getId());
			businessPaymentService.save(fbsPayment);
		} else {
			oldFbsPayment.setAccount(fbsPayment.getAccount());
			oldFbsPayment.setPayee(fbsPayment.getPayee());
			businessPaymentService.updateById(oldFbsPayment);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R saveBusiness(BusinessDTO business) {
		String areaCode = business.getAreaCode();
		String mobile = business.getMobile().replaceFirst("^0*", "");
		String password = business.getPassword();
		String nickName = business.getNickName();
		String mail = business.getMail();
		if (Func.isBlank(areaCode) || Func.isBlank(mobile) || Func.isBlank(password) || Func.isBlank(nickName)) {
			return R.fail("参数不完整");
		}
		if (!CommonUtil.checkGPS(business.getLongitude(), business.getLatitude())) {
			return R.fail("經緯度格式不正確");
		}
		if (Func.isBlank(business.getAvatar())) {
			return R.fail("请上传商家头像");
		}
		if (Func.isBlank(business.getImages())) {
			return R.fail("请上传宣传图片");
		}
		String[] split = Func.split(business.getImages(), ",");
		if (split.length > 9) {
			return R.fail("最多可以上传9张图片");
		}
		if (Func.isBlank(business.getIntroduce())) {
			return R.fail("请填写商家介绍");
		}
		if (Func.isEmpty(business.getCheckoutPeriod())) {
			return R.fail("请选择结账期限");
		}
		R checkBusinessPayment = checkBusinessPayment(business);
		if (!checkBusinessPayment.isSuccess()) {
			return checkBusinessPayment;
		}
		ImUser imUser = userService.findByMobile(areaCode, mobile);
		if (Func.isNotEmpty(imUser)) {
			return R.fail("手机号已被注册");
		}
		if (Func.isNotEmpty(business.getRecommandUserId())) {
			ImUser recommend = userService.getById(business.getRecommandUserId());
			if (Func.isEmpty(recommend)) {
				return R.fail("推荐人不存在");
			}
		} else {
			business.setRecommandUserId(0L);
		}
		String salt = PasswordUtil.getSalt();
		imUser = new ImUser();
		imUser.setMobile(areaCode.concat(business.getMobile()));
		imUser.setUserName(business.getMobile());
		imUser.setSalt(salt);
		imUser.setPwd(PasswordUtil.encrypt(PasswordUtil.toMd5(business.getPassword()), salt));
		imUser.setRecommandUserId(business.getRecommandUserId());
		imUser.setCreateTime(System.currentTimeMillis());
		imUser.setNickName(nickName);
		imUser.setName(nickName);
		imUser.setMail(mail);
		imUser.setContryCode(areaCode);
		imUser.setHeadUrl(ParamCache.getValue(ParamConstant.DEFAULT_AVATAR));
		imUser.setStatus(1);
		imUser.setIsBusiness(1);
		imUser.setOperator(business.getOperator());
		imUser.setUpdateTime(System.currentTimeMillis());
		boolean save = userService.save(imUser);
		if (save) {
			business.setCreateTime(System.currentTimeMillis());
			business.setUpdateTime(System.currentTimeMillis());
			business.setUserId(imUser.getId());
			business.setOperator(AuthUtil.getUserName());
			this.save(business);
			// 初始化资金
			walletService.initMoney(imUser.getId());
			saveBusinessPayments(business, imUser);
			// 保存商家角色
			userRoleService.saveUserRole(imUser.getId(), "商家");
			// 刷新商家位置
			bladeStringRedis
				.getRedisTemplate()
				.opsForGeo().add("business_geo", new Point(Double.parseDouble(business.getLongitude()), Double.parseDouble(business.getLatitude())), business.getUserId().toString());
		}
		return R.success("成功");
	}

	/**
	 * 保存收款方式
	 *
	 * @author Tyd
	 * @date 2020/5/20 15:13
	 */
	private void saveBusinessPayments(BusinessDTO business, ImUser imUser) {
		List<BusinessPayment> businessPayments = Lists.newLinkedList();
		BusinessPayment bankPayment = business.getBankPayment();
		bankPayment.setUserId(imUser.getId());
		bankPayment.setType(0);
		bankPayment.setBusinessId(business.getId());
		businessPayments.add(bankPayment);
		BusinessPayment jzPayment = business.getJzPayment();
		if (Func.isNotEmpty(jzPayment)) {
			jzPayment.setUserId(imUser.getId());
			jzPayment.setType(1);
			jzPayment.setBusinessId(business.getId());
			businessPayments.add(jzPayment);
		}
		BusinessPayment fbsPayment = business.getFbsPayment();
		if (Func.isNotEmpty(fbsPayment)) {
			fbsPayment.setUserId(imUser.getId());
			fbsPayment.setBusinessId(business.getId());
			fbsPayment.setType(2);
			businessPayments.add(fbsPayment);
		}
		businessPaymentService.saveOrUpdateBatch(businessPayments);
		BusinessInvoice businessInvoice = business.getBusinessInvoice();
		if (business.getCreateInvoiceType() == 1 && Func.isNotEmpty(businessInvoice)) {
			businessInvoice.setUserId(imUser.getId());
			businessInvoice.setBusinessId(business.getId());
			businessInvoiceService.saveOrUpdate(businessInvoice);
		}
	}

	@Override
	public List<BusinessExcelVo> exportBusiness(BusinessSearchDTO businessDTO) {
		QueryWrapper<BusinessVO> queryWrapper = getBusinessQw(businessDTO);
		List<BusinessExcelVo> businessList = baseMapper.exportBusiness(queryWrapper);
		businessList.forEach(business -> {
			business.setStatus(DictCache.getValue("business_status", business.getStatus()));
			business.setType(DictCache.getValue("business_type", business.getType()));
		});
		return businessList;
	}

	/**
	 * 構造商家查詢
	 *
	 * @author Tyd
	 * @date 2020/5/13 15:06
	 */
	private QueryWrapper<BusinessVO> getBusinessQw(BusinessSearchDTO businessDTO) {
		QueryWrapper<BusinessVO> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNotBlank(businessDTO.getNickName()), "b.nick_name", businessDTO.getNickName())
			.like(Func.isNotBlank(businessDTO.getMobile()), "u.mobile", businessDTO.getMobile())
			.like(Func.isNotBlank(businessDTO.getMail()), "u.mail", businessDTO.getMail())
			.ge(Func.isNotEmpty(businessDTO.getStartTime()) && Func.isNotEmpty(businessDTO.getEndTime()), "b.create_time", businessDTO.getStartTime())
			.le(Func.isNotEmpty(businessDTO.getStartTime()) && Func.isNotEmpty(businessDTO.getEndTime()), "b.create_time", businessDTO.getEndTime())
			.eq(Func.isNotEmpty(businessDTO.getId()), "b.id", businessDTO.getId())
			.eq(Func.isNotEmpty(businessDTO.getAgentId()), "b.agent_id", businessDTO.getAgentId())
			.eq(Func.isNotEmpty(businessDTO.getUserId()), "b.user_id", businessDTO.getUserId())
			.eq(Func.isNotEmpty(businessDTO.getStatus()), "b.status", businessDTO.getStatus())
			.eq(Func.isNotBlank(businessDTO.getDistrict()), "b.district", businessDTO.getDistrict())
			.eq(Func.isNotBlank(businessDTO.getCity()), "b.city", businessDTO.getCity())
			.eq(Func.isNotBlank(businessDTO.getProvince()), "b.province", businessDTO.getProvince())
			.eq(Func.isNotEmpty(businessDTO.getCheckoutPeriod()), "b.checkout_period", businessDTO.getCheckoutPeriod())
			.apply(Func.isNotEmpty(businessDTO.getType()), "FIND_IN_SET({0},b.type)", businessDTO.getType())
			.orderByDesc("create_time");
		return queryWrapper;
	}

	@Transactional
	@Override
	public R updateBusiness(BusinessDTO business) {
		if (StringUtils.isNotBlank(business.getLongitude()) && StringUtils.isNotBlank(business.getLatitude())) {
			if (!CommonUtil.checkGPS(business.getLongitude(), business.getLatitude())) {
				return R.fail("經緯度格式不正確");
			}
		}
		Long agentId = business.getAgentId();
		if (agentId != null && agentId > 0) {
			LiveAgent businessAgent = liveAgentService.getByUserId(business.getUserId(),2);
			if (Func.isNotEmpty(businessAgent) && !agentId.equals(business.getUserId())) {
				return R.fail("商家已經成為代理商無法設置代理商ID");
			}
			LiveAgent liveAgent = liveAgentService.getByUserId(agentId,2);
			if (liveAgent == null) {
				return R.fail("代理商ID不存在");
			}
			Business dbBusiness = getById(business.getId());
			if (dbBusiness.getAgentId() == null || dbBusiness.getAgentId() == 0) {
				// 数量-1
				liveAgent.setStoresCount(liveAgent.getStoresCount() + 1);
				liveAgentService.updateById(liveAgent);
			} else if (dbBusiness.getAgentId().longValue() != agentId) {
				liveAgent.setStoresCount(liveAgent.getStoresCount() + 1);
				liveAgentService.updateById(liveAgent);

				LiveAgent agent = liveAgentService.getByUserId(dbBusiness.getAgentId(),2);
				agent.setStoresCount(agent.getStoresCount() - 1);
				liveAgentService.updateById(agent);
			}
		} else {
			Business dbBusiness = getById(business.getId());
			if (dbBusiness.getAgentId() != null && dbBusiness.getAgentId() > 0) {
				// 数量 - 1
				LiveAgent liveAgent = liveAgentService.getByUserId(dbBusiness.getAgentId(),2);
				liveAgent.setStoresCount(liveAgent.getStoresCount() - 1);
				liveAgentService.updateById(liveAgent);
			}
		}
		business.setOperator(AuthUtil.getUserName());
		boolean flag = this.updateById(business);
		if (flag) {
			List<BusinessPayment> businessPayments = Lists.newLinkedList();
			if (Func.isNotEmpty(business.getBankPayment())) {
				businessPayments.add(business.getBankPayment());
			}
			if (Func.isNotEmpty(business.getJzPayment())) {
				businessPayments.add(business.getJzPayment());
			}
			if (Func.isNotEmpty(business.getFbsPayment())) {
				businessPayments.add(business.getFbsPayment());
			}
			if (businessPayments.size() > 0) {
				businessPaymentService.saveOrUpdateBatch(businessPayments);
			}
			if (business.getCreateInvoiceType() == 1 && Func.isNotEmpty(business.getBusinessInvoice())) {
				businessInvoiceService.saveOrUpdate(business.getBusinessInvoice());
			}
			if (Func.isNotBlank(business.getMail()) || YesNoEnum.是.getCode().equals(business.getStatus())) {
				LambdaUpdateWrapper<ImUser> updateWrapper = Wrappers.<ImUser>lambdaUpdate();
				updateWrapper
					.set(Func.isNotBlank(business.getMail()), ImUser::getMail, business.getMail())
					.set(YesNoEnum.是.getCode().equals(business.getStatus()), ImUser::getIsBusiness, business.getStatus())
					.eq(ImUser::getId, business.getUserId());
				userService.update(updateWrapper);

				// 刷新用户缓存
				PGTalkUserCache.cleanCacheUser(business.getUserId());

				// 刷新商家缓存
				PGTalkUserCache.cleanCacheBusiness(business.getUserId());

				// 刷新商家位置
				if (StringUtils.isNotBlank(business.getLongitude()) && StringUtil.isNotBlank(business.getLatitude())) {
					bladeStringRedis
						.getRedisTemplate()
						.opsForGeo().add("business_geo", new Point(Double.parseDouble(business.getLongitude()), Double.parseDouble(business.getLatitude())), business.getUserId().toString());
				}

			}
		}
		return R.success("成功");
	}

	/**
	 * 所有启用商家
	 *
	 * @author Tyd
	 * @date 2020/6/1 12:33
	 */
	@Override
	public List<Business> getEnableBusinessList(Integer checkoutPeriod, Integer checkoutType) {
		return this.lambdaQuery().eq(Business::getStatus, 1)
			.eq(Func.isNotEmpty(checkoutPeriod), Business::getCheckoutPeriod, checkoutPeriod)
			.eq(Func.isNotEmpty(checkoutType), Business::getCheckoutType, checkoutType)
			.list();
	}

	/**
	 * 启用商家
	 *
	 * @param userId
	 * @return
	 */
	@Override
	public Business selectBusinessByUserId(Long userId) {
		return this.lambdaQuery().eq(Business::getUserId, userId).eq(Business::getStatus, 1).one();
	}

	@Override
	public R<AppUserInfo> login(LoginDTO loginDTO) {
		String nationalCode = loginDTO.getNationalCode();
		String account = loginDTO.getAccount().replaceFirst("^0*", "");
		String password = loginDTO.getPassword();
		ImUser imUser = userService.findByMobile(nationalCode, account);
		if (Func.isEmpty(imUser)) {
			return R.fail("用户不存在");
		}
		if (!PasswordUtil.check(password, imUser.getPwd(), imUser.getSalt())) {
			return R.fail("密码错误");
		}
		Business business = selectBusinessByUserId(imUser.getId());
		if (Func.isEmpty(business)) {
			return R.fail("非商户无法登录");
		}
		imUser.setNickName(Func.isBlank(business.getNickName()) ? imUser.getName() : business.getNickName());
		AppUserInfo appUserInfo = new AppUserInfo();
		appUserInfo.setUser(imUser);
		List<UserRole> userRole = userRoleService.getUserRoleList(imUser.getId());
		if (userRole.size() > 0) {
			Set<String> roleIds = userRole.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
			R<List<String>> result = sysClient.getRoleAliases(Func.join(roleIds));
			if (result.isSuccess()) {
				List<String> roleAlias = result.getData();
				appUserInfo.setRoles(roleAlias);
			}
			appUserInfo.setRoleId(Func.join(roleIds));
		}
		return R.data(appUserInfo);
	}

	@Override
	public void initMerchantRole() {
		List<Business> list = this.lambdaQuery().eq(Business::getStatus, 1).list();
		list.stream().forEach(item -> {
			userRoleService.saveUserRole(item.getUserId(), "商家");
		});
	}

	private Map<String, String> getRegionMap() {
		Map<String, String> result = Maps.newHashMap();
		R<List<Map<String, Object>>> regionList = sysClient.getRegionList();
		if (regionList.isSuccess()) {
			List<Map<String, Object>> data = regionList.getData();
			for (Map<String, Object> map : data) {
				String title = map.getOrDefault("title", "").toString();
				String code = map.getOrDefault("id", "").toString();
				result.put(title, code);
			}
		}
		return result;
	}

	private Map<String, String> getBusinessTypeMap() {
		Map<String, String> result = Maps.newHashMap();
		List<Dict> businessType = DictCache.getList("business_type");
		for (Dict dict : businessType) {
			result.put(dict.getDictValue(), dict.getDictKey());
		}
		return result;
	}

	private Map<String, String> getCheckoutPeriodMap() {
		Map<String, String> result = Maps.newHashMap();
		List<Dict> businessType = DictCache.getList("checkout_period");
		for (Dict dict : businessType) {
			result.put(dict.getDictValue(), dict.getDictKey());
		}
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "ImportBusiness", leaseTime = 10 * 60)
	public R importBusiness(List<BusinessImportExcelVo> excelVos) {
		if (excelVos.size() == 0) {
			return R.fail("文檔為空");
		}
		Map<String, String> regionMap = getRegionMap();
		Map<String, String> businessTypeMap = getBusinessTypeMap();
		Map<String, String> checkoutPeriodMap = getCheckoutPeriodMap();
		BusinessDTO business = null;
		BusinessPayment businessPayment = null;
		String userMobileKey = "BusinessUserMobileGenerate";
		Long mobile = Func.toLong(bladeStringRedis.get(userMobileKey), 0L);
		for (BusinessImportExcelVo excelVo : excelVos) {
			business = BeanUtil.copy(excelVo, BusinessDTO.class);
			business.setAvatar(excelVo.getAvatar());
			business.setCountry(regionMap.get(excelVo.getCountryName()));
			business.setProvince(regionMap.get(excelVo.getProvinceName()));
			business.setDistrict(regionMap.get(excelVo.getDistrictName()));
			business.setType(businessTypeMap.get(excelVo.getType()));
			business.setCheckoutPeriod(Func.toInt(checkoutPeriodMap.get(excelVo.getCheckoutPeriod()), 0));
			business.setMobile(String.format("%08d", mobile + 1));
			business.setLatitude(String.format("%.6f", Func.toDouble(excelVo.getLatitude())));
			business.setLongitude(String.format("%.6f", Func.toDouble(excelVo.getLongitude())));
			business.setPassword("PgSt2021");
			business.setAreaCode("+0");
			business.setExtendData(new BusinessExtendData());
			business.setStatus(0);
			business.setHandlingFee(new BigDecimal(excelVo.getHandlingFee().replace("%", "")));
			businessPayment = new BusinessPayment();
			businessPayment.setType(0);
			businessPayment.setBankName(excelVo.getBankName());
			businessPayment.setBankBranch(excelVo.getBankBranch());
			businessPayment.setAccount(excelVo.getAccount());
			businessPayment.setPayee(excelVo.getPayee());
			business.setBankPayment(businessPayment);
			saveBusiness(business);
			mobile++;
		}
		int size = excelVos.size();
		if (size > 0) {
			if (bladeStringRedis.exists(userMobileKey)) {
				bladeStringRedis.incrBy(userMobileKey, size);
			} else {
				bladeStringRedis.incrBy(userMobileKey, mobile + size);
			}
		}
		return R.status(true);
	}

	@Override
	public boolean cleanBusinessAgent(Long anentId) {
		return this.lambdaUpdate().eq(Business::getAgentId, anentId).set(Business::getAgentId, 0).update();
	}

	@Override
	public boolean updateBusinessAgent(Long anentId) {
		return this.lambdaUpdate().eq(Business::getUserId, anentId).set(Business::getAgentId, anentId).update();
	}

	@Override
	public Business getByUserId(Long userId) {
		return lambdaQuery().eq(Business::getUserId, userId).last("limit 1").one();
	}

	@Override
	public List<Long> getAgentBusinessList(Long agentId, CheckoutType checkoutType) {
		return this.lambdaQuery()
			.and(wrapper -> wrapper.eq(Business::getAgentId, agentId)
				.or().eq(Business::getUserId,agentId))
			.eq(Business::getCheckoutType, checkoutType.value)
			.list().stream().map(Business::getUserId).collect(Collectors.toList());
	}

	@Override
	public List<Business> getAgentBusinessUserList(Long agentId, Long userId, String nickName) {
		return baseMapper.selectAgentBusinessUserList(agentId, userId, nickName);
	}

	@Override
	public IPage<BusinessAgentVO> getAgentBusinessList(IPage<BusinessAgentVO> page, BusinessAgentDTO businessAgentDTO) {
		QueryWrapper<BusinessAgentDTO> queryWrapper = getBusinessUserQueryWrapper(businessAgentDTO);
		return page.setRecords(baseMapper.selectBusinessAgentUserList(page, queryWrapper));
	}

	@Override
	public List<BusinessAgentExcelVO> exportAgentBusinessList(BusinessAgentDTO businessAgentDTO) {
		QueryWrapper<BusinessAgentDTO> queryWrapper = getBusinessUserQueryWrapper(businessAgentDTO);
		return baseMapper.exportAgentBusinessList(queryWrapper);
	}

	@Override
	@Transactional
	public boolean updateBusinessAgent(BusinessAgentUpdateDTO updateDTO) {
		Business business = getById(updateDTO.getId());
		boolean success = true;
		if (!business.getNickName().equals(updateDTO.getNickName())) {
			success = this.update(Wrappers.<Business>lambdaUpdate().eq(Business::getId, updateDTO.getId()).set(Business::getNickName, updateDTO.getNickName()));
		}
		if (success) {
			success = updatePwd(updateDTO, business);
		}
		if (success) {
			success = updatePayPwd(updateDTO,business);
		}
		return success;
	}


	private boolean updatePwd(BusinessAgentUpdateDTO updateDTO, Business business) {
		boolean success = true;
		if (StringUtils.isNotBlank(updateDTO.getPwd())) {
			String salt = PasswordUtil.getSalt();
			String encrypt = PasswordUtil.encrypt(updateDTO.getPwd(), salt);
			success = userService.update(Wrappers.<ImUser>lambdaUpdate().eq(ImUser::getId, business.getUserId())
				.set(ImUser::getPwd, encrypt)
				.set(ImUser::getSalt, salt));
		}
		return success;
	}

	private boolean updatePayPwd(BusinessAgentUpdateDTO updateDTO, Business business) {
		boolean success = true;
		if (StringUtils.isNotBlank(updateDTO.getPayPwd())) {
			String salt = PasswordUtil.getSalt();
			String encrypt = PasswordUtil.encrypt(updateDTO.getPayPwd(), salt);
			success = userPayService.update(Wrappers.<UserPay>lambdaUpdate().eq(UserPay::getUserId, business.getUserId())
				.set(UserPay::getPayPwd, encrypt)
				.set(UserPay::getSalt,salt));
		}
		return success;
	}

	private QueryWrapper<BusinessAgentDTO> getBusinessUserQueryWrapper(BusinessAgentDTO businessAgentDTO) {
		QueryWrapper<BusinessAgentDTO> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq("l.agent_id", businessAgentDTO.getAgentId())
			.eq(Func.isNotEmpty(businessAgentDTO.getUserId()), "l.user_id", businessAgentDTO.getUserId())
			.like(Func.isNotBlank(businessAgentDTO.getNickName()), "l.nick_name", businessAgentDTO.getNickName())
			.like(Func.isNotBlank(businessAgentDTO.getContact()), "l.contact", businessAgentDTO.getContact())
			.eq(Func.isNotEmpty(businessAgentDTO.getStatus()), "l.status", businessAgentDTO.getStatus())
			.between(Func.isNotEmpty(businessAgentDTO.getBegTime()) && Func.isNotEmpty(businessAgentDTO.getEndTime()), "l.create_time", businessAgentDTO.getBegTime(), businessAgentDTO.getEndTime())
		;
		return queryWrapper;
	}
}
