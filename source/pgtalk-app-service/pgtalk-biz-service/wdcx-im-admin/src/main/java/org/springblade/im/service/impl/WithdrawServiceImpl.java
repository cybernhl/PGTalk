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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.vo.BusinessInvoiceInfo;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.CheckoutType;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.excel.WithdrawExcelVo;
import org.springblade.im.finance.dto.WithdrawDTO;
import org.springblade.im.finance.entity.*;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.enums.WithdrawStatusEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.vo.WithdrawVO;
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.mapper.WithdrawMapper;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.BusinessInvoice;
import org.springblade.im.user.entity.BusinessPayment;
import org.springblade.system.cache.DictCache;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 提现记录 服务实现类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Slf4j
@Service
public class WithdrawServiceImpl extends ServiceImpl<WithdrawMapper, Withdraw> implements IWithdrawService {

	@Autowired
	private IBusinessPaymentService businessPaymentService;
	@Autowired
	private IBusinessService businessService;
	@Autowired
	private IWalletService walletService;
	@Autowired
	private IConsumerRefundRecordService refundRecordService;
	@Autowired
	private IConsumerTransferRecordService transferRecordService;
	@Autowired
	private IMohistService mohistService;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private IBusinessAgentWithdrawService businessAgentWithdrawService;
	@Autowired
	private ILiveAgentWithdrawService liveAgentWithdrawService;
	@Autowired
	private ILiveAgentService liveAgentService;
	@Autowired
	private IConsumerTransferRecordService consumerTransferRecordService;
	@Autowired
	private IBusinessAgentWithdrawDetailService businessAgentWithdrawDetailService;
	@Autowired
	private IElectronInvoiceService electronInvoiceService;
	@Autowired
	private IBusinessInvoiceService businessInvoiceService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Override
	public IPage<WithdrawVO> selectWithdrawPage(IPage<WithdrawVO> page, WithdrawDTO withdraw,Long agentId) {
		QueryWrapper<WithdrawVO> queryWrapper = getWithdrawQw(withdraw,agentId);
		return page.setRecords(baseMapper.selectWithdrawPage(page, queryWrapper));
	}


	@Override
	public WithdrawVO detail(Long id) {
		return baseMapper.selectWithdrawById(id);
	}


	@Override
	public List<WithdrawExcelVo> exportWithdraw(WithdrawDTO withdrawDTO,Long agentId) {
		QueryWrapper<WithdrawVO> queryWrapper = getWithdrawQw(withdrawDTO,agentId);
		List<WithdrawExcelVo> withdrawList = baseMapper.exportWithdraw(queryWrapper);
		withdrawList.forEach(withdraw -> {
			withdraw.setStatus(DictCache.getValue("withdraw_status", withdraw.getStatus()));
			withdraw.setPayType(DictCache.getValue("withdraw_pay_type", withdraw.getPayType()));
			if (StringUtils.isNotBlank(withdraw.getExtendDataStr())) {
				JSONObject jsonObject = JSONObject.parseObject(withdraw.getExtendDataStr());
				withdraw.setAccount(jsonObject.getString("account"));
				withdraw.setPayee(jsonObject.getString("payee"));
			}
		});
		return withdrawList;
	}

	/**
	 * 查詢條件
	 *
	 * @author Tyd
	 * @date 2020/5/13 17:17
	 */
	private QueryWrapper<WithdrawVO> getWithdrawQw(WithdrawDTO withdraw,Long agentId) {
		QueryWrapper<WithdrawVO> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.ge(Func.isNotEmpty(withdraw.getApplyStartTime()) && Func.isNotEmpty(withdraw.getApplyEndTime()), "w.create_time", withdraw.getApplyStartTime())
			.le(Func.isNotEmpty(withdraw.getApplyStartTime()) && Func.isNotEmpty(withdraw.getApplyEndTime()), "w.create_time", withdraw.getApplyEndTime())
			.ge(Func.isNotEmpty(withdraw.getCompleteStartTime()) && Func.isNotEmpty(withdraw.getCompleteEndTime()), "w.complete_time", withdraw.getCompleteStartTime())
			.le(Func.isNotEmpty(withdraw.getCompleteStartTime()) && Func.isNotEmpty(withdraw.getCompleteEndTime()), "w.complete_time", withdraw.getCompleteEndTime())
			.like(Func.isNotBlank(withdraw.getNickName()), "b.nick_name", withdraw.getNickName())
			.eq(Func.isNotEmpty(withdraw.getUserId()), "b.user_id", withdraw.getUserId())
			.and(Func.isNotEmpty(agentId), item -> item.eq("b.agent_id", agentId).or(item1 -> item1.eq("b.user_id", agentId).eq("b.agent_id", 0)))
			.eq(Func.isNotEmpty(withdraw.getStatus()), "w.status", withdraw.getStatus())
			.eq(Func.isNotEmpty(withdraw.getPayType()), "w.pay_type", withdraw.getPayType())
			.eq(Func.isNotEmpty(withdraw.getDestId()), "w.dest_id", withdraw.getDestId())
			.eq(Func.isNotEmpty(withdraw.getWithdrawType()), "w.withdraw_type", withdraw.getWithdrawType())
			.eq(Func.isNotEmpty(withdraw.getId()), "w.id", withdraw.getId())
			.orderByDesc("w.create_time")
		;
		return queryWrapper;
	}

