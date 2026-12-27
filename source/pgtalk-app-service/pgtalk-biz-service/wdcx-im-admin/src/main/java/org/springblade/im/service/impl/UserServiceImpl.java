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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.utils.PasswordUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.utils.PageUtil;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.*;
import org.springblade.im.common.CheckoutType;
import org.springblade.im.excel.ImUserExcelVO;
import org.springblade.im.excel.UserExcelVo;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.live.dto.CreateVoiceChatUserDTO;
import org.springblade.im.live.feign.IVoiceClient;
import org.springblade.im.mapper.UserMapper;
import org.springblade.im.model.excel.SpreadUserExcelVo;
import org.springblade.im.service.*;
import org.springblade.im.user.dto.ImUserDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserPay;
import org.springblade.im.user.vo.ImUserVO;
import org.springblade.im.util.CsvUtil;
import org.springblade.system.cache.DictCache;
import org.springblade.system.cache.ParamCache;
import org.springblade.system.entity.Dict;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 基础用户 服务实现类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, ImUser> implements IUserService {

	@Autowired
	private IWalletService walletService;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private IUserPayService userPayService;

	@Autowired
	private IWalletHistoryService walletHistoryService;

	@Autowired
	private IVoiceClient voiceClient;

	@Autowired
	private IBusinessService businessService;

	private String DEFAULT_PWD = "pgtalk123";

	/**
	 * 用户列表
	 *
	 * @author Tyd
	 * @date 2020-10-30 17:12
	 */
	@Override
	public IPage<ImUserVO> selectUserList(IPage<ImUserVO> page, Map<String, Object> user) {
		Object userId = user.remove("id");
		Object startTime = user.remove("createTime_gt");
		Object endTime = user.remove("createTime_lt");
		Object nickName = user.remove("nickName_like");
		Object recommendUserId = user.remove("recommandUserId");
		Object balanceGe = user.remove("balance_ge");
		Object balanceLe = user.remove("balance_le");
		Object status = user.remove("status");
		Object mail = user.remove("mail_like");
		QueryWrapper<ImUser> queryWrapper = Condition.getQueryWrapper(user, ImUser.class);
		queryWrapper.ge(Func.isNotEmpty(balanceGe), "w.money", balanceGe)
			.le(Func.isNotEmpty(balanceLe), "w.money", balanceLe)
			.eq(Func.isNotEmpty(userId), "u.id", userId)
			.eq(Func.isNotEmpty(status), "u.status", status).lambda()
			.between(Func.isNotEmpty(startTime) && Func.isNotEmpty(endTime), ImUser::getCreateTime, startTime, endTime)
			.like(Func.isNotEmpty(nickName), ImUser::getNickName, nickName)
			.like(Func.isNotEmpty(mail), ImUser::getMail, mail)
			.eq(Func.isNotEmpty(recommendUserId), ImUser::getRecommandUserId, recommendUserId)
			.orderByDesc(ImUser::getCreateTime);
		return page.setRecords(baseMapper.selectUserList(page, queryWrapper));
	}

	@Override
	public IPage<ImUserVO> selectUserPage(IPage<ImUserVO> page, ImUserVO user) {
		return page.setRecords(baseMapper.selectUserPage(page, user));
	}

	@Override
	public ImUser findByMobile(String country, String mobile) {
		return this.lambdaQuery().eq(ImUser::getMobile, country.concat(mobile)).eq(ImUser::getIsdelete, YesNoEnum.否.getCode()).one();
	}

	@Override
	public List<UserExcelVo> exportUser(Map<String, Object> user) {
		Object userId = user.remove("id");
		Object startTime = user.remove("createTime_gt");
		Object endTime = user.remove("createTime_lt");
		Object nickName = user.remove("nickName_like");
		Object recommendUserId = user.remove("recommandUserId");
		Object balanceGe = user.remove("balance_ge");
		Object balanceLe = user.remove("balance_le");
		Object status = user.remove("status");
		QueryWrapper<ImUser> queryWrapper = Condition.getQueryWrapper(user, ImUser.class);
		queryWrapper.ge(Func.isNotEmpty(balanceGe), "w.money", balanceGe)
			.le(Func.isNotEmpty(balanceLe), "w.money", balanceLe)
			.eq(Func.isNotEmpty(userId), "u.id", userId)
			.eq(Func.isNotEmpty(status), "u.status", status).lambda()
			.between(Func.isNotEmpty(startTime) && Func.isNotEmpty(endTime), ImUser::getCreateTime, startTime, endTime)
			.like(Func.isNotEmpty(nickName), ImUser::getNickName, nickName)
			.eq(Func.isNotEmpty(recommendUserId), ImUser::getRecommandUserId, recommendUserId)
			.orderByDesc(ImUser::getCreateTime);
		List<UserExcelVo> userList = baseMapper.exportUser(queryWrapper);
		List<Dict> userStatus = DictCache.getList("user_status");
		Map<String, String> statusMap = userStatus.stream().collect(Collectors.toMap(e -> e.getDictKey(), e -> e.getDictValue()));
		userList.forEach(item -> {
			item.setStatus(statusMap.get(item.getStatus()));
		});
		return userList;
	}

	/**
	 * 新增用户
	 *
	 * @author Tyd
	 * @date 2020/5/22 10:53
	 */
	@Override
	public R saveUser(ImUserDTO imUser) {
		String mobile = imUser.getMobile().replaceFirst("^0*", "");
		ImUser temp = findByMobile(imUser.getContryCode(), mobile);
		if (Func.isNotEmpty(temp)) {
			return R.fail("手机号已被注册");
		}
		if (Func.isNotEmpty(imUser.getRecommandUserId())) {
			ImUser recommend = this.getById(imUser.getRecommandUserId());
			if (Func.isEmpty(recommend)) {
				return R.fail("推荐人不存在");
			}
		} else {
			imUser.setRecommandUserId(0L);
		}
		String salt = PasswordUtil.getSalt();
		imUser.setMobile(imUser.getContryCode() + mobile);
		imUser.setUserName(mobile);
		imUser.setContryCode(imUser.getContryCode());
		imUser.setName(imUser.getNickName());
		imUser.setNickName(imUser.getNickName());
		imUser.setHeadUrl(ParamCache.getValue(ParamConstant.DEFAULT_AVATAR));
		imUser.setSalt(salt);
		imUser.setStatus(1);
		imUser.setPwd(PasswordUtil.encrypt(PasswordUtil.toMd5(imUser.getPwd()), salt));
		imUser.setCreateTime(System.currentTimeMillis());
		boolean save = save(imUser);
		if (save) {
			// 初始化资金
			walletService.initMoney(imUser.getId());
			// 支付密碼
			userPayService.generatePayPwd(imUser.getId(), PasswordUtil.toMd5(imUser.getPayPwd()));

			CreateVoiceChatUserDTO createVoiceChatUserDTO = new CreateVoiceChatUserDTO();
			createVoiceChatUserDTO.setUserId(imUser.getId());
			voiceClient.createVoiceChatUser(createVoiceChatUserDTO);

		}
		return R.status(save);
	}

	private String saveUser(String areaCode, String mobile) {
		ImUser user = new ImUser();
		String pwd = StringUtil.random(8, RandomType.INT);
		String payPwd = StringUtil.random(8, RandomType.INT);
		String salt = PasswordUtil.getSalt();
		user.setMobile(areaCode + mobile);
		user.setUserName(mobile);
		user.setContryCode(areaCode);
		user.setName("推廣員".concat(mobile));
		user.setNickName("推廣員".concat(mobile));
		user.setHeadUrl(ParamCache.getValue(ParamConstant.DEFAULT_AVATAR));
		user.setSalt(salt);
		user.setStatus(1);
		user.setRecommandUserId(0L);
		user.setPwd(PasswordUtil.encrypt(PasswordUtil.toMd5(pwd), salt));
		user.setCreateTime(System.currentTimeMillis());
		user.setDetail("ExtensionStaff");
		boolean save = save(user);
		if (save) {
			walletService.initMoney(user.getId());
			userPayService.generatePayPwd(user.getId(), PasswordUtil.toMd5(payPwd));
		}
		StringJoiner stringJoiner = new StringJoiner(StringPool.COMMA, StringPool.EMPTY, StringPool.NEWLINE);
		stringJoiner.add(areaCode + mobile);
		stringJoiner.add(pwd);
		stringJoiner.add(payPwd + StringPool.COMMA);
		return stringJoiner.toString();
	}

	@Override
	@RedisLock(value = "GenerateSpreadUser", leaseTime = 10 * 60)
	@Transactional(rollbackFor = Exception.class)
	public R generateUser(Integer generateNum) {
		String areaCode = "+65";
		String userMobileKey = "SpreadUserMobileGenerate";
		Long mobile = Func.toLong(bladeStringRedis.get(userMobileKey), 990000000);
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append("手機號");
		stringBuilder.append(",");
		stringBuilder.append("登錄密碼");
		stringBuilder.append(",");
		stringBuilder.append("支付密碼");
		stringBuilder.append("\n");
		for (int i = 1; i <= generateNum; i++) {
			stringBuilder.append(saveUser(areaCode, (mobile + i) + ""));
		}
		if (bladeStringRedis.exists(userMobileKey)) {
			bladeStringRedis.incrBy(userMobileKey, generateNum);
		} else {
			bladeStringRedis.incrBy(userMobileKey, mobile + generateNum);
		}
		String filePath = "/home/pgTalk-spread";
		String fileName = "PGTalk-Spread" + DateUtil.formatDateTimeMini(DateUtil.now()) + ".csv";
		CsvUtil.generateCsvFile(fileName, filePath, stringBuilder.toString());
		return R.data(stringBuilder.toString());
	}

	@Override
	public Integer sumUserRegisterTotal(Date date) {
		int count;
		if (Func.isNotEmpty(date)) {
			count = this.count(Wrappers.<ImUser>query().apply("from_unixtime(createTime/1000,'%Y-%m-%d') = {0}", DateUtil.formatDate(date)));
		} else {
			count = this.count();
		}
		return count;
	}

	private List<Long> sumRecommendedNumber(Long userId) {
		return this.lambdaQuery().eq(ImUser::getRecommandUserId, userId).list().stream().map(ImUser::getId).collect(Collectors.toList());
	}

	@Override
	public IPage<ImUserVO> selectSpreadUserList(IPage<ImUser> page, Map<String, Object> user) {
		Long startTime = Func.toLong(user.remove("createTime_gt"), 0L);
		Long endTime = Func.toLong(user.remove("createTime_lt"), 0L);
		Object nickName = user.remove("nickName_like");
		QueryWrapper<ImUser> queryWrapper = Condition.getQueryWrapper(user, ImUser.class);
		queryWrapper.lambda()
			.select(ImUser::getId, ImUser::getNickName, ImUser::getHeadUrl, ImUser::getMobile, ImUser::getCreateTime)
			.eq(ImUser::getDetail, "ExtensionStaff")
			.between(startTime > 0 && endTime > 0, ImUser::getCreateTime, startTime, endTime)
			.like(Func.isNotEmpty(nickName), ImUser::getNickName, nickName)
			.orderByDesc(ImUser::getCreateTime);
		page = this.page(page, queryWrapper);
		List<ImUser> records = page.getRecords();
		List<ImUserVO> userList = new ArrayList<>();
		for (ImUser imUser : records) {
			ImUserVO userVO = new ImUserVO();
			userVO.setId(imUser.getId());
			userVO.setMobile(imUser.getMobile());
			userVO.setHeadUrl(imUser.getHeadUrl());
			userVO.setNickName(imUser.getNickName());
			userVO.setCreateTime(imUser.getCreateTime());
			List<Long> users = sumRecommendedNumber(imUser.getId());
			int recommendedNumber = users.size();
			if (recommendedNumber > 0) {
				userVO.setConsumptionMoney(walletHistoryService.sumConsumptionMoney(users, startTime, endTime));
			} else {
				userVO.setConsumptionMoney(BigDecimal.ZERO);
			}
			userVO.setRecommendedNumber(recommendedNumber);
			userList.add(userVO);
		}
		return PageUtil.toPage(page, userList);
	}

	@Override
	public List<SpreadUserExcelVo> exportSpreadUserList(Map<String, Object> user) {
		Long startTime = Func.toLong(user.remove("createTime_gt"), 0L);
		Long endTime = Func.toLong(user.remove("createTime_lt"), 0L);
		Object nickName = user.remove("nickName_like");
		QueryWrapper<ImUser> queryWrapper = Condition.getQueryWrapper(user, ImUser.class);
		queryWrapper.lambda()
			.select(ImUser::getId, ImUser::getNickName, ImUser::getHeadUrl, ImUser::getMobile)
			.eq(ImUser::getDetail, "ExtensionStaff")
			.like(Func.isNotEmpty(nickName), ImUser::getNickName, nickName)
			.orderByDesc(ImUser::getCreateTime);
		List<ImUser> list = this.list(queryWrapper);
		List<SpreadUserExcelVo> userList = new ArrayList<>();
		for (ImUser imUser : list) {
			SpreadUserExcelVo userVO = new SpreadUserExcelVo();
			userVO.setId(imUser.getId());
			userVO.setMobile(imUser.getMobile());
			userVO.setHeadUrl(imUser.getHeadUrl());
			userVO.setNickName(imUser.getNickName());
			List<Long> users = sumRecommendedNumber(imUser.getId());
			int recommendedNumber = users.size();
			if (recommendedNumber > 0) {
				userVO.setConsumptionMoney(walletHistoryService.sumConsumptionMoney(users, startTime, endTime));
			} else {
				userVO.setConsumptionMoney(BigDecimal.ZERO);
			}
			userVO.setRecommendedNumber(recommendedNumber);
			userList.add(userVO);
		}
		return userList;
	}

	@RedisLock(value = "generateBusinessUser", leaseTime = 10 * 60)
	@Transactional(rollbackFor = Exception.class)
	@Override
	public void generateBusinessUser(ImUser parentUser, Business business, Integer storesCount) {
		List<ImUser> users = new ArrayList<>();
		for (int i = 0; i < storesCount; i++) {
			String code = String.format("%04d", i + 1);
			users.add(getBusinessUser(parentUser, business, code));
		}
		boolean success = saveBatch(users);
		if (success) {
			List<Wallet> wallets = new ArrayList<>();
			List<UserPay> userPays = new ArrayList<>();
			List<Business> businesses = new ArrayList<>();
			for (ImUser user : users) {
				wallets.add(getWallet(user.getId()));
				userPays.add(getUserPay(user.getId()));
				businesses.add(getBusiness(business,user.getId()));
			}
			walletService.saveBatch(wallets);
			userPayService.saveBatch(userPays);
			businessService.saveBatch(businesses);
		}
	}

	@Override
	public List<ImUser> getUserList(String startTime, String endTime, String excludeUserIds) {
		Object[] userArray = new String[0];
		if (StringUtil.isNotBlank(excludeUserIds)) {
			userArray = excludeUserIds.split(",");
		}
		return lambdaQuery()
			.select(ImUser::getId,ImUser::getCreateTime,ImUser::getRecommandUserId)
			.ge(Func.isNotBlank(startTime), ImUser::getCreateTime, startTime)
			.lt(Func.isNotBlank(endTime), ImUser::getCreateTime, endTime)
			.notIn(Func.isNotEmpty(userArray), ImUser::getRecommandUserId, userArray)
			.list();
	}

	@Override
	public List<Long> getUserIdList(Object... recommendUserIdList) {
		if (Func.isEmpty(recommendUserIdList)) {
			return new ArrayList<>();
		}
		List<ImUser> list = lambdaQuery().select(ImUser::getId)
			.in(ImUser::getRecommandUserId, recommendUserIdList).list();
		return list.stream().map(ImUser::getId).collect(Collectors.toList());
	}

	@Override
	public List<ImUser> getUserList(List<Long> userIdList) {
		if (userIdList != null && userIdList.size() > 0) {
			return lambdaQuery()
				.in(ImUser::getId, userIdList).list();
		}
		return new ArrayList<>();
	}

	private ImUser getBusinessUser(ImUser parentUser, Business business, String code) {
		String salt = PasswordUtil.getSalt();
		return new ImUser()
			.setMobile(parentUser.getMobile().concat(code))
			.setUserName(parentUser.getUserName().concat(code))
			.setContryCode(parentUser.getContryCode())
			.setName(business.getNickName().concat(code))
			.setNickName(business.getNickName().concat(code))
			.setHeadUrl(parentUser.getHeadUrl())
			.setSalt(salt)
			.setRecommandUserId(0L)
			.setStatus(1)
			.setPwd(PasswordUtil.encrypt(PasswordUtil.toMd5(DEFAULT_PWD), salt))
			.setCreateTime(System.currentTimeMillis())
			.setIsBusiness(1)
			.setDetail("BusinessChainStoreUser");
	}

	private Wallet getWallet(long userId) {
		Wallet wallet = new Wallet();
		wallet.setUserId(userId);
		wallet.setMoney(BigDecimal.ZERO);
		wallet.setFrozen(BigDecimal.ZERO);
		wallet.setMerchantMoney(BigDecimal.ZERO);
		wallet.setLiveMoney(BigDecimal.ZERO);
		wallet.setStatus(YesNoEnum.是.getCode());
		return wallet;
	}

	private UserPay getUserPay(long userId) {
		String salt = PasswordUtil.getSalt();
		return new UserPay()
			.setUserId(userId)
			.setPayPwd(PasswordUtil.encrypt(PasswordUtil.toMd5(DEFAULT_PWD), salt))
			.setOldPwd("")
			.setCreateTime(System.currentTimeMillis())
			.setUpdateTime(System.currentTimeMillis())
			.setSalt(salt);
	}

	private Business getBusiness(Business parentBusiness,long userId) {
		Business business = new Business();
		BeanUtil.copyProperties(parentBusiness,business,Business.class);
		business.setUserId(userId);
		business.setCreateTime(System.currentTimeMillis());
		business.setUpdateTime(System.currentTimeMillis());
		business.setId(null);
		business.setAgentId(parentBusiness.getUserId());
		business.setCheckoutType(CheckoutType.统一结算.value);
		return business;
	}

	private QueryWrapper<ImUserVO> getImUserQw(ImUserDTO dto) {
		QueryWrapper<ImUserVO> wrapper = new QueryWrapper<>();
		wrapper
			.eq("contryCode","+886")
			.eq(Func.isNotEmpty(dto.getMobile()),"mobile",dto.getMobile())
			.eq(Func.isNotEmpty(dto.getName()),"name",dto.getName())
			.eq(Func.isNotEmpty(dto.getSex()),"sex",dto.getSex())
			.eq(Func.isNotEmpty(dto.getMail()),"mail",dto.getMail())
			.eq(Func.isNotEmpty(dto.getProvince()),"province",dto.getProvince())
			.eq(Func.isNotEmpty(dto.getBirthday()),"birthday",dto.getBirthday())
			.eq(Func.isNotEmpty(dto.getRemark()),"remark",dto.getRemark())
			.orderByDesc("createTime")
			;
		return wrapper;
	}

	/**
	 * 导出用戶通訊錄表
	 *
	 */
	@Override
	public List<ImUserExcelVO> exportExcelImUser(Map<String, Object> user) {
		Object startTime = user.remove("createTime_gt");
		Object endTime = user.remove("createTime_lt");
		QueryWrapper<ImUser> wrapper = Condition.getQueryWrapper(user, ImUser.class);
		wrapper
			.eq("contryCode","+886").lambda()
			.between(Func.isNotEmpty(startTime) && Func.isNotEmpty(endTime), ImUser::getCreateTime, startTime, endTime)
			.orderByDesc(ImUser::getCreateTime);
		List<ImUserExcelVO> list = baseMapper.exportExcelImUser(wrapper);
		list.forEach(item -> {
			if (item.getSex() == null){
				item.setSex("");
			}else if (item.getSex().equals("1")){
				item.setSex("男");
			}else if (item.getSex().equals("3")){
				item.setSex("");
			}else if (item.getSex().equals("0")){
				item.setSex("");
			}else if (item.getSex().equals("2")){
				item.setSex("女");
			}
			item.setMobile(item.getMobile().substring(4));
			item.setGroup("PGTalk用戶");
			item.setBirthday("");
			item.setProvince("");
		});
		return list;
	}

	@Override
	public ImUser findMobileByUser(Long userId) {
		return this.baseMapper.selectById(userId);
	}
}
