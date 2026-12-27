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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.utils.PageUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.CheckoutType;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.excel.BusinessAgentWithdrawExcelVo;
import org.springblade.im.finance.entity.BusinessAgentWithdraw;
import org.springblade.im.finance.entity.BusinessAgentWithdrawDetail;
import org.springblade.im.finance.entity.ExtendData;
import org.springblade.im.finance.entity.Withdraw;
import org.springblade.im.finance.enums.*;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.vo.BusinessAgentWithdrawDetailVO;
import org.springblade.im.finance.vo.BusinessAgentWithdrawVO;
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.live.enums.AgentLiveWithdrawStatusEnum;
import org.springblade.im.live.enums.AgentWithdrawCheckoutPeriod;
import org.springblade.im.mapper.BusinessAgentWithdrawMapper;
import org.springblade.im.model.vo.WithdrawDetailDTO;
import org.springblade.im.service.*;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.entity.Business;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商家代理商结算报表 服务实现类
 *
 * @author BladeX
 * @since 2021-08-26
 */
@Slf4j
@Service
public class BusinessAgentWithdrawServiceImpl extends ServiceImpl<BusinessAgentWithdrawMapper, BusinessAgentWithdraw> implements IBusinessAgentWithdrawService {

	@Autowired
	private ILiveAgentWithdrawService liveAgentWithdrawService;

	@Autowired
	private ILiveAgentService liveAgentService;

	@Autowired
	private IBusinessService businessService;

	@Autowired
	private IConsumerTransferRecordService consumerTransferRecordService;

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private IBusinessAgentWithdrawDetailService businessAgentWithdrawDetailService;

	@Autowired
	private IConsumerRefundRecordService consumerRefundRecordService;

	@Autowired
	private IWithdrawService withdrawService;

	@Override
	public IPage<BusinessAgentWithdrawVO> selectBusinessAgentWithdrawPage(IPage<BusinessAgentWithdrawVO> page, Wrapper<BusinessAgentWithdrawVO> queryWrapper) {
		return page.setRecords(baseMapper.selectBusinessAgentWithdrawPage(page, queryWrapper));
	}

	@Override
	public List<BusinessAgentWithdrawExcelVo> exportBusinessAgentWithdraw(BusinessAgentWithdrawVO businessAgentWithdraw) {
		List<BusinessAgentWithdrawExcelVo> list = baseMapper.exportBusinessAgentWithdraw(Condition.getQueryWrapper(businessAgentWithdraw));
		list.forEach(item -> {
			if (Func.isNotBlank(item.getExtendData())) {
				ExtendData extendData = JSONObject.parseObject(item.getExtendData(), ExtendData.class);
				item.setAccount(extendData.getAccount());
				item.setBankName(extendData.getBankName());
				item.setBankBranch(extendData.getBankBranch());
				item.setPayee(extendData.getPayee());
			}
			String payType = item.getPayType();
			if (StringUtils.isEmpty(payType) || Integer.parseInt(payType) == PayType.PGP.getCode()) {
				item.setPayType("PGP");
			} else if (Integer.parseInt(payType) == PayType.信用卡.getCode()) {
				item.setPayType("信用卡");
			}
			item.setStatus(AgentLiveWithdrawStatusEnum.acquireByCode(Integer.parseInt(item.getStatus())).getValue());
			item.setCheckoutPeriod(AgentWithdrawCheckoutPeriod.acquireByCode(Integer.parseInt(item.getCheckoutPeriod())).getValue());
		});
		return list;
	}