	/**
	 * 批量結賬
	 *
	 * @author Tyd
	 * @date 2020/5/19 17:16
	 */
	@Override
	@RedisLock("BatchBillPlease")
	public R batchBillPlease(List<Long> ids) {
		List<Withdraw> list = Lists.newLinkedList();
		for (Long id : ids) {
			Withdraw withdraw = this.getById(id);
			// 跳過非審核中的數據
			if (withdraw.getStatus() != 0) {
				continue;
			}
			Long userId = withdraw.getUserId();
			// 默認獲取銀行卡
			BusinessPayment businessPayment = businessPaymentService.getBusinessPayment(userId, 0);
			ExtendData extendData = new ExtendData();
			BeanUtil.copyProperties(businessPayment, extendData);
			withdraw.setExtendData(extendData);
			withdraw.setStatus(1);
			withdraw.setPayType(0);
			withdraw.setUpdateTime(System.currentTimeMillis());
			list.add(withdraw);
		}
		if (list.size() > 0) {
			this.updateBatchById(list);
		}
		return R.success("處理成功");
	}

	@Override
	public List<Withdraw> getWithdrawList(Integer status) {
		return this.lambdaQuery().eq(Withdraw::getStatus, status).list();
	}

	/**
	 * 批量发起結賬
	 *
	 * @author Tyd
	 * @date 2020/5/19 17:16
	 */
	@Override
	@GlobalTransactional
	public R batchSquareAccounts(Integer checkoutPeriod) {

		String value = StringUtils.defaultString(ParamCache.getValue(ParamConstant.WITHDRAW_LIMIT), "50");

		BigDecimal limit = new BigDecimal(value);

		List<Business> businessList = businessService.getEnableBusinessList(checkoutPeriod, CheckoutType.独立结算.value);

		List<Wallet> list = walletService.list(Wrappers.<Wallet>lambdaQuery().ge(Wallet::getMerchantMoney, limit));

		Map<Long, BigDecimal> businessMoneyMap = list.stream().collect(Collectors.toMap(Wallet::getUserId, Wallet::getMerchantMoney));

		for (Business business : businessList) {

			Long userId = business.getUserId();

			if (Func.isEmpty(businessMoneyMap.get(userId))) {
				continue;
			}

			BigDecimal money = walletService.getMoney(userId, WalletAccountEnum.商家账户);

			String content = "商家结帐,提现:" + money.toPlainString();

			log.info("商家：{}, 結賬金額：{}", userId, money);

			R<Long> transaction = financeClient.singleTransaction(userId, userId, money, content, "", IncomeAndExpenses.支出.getCode(), WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.TX.getCode());
			if (!transaction.isSuccess()) {
				log.error("商家：{}, 結賬金額：{}, 結賬失敗", userId, money);
				throw new ServiceException("商家提现失败");
			}

			BigDecimal handlingFee = BigDecimal.ZERO;

			if (Objects.nonNull(business.getHandlingFee())) {
				// 手续费 比例
				BigDecimal scale = MoneyFormatUtils.div(business.getHandlingFee(), new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
				handlingFee = MoneyFormatUtils.mul(money, scale, 0, BigDecimal.ROUND_HALF_UP);
			}
			Long businessAgentWithdrawId = 0L;
			BigDecimal realAmount = MoneyFormatUtils.sub(money, handlingFee, 0, BigDecimal.ROUND_HALF_UP);
			if (business.getAgentId() != null && business.getAgentId() > 0) {
				LiveAgent liveAgent = liveAgentService.getByUserId(business.getAgentId(), 2);
				if (liveAgent != null) {
					ExtendData extendData = new ExtendData();
					extendData.setBankName(liveAgent.getBankName());
					extendData.setBankBranch(liveAgent.getBankBranchName());
					extendData.setAccount(liveAgent.getAccount());
					extendData.setPayee(liveAgent.getPayee());
					LocalDate now = LocalDate.now();
					Integer agentCheckoutPeriod;
					if (checkoutPeriod == 0) {
						agentCheckoutPeriod = 1;
					} else {
						agentCheckoutPeriod = 2;
					}
					String withdrawScope = liveAgentWithdrawService.getWithdrawScope(agentCheckoutPeriod, now);
					BusinessAgentWithdraw businessAgentWithdraw = new BusinessAgentWithdraw();
					businessAgentWithdraw.setUserId(business.getAgentId());
					businessAgentWithdraw.setExtendData(Func.toJson(extendData));
					businessAgentWithdraw.setAmount(money);
					businessAgentWithdraw.setHandlingFee(handlingFee);
					businessAgentWithdraw.setPayType(1);
					businessAgentWithdraw.setStatus(ReviewStatus.ING.getCode());
					businessAgentWithdraw.setRemark("");
					businessAgentWithdraw.setCreateTime(LocalDateTime.now());
					businessAgentWithdraw.setUpdateTime(LocalDateTime.now());
					businessAgentWithdraw.setRealAmount(realAmount);
					businessAgentWithdraw.setCheckoutPeriod(agentCheckoutPeriod);
					businessAgentWithdraw.setWithdrawScope(withdrawScope);
					businessAgentWithdraw.setCheckoutMode(CheckoutType.独立结算.value);
					businessAgentWithdrawService.save(businessAgentWithdraw);

					businessAgentWithdrawId = businessAgentWithdraw.getId();

					BusinessAgentWithdrawDetail businessAgentWithdrawDetail = new BusinessAgentWithdrawDetail();
					businessAgentWithdrawDetail.setUserId(business.getUserId());
					businessAgentWithdrawDetail.setAmount(money);
					businessAgentWithdrawDetail.setRefund(BigDecimal.ZERO);
					businessAgentWithdrawDetail.setRealMoney(realAmount);
					businessAgentWithdrawDetail.setWithdrawId(businessAgentWithdrawId);
					businessAgentWithdrawDetail.setWithdrawScope(withdrawScope);
					businessAgentWithdrawDetailService.save(businessAgentWithdrawDetail);

				}
			}

			Withdraw withdraw = new Withdraw();
			withdraw.setUserId(userId);
			withdraw.setDestId(transaction.getData().toString());
			withdraw.setAmount(money);
			withdraw.setRealAmount(money);
			withdraw.setMoney(realAmount);
			withdraw.setHandlingFee(handlingFee);
			withdraw.setStatus(0);
			withdraw.setWithdrawType(0);
			withdraw.setCreateTime(System.currentTimeMillis());
			withdraw.setUpdateTime(System.currentTimeMillis());
			if (business.getAgentId() != null && business.getAgentId() > 0 && businessAgentWithdrawId > 0) {
				withdraw.setRemark("結算單號編號：" + businessAgentWithdrawId);
			}
			save(withdraw);
			consumerTransferRecordService.updateWithdrawStatus(userId);
		}
		return R.success("成功");
	}


	@Override
	@GlobalTransactional
	public R updateWithdraw(Withdraw withdraw) {
		Withdraw service = this.getById(withdraw.getId());
		if (Func.isEmpty(service)) {
			return R.status(false);
		}
		if (!(service.getStatus().equals(WithdrawStatusEnum.待审核.getCode()) || service.getStatus().equals(WithdrawStatusEnum.结帐中.getCode()))) {
			return R.status(false);
		}
		if (WithdrawStatusEnum.已完成.getCode().equals(withdraw.getStatus()) || WithdrawStatusEnum.已取消.getCode().equals(withdraw.getStatus())) {
			withdraw.setCompleteTime(System.currentTimeMillis());
		}
		withdraw.setUpdateTime(System.currentTimeMillis());
		boolean flag = this.updateById(withdraw);
		if (flag) {
			Withdraw result = this.getById(withdraw.getId());
			Long userId = result.getUserId();
			if (WithdrawStatusEnum.已取消.getCode().equals(result.getStatus())) {
				BigDecimal amount = result.getRealAmount();
				if (Func.isEmpty(amount)) {
					amount = result.getAmount();
				}
				String remark = Func.toStr(withdraw.getRemark(), "提現取消");
				R<Long> transaction = financeClient.singleTransaction(userId, userId, amount, remark, withdraw.getId().toString(), IncomeAndExpenses.收入.getCode(), WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.提现取消.getCode());
				if (!transaction.isSuccess()) {
					throw new ServiceException("商家提现取消失败");
				}

				result.setRefundAmount(result.getAmount());
				result.setRefundWalletId(transaction.getData().toString());
				boolean update = this.updateById(result);
				if (!update) {
					throw new ServiceException("商家提现取消失败");
				}
			}
			if (WithdrawStatusEnum.已完成.getCode().equals(result.getStatus())) {
				refundRecordService.updateWithdrawStatus(withdraw.getUserId());
				transferRecordService.updateWithdrawStatus(withdraw.getUserId());
				asyncTaskExecutor.execute(() -> {
					try {
						if (YesNoEnum.是.getCode().equals(result.getIsCreateHandlingFeeInvoice()) && result.getHandlingFee().compareTo(BigDecimal.ZERO) > 0) {
							Business business = businessService.getByUserId(userId);
							BusinessInvoiceInfo businessInvoiceInfo = new BusinessInvoiceInfo();
							if (business.getCreateInvoiceType() == 1) {
								BusinessInvoice businessInvoice = businessInvoiceService.getBusinessInvoice(userId);
								if (Func.isNotEmpty(businessInvoice)) {
									BeanUtil.copy(businessInvoice, businessInvoiceInfo);
								}
							}
							log.info("用戶：{}，訂單號：{}開立發票===={}", userId, result.getId(), Func.toJson(businessInvoiceInfo));
							electronInvoiceService.createCompanyInvoice(userId, result.getId().toString(), business.getCreateInvoiceType(), 1, 0, result.getHandlingFee(), businessInvoiceInfo);
						}
					} catch (Exception e) {
						log.error("開具發票失敗：{}", e.getMessage(), e);
					}
					mohistService.use(userId, result.getId().toString(), result.getRealAmount(), 1);
				});
			}
		}
		return R.status(flag);
	}

	@Override
	@GlobalTransactional
	public R updateWithdrawRefundAmount(Withdraw withdraw) {
		Withdraw service = this.getById(withdraw.getId());
		if (Func.isEmpty(service)) {
			return R.fail("提现记录不存在");
		}
		if (Func.isNotEmpty(service.getRefundAmount())) {
			return R.fail("请勿重复修改退还金额");
		}
		if (Func.isEmpty(withdraw.getRefundAmount())) {
			return R.fail("退还金额不能为空");
		}
		BigDecimal refundAmount = withdraw.getRefundAmount();
		BigDecimal amount = service.getRealAmount();
		if (Func.isEmpty(amount)) {
			amount = service.getAmount();
		}
		BigDecimal realAmount = amount.subtract(refundAmount);
		if (realAmount.compareTo(BigDecimal.ZERO) <= 0) {
			return R.fail("退还金额有误！");
		}
		Long userId = service.getUserId();
		Business business = businessService.selectBusinessByUserId(userId);
		if (Func.isEmpty(business)) {
			return R.fail("商家不存在");
		}

		String remark = Func.toStr(withdraw.getRefundRemark(), "提現退回");

		R<Long> transaction = financeClient.singleTransaction(userId, userId, refundAmount, remark, withdraw.getId().toString(), IncomeAndExpenses.收入.getCode(), WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.提现退还.getCode());
		if (!transaction.isSuccess()) {
			throw new ServiceException("商家提现退回失败");
		}

		BigDecimal handlingFee = BigDecimal.ZERO;
		if (Objects.nonNull(business.getHandlingFee())) {
			// 手续费 比例
			BigDecimal scale = business.getHandlingFee().divide(new BigDecimal("100"), 8, RoundingMode.valueOf(BigDecimal.ROUND_DOWN));
			handlingFee = realAmount.multiply(scale).setScale(0, BigDecimal.ROUND_HALF_UP);
		}
		service.setMoney(realAmount.subtract(handlingFee).setScale(0, BigDecimal.ROUND_HALF_UP));
		service.setHandlingFee(handlingFee);
		service.setRealAmount(realAmount);
		service.setRefundAmount(withdraw.getRefundAmount());
		service.setRefundWalletId(transaction.getData().toString());
		service.setRefundRemark(withdraw.getRefundRemark());
		boolean flag = this.updateById(service);
		if (!flag) {
			throw new ServiceException("商家提现退回失败");
		}
		return R.status(true);
	}


	@Override
	public BigDecimal sumWithdrawSuccessTotal(Integer status) {
		Map<String, Object> map = this.getMap(Wrappers.<Withdraw>query().select("IFNULL(sum(amount),0) as total ").lambda().eq(Withdraw::getStatus, status));
		return new BigDecimal(map.get("total").toString());
	}

	@Override
	public BigDecimal sumWithdrawVerifyTotal() {
		Map<String, Object> map = this.getMap(Wrappers.<Withdraw>query().select("IFNULL(sum(amount),0) as total ").lambda().eq(Withdraw::getStatus, 0).or().eq(Withdraw::getStatus, 1));
		return new BigDecimal(map.get("total").toString());
	}
}