	@GlobalTransactional
	@Override
	public R automaticBusinessSettlement(Integer checkoutPeriod, String date) {
		LocalDate now;
		if (Func.isNotBlank(date)) {
			now = LocalDate.parse(date);
		} else {
			now = LocalDate.now();
		}
		String withdrawScope = liveAgentWithdrawService.getWithdrawScope(checkoutPeriod, now);
		if (Func.isBlank(withdrawScope)) {
			return R.fail("结算范围错误");
		}
		String[] split = Func.split(withdrawScope, "~");
		String startTime = split[0];
		String endTime = split[1];
		startTime = startTime + " 00:00:00";
		endTime = endTime + " 23:59:59";
		List<LiveAgent> agentList = liveAgentService.getLiveAgentList(2, checkoutPeriod, IsEnable.enabled.getCode());
		for (LiveAgent liveAgent : agentList) {
			List<Long> agentBusinessList = businessService.getAgentBusinessList(liveAgent.getUserId(), CheckoutType.统一结算);
			if (agentBusinessList.isEmpty()) {
				log.info("代理商：{}没有下线商家", liveAgent.getUserId());
				continue;
			}
			// 总收益
			BigDecimal totalRevenue = consumerTransferRecordService.countAgentBusinessUserConsumption(agentBusinessList, startTime, endTime);
			BigDecimal refundMoney = consumerRefundRecordService.countAgentBusinessUserConsumption(agentBusinessList, startTime, endTime);
			totalRevenue = totalRevenue.subtract(refundMoney);

			if (BigDecimal.ZERO.compareTo(totalRevenue) >= 0) {
				if (refundMoney.compareTo(BigDecimal.ZERO) > 0) {
					log.info("代理商：{}，收益：{}，退款：{}，收益退款相抵消，更新提现状态", liveAgent.getUserId(), totalRevenue, refundMoney);
					consumerTransferRecordService.updateWithdrawStatus(agentBusinessList, startTime, endTime);
					consumerRefundRecordService.updateWithdrawStatus(agentBusinessList,startTime,endTime);
					continue;
				}
				log.info("代理商：{}没有收益不结算", liveAgent.getUserId());
				continue;
			}
			BigDecimal userHandlingFee = liveAgent.getPlatformCommission();
			// 计算手续费
			BigDecimal handlingFee = BigDecimal.ZERO;
			if (Objects.nonNull(userHandlingFee)) {
				// 手续费 比例
				BigDecimal scale = MoneyFormatUtils.div(userHandlingFee, new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
				handlingFee = MoneyFormatUtils.mul(totalRevenue, scale, MoneyFormatUtils.MONEY_PRECISION, BigDecimal.ROUND_HALF_UP);
			}

			// 计算比值
			BigDecimal realAmount = MoneyFormatUtils.sub(totalRevenue, handlingFee,0, BigDecimal.ROUND_HALF_UP);

			ExtendData extendData = new ExtendData();
			extendData.setBankName(liveAgent.getBankName());
			extendData.setBankBranch(liveAgent.getBankBranchName());
			extendData.setAccount(liveAgent.getAccount());
			extendData.setPayee(liveAgent.getPayee());

			BusinessAgentWithdraw businessAgentWithdraw = new BusinessAgentWithdraw();
			businessAgentWithdraw.setUserId(liveAgent.getUserId());
			businessAgentWithdraw.setExtendData(Func.toJson(extendData));
			businessAgentWithdraw.setAmount(totalRevenue);
			businessAgentWithdraw.setHandlingFee(handlingFee);
			businessAgentWithdraw.setRealAmount(realAmount);
			businessAgentWithdraw.setPayType(1);
			businessAgentWithdraw.setStatus(ReviewStatus.ING.getCode());
			businessAgentWithdraw.setRemark("");
			businessAgentWithdraw.setCreateTime(LocalDateTime.now());
			businessAgentWithdraw.setUpdateTime(LocalDateTime.now());
			businessAgentWithdraw.setCheckoutPeriod(checkoutPeriod);
			businessAgentWithdraw.setWithdrawScope(withdrawScope);
			businessAgentWithdraw.setCheckoutMode(CheckoutType.统一结算.value);
			this.save(businessAgentWithdraw);

			log.info("代理商：{}开始提现, 总收益：{}, 手续费：{}, 提现金额：{}", liveAgent.getUserId(), totalRevenue, handlingFee, realAmount);

			// 处理下线资金
			processOfflineFunds(liveAgent.getUserId(), agentBusinessList, startTime, endTime, WithdrawType.BUSINESS, businessAgentWithdraw,withdrawScope);
		}
		return R.status(true);
	}

	@Override
	public IPage<BusinessAgentWithdrawDetailVO> selectWithdrawDetailList(IPage<Object> page, WithdrawDetailDTO withdrawDetailDTO) {
		return PageUtil.toPage(page, selectLiveWithdrawDetailList(withdrawDetailDTO));
	}

	@Override
	public R submit(BusinessAgentWithdraw businessAgentWithdraw) {
		BusinessAgentWithdraw withdraw = this.getById(businessAgentWithdraw.getId());
		if (Func.isEmpty(withdraw)) {
			return R.fail("結賬單號不存在");
		}
		if (!ReviewStatus.ING.getCode().equals(withdraw.getStatus())) {
			return R.fail("結賬已處理");
		}
		LocalDateTime now = LocalDateTime.now();
		if (AgentLiveWithdrawStatusEnum.出款中.getCode().equals(businessAgentWithdraw.getStatus())) {
			businessAgentWithdraw.setRealAmount(businessAgentWithdraw.getAmount());
		}
		if (AgentLiveWithdrawStatusEnum.不通過.getCode().equals(businessAgentWithdraw.getStatus())) {
			businessAgentWithdraw.setCompleteTime(now);
		}
		businessAgentWithdraw.setReviewTime(now);
		return R.status(this.updateById(businessAgentWithdraw));
	}


	/**
	 * 处理下线资金
	 *
	 * @param agentId
	 * @param businessList
	 * @param startTime
	 * @param endTime
	 * @param withdrawType
	 * @param businessAgentWithdraw
	 */
	public void processOfflineFunds(Long agentId, List<Long> businessList, String startTime, String endTime, WithdrawType withdrawType, BusinessAgentWithdraw businessAgentWithdraw, String withdrawScope) {
		WalletAccountEnum walletAccount;
		MoneyTypeEnum moneyType;
		List<Map<String, Object>> offlineList;

		walletAccount = WalletAccountEnum.商家账户;
		moneyType = MoneyTypeEnum.代理商商家提现支出;
		offlineList = consumerTransferRecordService.getAgentBusinessUserConsumptionList(businessList, startTime, endTime);
		List<Map<String, Object>> agentBusinessUserConsumptionRefundList = consumerRefundRecordService.getAgentBusinessUserConsumptionRefundList(businessList, startTime, endTime);
		Map<Long,BigDecimal> data = new HashMap<>();
		for (Map<String,Object> map: agentBusinessUserConsumptionRefundList) {
			data.put(Func.toLong(map.get("userId")),new BigDecimal(map.get("total").toString()));
		}

		List<BusinessAgentWithdrawDetail> list = new ArrayList<>();
		for (Map<String, Object> map : offlineList) {
			Long anchorId = Func.toLong(map.get("userId"));
			BigDecimal total = new BigDecimal(Func.toStr(map.get("total")));
			BigDecimal refund = data.getOrDefault(anchorId,BigDecimal.ZERO);
			BigDecimal realMoney = total.subtract(refund);
			String content = String.format("代理商商家提現：%s, 退款金額：%s, 實際提現金額: %s", MoneyFormatUtils.toString(total), MoneyFormatUtils.toString(refund), MoneyFormatUtils.toString(realMoney));
			R<Long> transaction = financeClient.singleTransaction(anchorId, anchorId, realMoney, content, businessAgentWithdraw.getId().toString(), IncomeAndExpenses.支出.getCode(), walletAccount.getCode(), moneyType.getCode());
			if (!transaction.isSuccess()) {
				throw new ServiceException("代理商商家提現扣除失败");
			}
			log.info("代理商:{}, 商家：{}, {}总收益：{}， 退款：{}, 实际提現金额：{}", agentId, anchorId, withdrawType.name(), total, refund, realMoney);
			BusinessAgentWithdrawDetail businessAgentWithdrawDetail = new BusinessAgentWithdrawDetail();
			businessAgentWithdrawDetail.setUserId(anchorId);
			businessAgentWithdrawDetail.setAmount(total);
			businessAgentWithdrawDetail.setRefund(refund);
			businessAgentWithdrawDetail.setRealMoney(realMoney);
			businessAgentWithdrawDetail.setWithdrawId(businessAgentWithdraw.getId());
			businessAgentWithdrawDetail.setWithdrawScope(withdrawScope);
			list.add(businessAgentWithdrawDetail);

		}
		if (list.size() > 0) {
			businessAgentWithdrawDetailService.saveBatch(list);
			consumerTransferRecordService.updateWithdrawStatus(businessList, startTime, endTime);
			consumerRefundRecordService.updateWithdrawStatus(businessList,startTime,endTime);

			Withdraw withdraw = buildWithdraw(businessAgentWithdraw);
			withdrawService.save(withdraw);
		}
	}

	private Withdraw buildWithdraw (BusinessAgentWithdraw businessAgentWithdraw){
		BigDecimal amount = businessAgentWithdraw.getAmount();
		Withdraw withdraw = new Withdraw();
		withdraw.setUserId(businessAgentWithdraw.getUserId());
		withdraw.setDestId("");
		withdraw.setAmount(amount);
		withdraw.setExtendData(JSONObject.parseObject(businessAgentWithdraw.getExtendData(), ExtendData.class));
		withdraw.setPayType(businessAgentWithdraw.getPayType());
		withdraw.setCreateTime(System.currentTimeMillis());
		withdraw.setUpdateTime(System.currentTimeMillis());
		withdraw.setWithdrawType(0);
		withdraw.setMoney(businessAgentWithdraw.getRealAmount());
		withdraw.setRealAmount(amount);
		withdraw.setHandlingFee(businessAgentWithdraw.getHandlingFee());
		withdraw.setStatus(WithdrawStatus.待审核.getCode());
		withdraw.setRemark("結算單號編號：" + businessAgentWithdraw.getId());
		return withdraw;
	}

	/**
	 * 商家提现详情
	 *
	 * @param withdrawDetailDTO
	 * @return
	 */
	private List<BusinessAgentWithdrawDetailVO> selectLiveWithdrawDetailList(WithdrawDetailDTO withdrawDetailDTO) {
		List<Business> anchorUserList = businessService.getAgentBusinessUserList(withdrawDetailDTO.getAgentId(), withdrawDetailDTO.getUserId(), withdrawDetailDTO.getUserName());
		if (anchorUserList.isEmpty()) {
			return new ArrayList<>();
		}
		Map<Long, String> map = anchorUserList.stream().collect(Collectors.toMap(
			business -> Optional.ofNullable(business).map(Business::getUserId).orElse(0L),
			business -> Optional.ofNullable(business).map(Business::getNickName).orElse(""),
			(key1, key2) -> key2)
		);
		List<BusinessAgentWithdrawDetail> list = businessAgentWithdrawDetailService.list(Wrappers.<BusinessAgentWithdrawDetail>lambdaQuery()
			.eq(BusinessAgentWithdrawDetail::getWithdrawId, withdrawDetailDTO.getWithdrawId()));
		List<BusinessAgentWithdrawDetailVO> businessAgentWithdrawDetailVOList = new ArrayList<>();
		BusinessAgentWithdrawDetailVO businessAgentWithdrawDetailVO = null;
		for (BusinessAgentWithdrawDetail objectMap : list) {
			businessAgentWithdrawDetailVO = new BusinessAgentWithdrawDetailVO();
			BeanUtil.copy(objectMap, businessAgentWithdrawDetailVO);
			businessAgentWithdrawDetailVO.setNickName(map.get(objectMap.getUserId()));
			businessAgentWithdrawDetailVOList.add(businessAgentWithdrawDetailVO);
		}
		return businessAgentWithdrawDetailVOList;
	}

	public static void main(String[] args) {
		List<Business> anchorUserList = new ArrayList<>();

		Business business1 = new Business();
		business1.setUserId(1L);
		business1.setNickName("1223");
		anchorUserList.add(business1);

		Business business2 = new Business();
		business2.setUserId(2L);
//		business2.setNickName("12232");
		anchorUserList.add(business2);

//		Map<Long, String> map = anchorUserList.stream().collect(Collectors.toMap(Business::getUserId, Business::getNickName));
		Map<Long, String> map = anchorUserList.stream().collect(Collectors.toMap(
			business -> Optional.ofNullable(business).map(Business::getUserId).orElse(0L),
			business -> Optional.ofNullable(business).map(Business::getNickName).orElse(""),
			(key1, key2) -> key2)
		);
		System.out.println(map);
	}
}
