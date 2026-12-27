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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.axis.AxisProperties;
import org.apache.axis.client.Call;
import org.apache.axis.types.Schema;
import org.apache.commons.lang.StringEscapeUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springblade.common.constant.ParamConstant;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.*;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.config.LinePayConfig;
import org.springblade.im.excel.LineRechargeRecordExcelVo;
import org.springblade.im.finance.dto.LinePayRefundDTO;
import org.springblade.im.finance.dto.LineRechargeRecordDTO;
import org.springblade.im.finance.entity.*;
import org.springblade.im.finance.enums.*;
import org.springblade.im.finance.feign.ILineRechargeRecordClient;
import org.springblade.im.finance.vo.LineRechargeRecordVO;
import org.springblade.im.mapper.LineRechargeRecordMapper;
import org.springblade.im.model.dto.BankOrderDTO;
import org.springblade.im.model.vo.BankOrderCallBackVO;
import org.springblade.im.mq.sender.FanoutSender;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springblade.common.utils.ElectronInvoiceUtil;
import org.springblade.im.util.XSteamUtil;
import org.springblade.im.wrapper.LineRechargeRecordWrapper;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.xml.namespace.QName;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * ATM線下充值記錄 服务实现类
 *
 * @author BladeX
 * @since 2020-04-12
 */
@Slf4j
@Service
@Validated
public class LineRechargeRecordServiceImpl extends ServiceImpl<LineRechargeRecordMapper, LineRechargeRecord> implements ILineRechargeRecordService {

	@Autowired
	private IWalletService walletService;

	@Autowired
	private IRechargeRecordService rechargeRecordService;

	@Autowired
	private IWalletHistoryService walletHistoryService;

	@Autowired
	private IUserService userService;

	@Autowired
	private IRecommendActivityService recommendActivityService;

	@Autowired
	private IRegisterActivityService registerActivityService;

	@Autowired
	private IMohistService mohistService;

	@Autowired
	private IElectronInvoiceService electronInvoiceService;

	@Autowired
	private ILineRechargeRecordClient lineRechargeRecordClient;

	@Autowired
	private LinePayConfig linePayConfig;

	@Autowired
	private FanoutSender fanoutSeeder;

	@Autowired
	private DtpExecutor asyncTaskExecutor;


	@Override
	public IPage<LineRechargeRecordVO> selectLineRechargeRecordPage(IPage<LineRechargeRecordVO> page, LineRechargeRecordDTO lineRechargeRecord) {


//		QueryWrapper<LineRechargeRecordVO> queryWrapper = new QueryWrapper<>();
//		queryWrapper
//			.like(Func.isNotEmpty(lineRechargeRecord.getId()), "id", lineRechargeRecord.getId())
//			.like(Func.isNotEmpty(lineRechargeRecord.getUserId()), "user_id", lineRechargeRecord.getUserId())
//			.like(Func.isNotBlank(lineRechargeRecord.getNickName()), "nickName", lineRechargeRecord.getNickName())
//			.like(Func.isNotBlank(lineRechargeRecord.getPayee()), "payee", lineRechargeRecord.getPayee())
//			.like(Func.isNotBlank(lineRechargeRecord.getAccount()), "account", lineRechargeRecord.getAccount())
//			.like(Func.isNotBlank(lineRechargeRecord.getMobile()), "mobile", lineRechargeRecord.getMobile())
//			.like(Func.isNotBlank(lineRechargeRecord.getAuditName()), "audit_name", lineRechargeRecord.getAuditName())
//			.eq(Func.isNotEmpty(lineRechargeRecord.getStatus()), "status", lineRechargeRecord.getStatus())
//			//申请时间
//			.ge(Func.isNotEmpty(lineRechargeRecord.getStartTime()),"create_time",lineRechargeRecord.getStartTime())
//			.le(Func.isNotEmpty(lineRechargeRecord.getEndTime()),"create_time",lineRechargeRecord.getEndTime())
//			//处理时间
//			.ge(Func.isNotEmpty(lineRechargeRecord.getAuditStartTime()),"update_time",lineRechargeRecord.getAuditStartTime())
//			.le(Func.isNotEmpty(lineRechargeRecord.getAuditEndTime()),"update_time",lineRechargeRecord.getAuditEndTime());
		return page.setRecords(baseMapper.selectLineRechargeRecordPage(page, lineRechargeRecord));
	}

	@Override
	public LineRechargeRecordVO selectLineRechargeRecordDetail(Long id) {
		LineRechargeRecord lineRechargeRecord = baseMapper.selectById(id);
		LineRechargeRecordVO lineRechargeRecordVO = LineRechargeRecordWrapper.build().entityVO(lineRechargeRecord);
		//查询用户信息
		ImUser imUser = userService.getById(lineRechargeRecordVO.getUserId());
		if(null != imUser){
			lineRechargeRecordVO.setNickName(imUser.getNickName());
			lineRechargeRecordVO.setMobile(imUser.getMobile());
		}

		return lineRechargeRecordVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R edit(LineRechargeRecordVO lineRechargeRecordVO) {
		//根據id，查詢數據
		LineRechargeRecord result = this.getById(lineRechargeRecordVO.getId());
		if(null == result){
			return R.fail("審核單據不存在");
		}
		if(LineRechargeStatus.ING.getCode().compareTo(result.getStatus()) != 0){
			return R.fail("單據不能重複進行審批");
		}
		long userId = result.getUserId();
		result.setAuditId(AuthUtil.getUserId());
		result.setAuditName(AuthUtil.getUserName());
		result.setUpdateTime(System.currentTimeMillis());
		result.setGiveFlag(lineRechargeRecordVO.getGiveFlag());
		result.setGiveModel(lineRechargeRecordVO.getGiveModel());
		result.setGiveNum(lineRechargeRecordVO.getGiveNum());
		result.setRemark(lineRechargeRecordVO.getRemark());
		result.setStatus(lineRechargeRecordVO.getStatus());

		//计算加点数量
		BigDecimal giveAmount = BigDecimal.ZERO;
		BigDecimal amount = lineRechargeRecordVO.getRealMoney();
		if (Func.isEmpty(amount)) {
			amount = BigDecimal.ZERO;
		}
		//要求赠送和金额大于0 的才计算赠送点
		if(LineRechargeGiveFlagEnum.YES.getCode().compareTo(lineRechargeRecordVO.getGiveFlag()) == 0 && lineRechargeRecordVO.getMoney().compareTo(BigDecimal.ZERO) > 0){
			if(LineRechargeGiveModelEnum.BL.getCode().compareTo(lineRechargeRecordVO.getGiveModel()) == 0){
				giveAmount = amount.multiply(lineRechargeRecordVO.getGiveNum()).divide(new BigDecimal(100)).setScale(2,BigDecimal.ROUND_DOWN);
			}else{
				giveAmount = lineRechargeRecordVO.getGiveNum();
			}
		}

		result.setGiveAmount(giveAmount);
		BigDecimal totalAmount = giveAmount.add(amount);
		result.setRealMoney(amount);
		result.setTotalAmount(totalAmount);
		result.setCurrency(CurrencyTypeEnum.NTD.getCode());
		boolean falg = this.updateById(result);
		if(LineRechargeStatus.SUCCESS.getCode().compareTo(lineRechargeRecordVO.getStatus()) == 0){
			//充值成功
			//加點，查詢 錢包數據
			Wallet wallet = walletService.queryWalletByUserId(userId);
			BigDecimal beginMoney = BigDecimal.ZERO;

			if(null != wallet){
				beginMoney = wallet.getMoney();
				BigDecimal totalMonet = beginMoney.add(totalAmount);
				//更新數據
				wallet.setMoney(totalMonet);
			}else{
				wallet = new Wallet();
				wallet.setMoney(totalAmount);
				wallet.setStatus(1);
				wallet.setUserId(userId);
			}
			boolean editFlag = walletService.saveOrUpdate(wallet);

			//保存流水
			if(editFlag){
				String remark = "ATM汇款充值"+ result.getMoney().stripTrailingZeros().toPlainString() + CurrencyTypeEnum.NTD.getCode();
				String walletRemark = "ATM汇款加点"+ amount.stripTrailingZeros().toPlainString() ;
				//构建钱包history
				WalletHistory walletHistory = new  WalletHistory();

				walletHistory.setUserId(userId);
				walletHistory.setMoneyType(MoneyTypeEnum.CZ.getCode());
				walletHistory.setAmount(amount);
				walletHistory.setDestType(DestTypeEnum.GR.getCode());
				walletHistory.setDestId(userId);
				walletHistory.setMoneyDirect(1);
				walletHistory.setContent(walletRemark);
				walletHistory.setOccurTime(System.currentTimeMillis());
				walletHistory.setFormType(FormTypeEnum.HT.getCode());
				walletHistory.setIsdelete(DeleteTypeEnum.NO.getCode());
				walletHistoryService.save(walletHistory);

				//保留充點流水
				RechargeRecord rechargeRecord = new RechargeRecord();
				rechargeRecord.setUserId(result.getUserId());
				rechargeRecord.setAmount(amount);
				rechargeRecord.setMoney(amount);
				rechargeRecord.setExchangeRate(BigDecimal.ONE);
				rechargeRecord.setSource(ThirdType.HK.getCode());
				rechargeRecord.setCurrency(CurrencyTypeEnum.NTD.getCode());
				rechargeRecord.setRemark(remark);
				rechargeRecord.setSourceId(String.valueOf(result.getId()));
				rechargeRecord.setTransactionId(String.valueOf(result.getId()));
				rechargeRecord.setDestId(walletHistory.getId());
				rechargeRecord.setStatus(1);
				rechargeRecord.setInitBalance(beginMoney);
				rechargeRecord.setCurrentBalance(beginMoney.add(amount));
				rechargeRecord.setCreateTime(System.currentTimeMillis());
				rechargeRecord.setUpdateTime(System.currentTimeMillis());
				rechargeRecordService.save(rechargeRecord);
				//保留贈送流水
				if(giveAmount.compareTo(BigDecimal.ZERO) > 0){
					remark = "ATM汇款充值赠送"+ giveAmount.stripTrailingZeros().toPlainString() + CurrencyTypeEnum.NTD.getCode();
					walletRemark = "ATM汇款充值赠送加点"+ giveAmount.stripTrailingZeros().toPlainString() ;

					//构建钱包history
					WalletHistory giveWalletHistory = new  WalletHistory();

					giveWalletHistory.setUserId(userId);
					giveWalletHistory.setMoneyType(MoneyTypeEnum.CZZS.getCode());
					giveWalletHistory.setAmount(giveAmount);
					giveWalletHistory.setDestType(DestTypeEnum.GR.getCode());
					giveWalletHistory.setDestId(userId);
					giveWalletHistory.setMoneyDirect(1);
					giveWalletHistory.setContent(walletRemark);
					giveWalletHistory.setOccurTime(System.currentTimeMillis());
					giveWalletHistory.setFormType(FormTypeEnum.HT.getCode());
					giveWalletHistory.setIsdelete(DeleteTypeEnum.NO.getCode());
					walletHistoryService.save(giveWalletHistory);

					RechargeRecord giveRecord = new RechargeRecord();
					giveRecord.setUserId(result.getUserId());
					giveRecord.setAmount(giveAmount);
					giveRecord.setMoney(BigDecimal.ZERO);
					giveRecord.setExchangeRate(BigDecimal.ONE);
					giveRecord.setSource(ThirdType.ZS.getCode());
					giveRecord.setCurrency(CurrencyTypeEnum.NTD.getCode());
					giveRecord.setRemark(remark);
					giveRecord.setSourceId(String.valueOf(result.getId()));
					giveRecord.setTransactionId(String.valueOf(result.getId()));
					giveRecord.setDestId(giveWalletHistory.getId());
					giveRecord.setStatus(1);
					giveRecord.setInitBalance(beginMoney.add(amount));
					giveRecord.setCurrentBalance(beginMoney.add(totalAmount));
					giveRecord.setCreateTime(System.currentTimeMillis());
					giveRecord.setUpdateTime(System.currentTimeMillis());
					rechargeRecordService.save(giveRecord);
				}
			}
			if (LineRechargeGiveFlagEnum.YES.getCode().equals(lineRechargeRecordVO.getGiveFlag()) && giveAmount.compareTo(BigDecimal.ZERO) > 0) {
				//发送赠送到账通知
				lineRechargeRecordClient.sendRechargeNotification(userId, ThirdType.ZS.getCode(), giveAmount);
			}
			//发送充值到账通知
			lineRechargeRecordClient.sendRechargeNotification(userId, ThirdType.HK.getCode(), amount);

			ImUser user = userService.getById(userId);

			// 推荐奖励
			fanoutSeeder.sendRechargeMsg(user);

			//購點滿贈
			fanoutSeeder.sendPresentationMsg(lineRechargeRecordVO);

			BigDecimal finalAmount = amount;

			asyncTaskExecutor.execute(() -> mohistService.save(userId, result.getId().toString(), finalAmount, 0));
		}
        if(falg){
			return R.success("審核成功");
		}else{
			return R.fail("審核失敗");
		}
	}

	@Override
	public List<LineRechargeRecordExcelVo> getLineRechargeRecordExcelVo(LineRechargeRecordDTO lineRechargeRecord) {
		//查詢數據
		List<LineRechargeRecordExcelVo> excelVos = Lists.newLinkedList();

		List<LineRechargeRecordVO>  result = baseMapper.selectLineRechargeRecordPage(null,lineRechargeRecord);
		result.stream().forEach(item -> {
			LineRechargeRecordExcelVo excelVo = new LineRechargeRecordExcelVo();
			excelVo.setId(item.getId());
			excelVo.setUserId(item.getUserId());
		    excelVo.setNickName(item.getNickName());
		    excelVo.setMoney(item.getMoney().stripTrailingZeros().toPlainString());
		    excelVo.setAccount(item.getAccount());
		    excelVo.setCreateTime(new Date(item.getCreateTime()));
		    excelVo.setStatus(LineRechargeStatus.getEnum(item.getStatus()).getValue());
			if (!LineRechargeStatus.ING.getCode().equals(item.getStatus())) {
				excelVo.setAuditTime(new Date(item.getUpdateTime()));
			}
		    excelVo.setAuditName(item.getAuditName());
			excelVo.setInvoiceType(InvoiceTypeEnum.getEnum(item.getInvoiceType()).getValue());
			if(!InvoiceTypeEnum.SUSS.getCode().equals(item.getInvoiceType())){
				excelVo.setInvoiceDate("-");
				excelVo.setInvoiceNo("-");
			}else{
				excelVo.setInvoiceDate(ElectronInvoiceUtil.format(new Date(item.getInvoiceDate()),"yyyy-MM-dd HH:mm:ss"));
				excelVo.setInvoiceNo(item.getInvoiceNo());
			}
			excelVo.setFlowNo(item.getFlowNo());
			excelVo.setTotalAmount(MoneyFormatUtils.toString(Func.isEmpty(item.getTotalAmount())? BigDecimal.ZERO : item.getTotalAmount()));
			excelVo.setRealMoney(MoneyFormatUtils.toString(Func.isEmpty(item.getRealMoney())? BigDecimal.ZERO : item.getRealMoney()));
			excelVo.setRemittanceAccount(item.getRemittanceAccount());
			excelVo.setRemittanceType(switchRemittanceType(item.getRemittanceType()));
			excelVo.setRemittanceTime(item.getRemittanceTime());
			excelVo.setPayStatus(switchPayStatus(item.getPayStatus()));
			excelVos.add(excelVo);
		});
		return excelVos;
	}

	private String switchRemittanceType(String remittanceType) {
		if ("creditCard".equals(remittanceType)) {
			return "信用卡";
		} else if ("linePay".equals(remittanceType)) {
			return "Line Pay";
		} else if ("piPay".equals(remittanceType)) {
			return "PiPay";
		} else if ("default".equals(remittanceType)) {
			return "銀行卡號";
		} else {
			BankAccountType bankAccountType = BankAccountType.acquireByCode(remittanceType);
			if (Func.isNotEmpty(bankAccountType)) {
				return bankAccountType.getValue();
			}
		}
		return StringPool.DASH;
	}

	private String switchPayStatus(int payStatus) {
		if (0 == payStatus) {
			return "待付款";
		}
		if (1 == payStatus) {
			return "已付款";
		}
		if (2 == payStatus) {
			return "已退款";
		}
		return "-";
	}

	@Override
	public List<LineRechargeRecord> getLineRechargeRecordList(Integer payStatus, Integer status) {
		return this.lambdaQuery().eq(LineRechargeRecord::getPayStatus, payStatus).eq(LineRechargeRecord::getStatus, status).list();
	}

	private List<LineRechargeRecord> getExpiredLineRechargeRecordList(Integer payStatus, Integer status, Long expiredTime) {
		return this.lambdaQuery().ne(LineRechargeRecord::getRemittanceType, "linePay").eq(LineRechargeRecord::getPayStatus, payStatus).eq(LineRechargeRecord::getStatus, status).lt(LineRechargeRecord::getCreateTime, expiredTime).list();
	}

	private List<LineRechargeRecord> getExpiredLineRechargeRecordList(String remittanceType, Integer payStatus, Integer status, Long expiredTime) {
		return this.lambdaQuery().eq(LineRechargeRecord::getRemittanceType, remittanceType).eq(LineRechargeRecord::getPayStatus, payStatus).eq(LineRechargeRecord::getStatus, status).lt(LineRechargeRecord::getCreateTime, expiredTime).list();
	}

	@Override
	public BigDecimal sumRemitMoneyTotal(Integer status) {
		Map<String, Object> map = this.getMap(Wrappers.<LineRechargeRecord>query().select("IFNULL(sum(amount),0) as total ").lambda().eq(LineRechargeRecord::getStatus, status));
		return new BigDecimal(map.get("total").toString());
	}

	@Override
	public BigDecimal sumRemitGiveMoneyTotal(Integer status) {
		Map<String, Object> map = this.getMap(Wrappers.<LineRechargeRecord>query().select("IFNULL(sum(give_amount),0) as total ").lambda().eq(LineRechargeRecord::getStatus, status));
		return new BigDecimal(map.get("total").toString());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "processLineRecharge:", param = "#id")
	public R bankOrderInquiry(Long id) {
		LineRechargeRecord lineRechargeRecord = this.getById(id);
		if (Func.isEmpty(lineRechargeRecord)) {
			return R.fail("汇款记录不存在");
		}
		if (!lineRechargeRecord.getStatus().equals(LineRechargeStatus.ING.getCode())) {
			return R.success("汇款已成功");
		}
		if (!lineRechargeRecord.getPayStatus().equals(LineRechargeStatus.ING.getCode())) {
			return R.success("汇款已到账");
		}
		if (Func.isBlank(lineRechargeRecord.getFlowNo())) {
			return R.fail("虚拟账号为空,无法查询");
		}
		Date date = new Date(lineRechargeRecord.getCreateTime());

		BankOrderDTO bankOrderDTO = new BankOrderDTO();
		bankOrderDTO.setHeader(buildHeader());
		bankOrderDTO.setSvcRq(buildSvcRq(lineRechargeRecord.getAccount(), lineRechargeRecord.getFlowNo(), date, DateUtil.plusDays(date, 1)));
		String requestXml = XSteamUtil.toXml(bankOrderDTO, BankOrderDTO.class).replace("<?xml version='1.0' encoding='UTF-8'?>", "");
		log.info("参数==={}", requestXml);
		String soapAction = sendSoapAction(requestXml);
		log.info("银行查询回复==={}", soapAction);
		if (Func.isBlank(soapAction)) {
			return R.fail("查询失败");
		}
		String result = StringEscapeUtils.unescapeXml(soapAction);
		BankOrderCallBackVO backVO = (BankOrderCallBackVO) XSteamUtil.toBean(BankOrderCallBackVO.class, result);
		return checkOrder(backVO, lineRechargeRecord);
	}

	/**
	 * 校验订单,并修改状态
	 *
	 * @author Tyd
	 * @date 2020-08-18 14:31
	 */
	private R checkOrder(BankOrderCallBackVO backVO, LineRechargeRecord lineRechargeRecord) {

		BankOrderCallBackVO.Status status = backVO.getHeader().getStatus();
		String statusCode = status.getStatusCode();
		if (!Func.equals("0", statusCode)) {
			return R.fail(status.getStatusDesc());
		}

		BankOrderCallBackVO.Detail detail = backVO.getSvcRs().getDetail();
		if (!Func.equals("+", detail.getREODCCODE())) {
			return R.fail("金额出入金校验失败");
		}
		if (!lineRechargeRecord.getFlowNo().equals(detail.getREOMAIL().trim().replaceAll("^(0+)", ""))) {
			return R.fail("虚拟账号不匹配");
		}
		BigDecimal money = new BigDecimal(detail.getAMT());
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return R.fail("金额不正确");
		}

		lineRechargeRecord.setRemittanceTime(detail.getTXNDATE().concat(detail.getTXNTIME()));
		lineRechargeRecord.setRemittanceAccount(detail.getREONAME());
		lineRechargeRecord.setAmount(money);
		lineRechargeRecord.setCurrency(detail.getCURRENCY());
		lineRechargeRecord.setPayStatus(1);
		return R.status(this.updateById(lineRechargeRecord));
	}


	/**
	 * 发送请求
	 *
	 * @param soapXml
	 * @return
	 */
	public String sendSoapAction(String soapXml) {
		String endpoint = ParamCache.getValue(ParamConstant.KJ_BANK_ENDPOINT);
		org.apache.axis.client.Service service = new org.apache.axis.client.Service();
		try {
			Call call = (Call) service.createCall();
			call.setTargetEndpointAddress(new java.net.URL(endpoint));
			// 跳过https证书验证
			AxisProperties.setProperty("axis.socketSecureFactory",
				"org.apache.axis.components.net.SunFakeTrustSocketFactory");
			call.addParameter("xstring",
				org.apache.axis.Constants.XSD_STRING,
				javax.xml.rpc.ParameterMode.IN);
			call.setOperationName(new QName("http://ws.kgibank.thesys.com", "getData"));
			call.setReturnType(org.apache.axis.encoding.XMLType.XSD_SCHEMA);
			Object[] values = new Object[] { soapXml };
			Schema result = (Schema)call.invoke(values);
			String soapPartAsString = call.getMessageContext().getRequestMessage().getSOAPPartAsString();
			log.info("银行请求==={}", soapPartAsString);
			StringBuilder stringBuilder = new StringBuilder();
			for (int i = 0; i < result.get_any().length; i++) {
				stringBuilder.append(result.get_any()[i]);
			}
			return stringBuilder.toString();
		} catch (Exception e) {
			log.error("请求银行获取订单信息失败:{}" + e.getMessage(), e);
		}
		return "";
	}

	/**
	 * 构造请求内容
	 *
	 * @author Tyd
	 * @date 2020-08-10 15:59
	 */
	private BankOrderDTO.SvcRq buildSvcRq(String acNo, String vacNo, Date startTime, Date endTime) {
		BankOrderDTO.SvcRq svcRq = new BankOrderDTO.SvcRq();
		svcRq.setIDNO(ParamCache.getValue(ParamConstant.KJ_BANK_SENDERID));
		svcRq.setACNO(ParamCache.getValue(ParamConstant.KJ_BANK_ACNO));
		svcRq.setINQOPTNO(ParamCache.getValue(ParamConstant.KJ_BANK_INQOPTNO));
		svcRq.setBDATE(DateUtil.format(startTime, "yyyyMMdd"));
		svcRq.setEDATE(DateUtil.format(endTime, "yyyyMMdd"));
		svcRq.setVACNO(vacNo);
		svcRq.setSBDATE("");
		svcRq.setSEDATE("");
		svcRq.setSBTIME("");
		svcRq.setSETIME("");
		svcRq.setTEMPD("");
		return svcRq;
	}

	/**
	 * 构造请求头
	 *
	 * @return
	 */
	private BankOrderDTO.Header buildHeader() {
		Date now = DateUtil.now();
		BankOrderDTO.Header header = new BankOrderDTO.Header();
		header.setDate(DateUtil.format(now, "yyyyMMdd"));
		header.setTime(DateUtil.format(now, "HHmmss"));
		header.setPassword(ParamCache.getValue(ParamConstant.KJ_BANK_PASSWORD));
		header.setSenderID(ParamCache.getValue(ParamConstant.KJ_BANK_SENDERID));
		header.setReceID("809");
		header.setTxnId("V522");
		return header;
	}

	/**
	 * 过期取消汇款订单
	 *
	 * @author Tyd
	 * @date 2020-11-04 20:40
	 */
	@Override
	public R cancelRemittanceOrder() {
		Date now = DateUtil.now();
		List<LineRechargeRecord> expiredLineRechargeRecordList = getExpiredLineRechargeRecordList(0, 0, now.getTime());
		for (LineRechargeRecord lineRechargeRecord : expiredLineRechargeRecordList) {
			lineRechargeRecord.setStatus(LineRechargeStatus.CANCEL.getCode());
			lineRechargeRecord.setUpdateTime(System.currentTimeMillis());
			this.updateById(lineRechargeRecord);
		}
		return R.success("取消過期交易成功,數量：" + expiredLineRechargeRecordList.size());
	}

	/**
	 * 取消过期汇款订单
	 * @param remittanceType 汇款类型
	 * @param minute 分钟
	 * @return
	 */
	@Override
	public R cancelRemittanceOrder(String remittanceType, Integer minute) {
		Date expireDate = DateUtils.minusMinutes(DateUtils.now(), minute);
		List<LineRechargeRecord> expiredLineRechargeRecordList = getExpiredLineRechargeRecordList(remittanceType, 0, 0, expireDate.getTime());
		for (LineRechargeRecord lineRechargeRecord : expiredLineRechargeRecordList) {
			lineRechargeRecord.setStatus(LineRechargeStatus.CANCEL.getCode());
			lineRechargeRecord.setUpdateTime(System.currentTimeMillis());
			this.updateById(lineRechargeRecord);
		}
		return R.success("取消過期交易成功,數量：" + expiredLineRechargeRecordList.size());
	}

	/**
	 * 重新生成發票數據
	 * @param id
	 * @return
	 */
	@Override
	public R liveCreateInvoice(Long id) {
		//通过id 查询数据
		LineRechargeRecord lineRechargeRecord = baseMapper.selectById(id);
		//审核通过才能生成发票
		if(null != lineRechargeRecord && LineRechargeStatus.SUCCESS.getCode().compareTo(lineRechargeRecord.getStatus()) == 0){
			//查詢發票數據
			ElectronInvoice electronInvoiceResult = electronInvoiceService.queryElectronInvoiceByRechargeId(id);
			if(null != electronInvoiceResult && InvoiceTypeEnum.FILE.getCode().equals(electronInvoiceResult.getType())){
				lineRechargeRecord.setAuditId(AuthUtil.getUserId());
				lineRechargeRecord.setAuditName(AuthUtil.getUserName());
				return electronInvoiceService.liveNoAsyncCreateInvoiceByRechargeObj(lineRechargeRecord);
			}
		}
		return R.fail("該匯款記錄未審核通過");
	}

	@Override
	public R queryInvoiceItem(Long invoiceId) {
		return electronInvoiceService.queryInvoiceItem(invoiceId);
	}

	/**
	 * 加密
	 * @param keys
	 * @param data
	 * @return
	 */
	public static String encrypt(final String keys, final String data) {
		return Base64Util.encodeToString(DigestUtil.hmacSha256(data, keys));
	}

	@Override
	@RedisLock(value = "processLineRecharge:", param = "#linePayRefundDTO.remittanceId")
	public R linePayRefund(LinePayRefundDTO linePayRefundDTO) {
		LineRechargeRecord lineRechargeRecord = this.getById(linePayRefundDTO.getRemittanceId());
		if (Func.isEmpty(lineRechargeRecord)) {
			return R.fail("訂單不存在");
		}
		if (lineRechargeRecord.getPayStatus() != 1 || lineRechargeRecord.getStatus() != 0) {
			return R.fail("該訂單無法退款");
		}
		String remittanceAccount = lineRechargeRecord.getRemittanceAccount();
		R<JsonNode> refundApi = linePayRefundApi(remittanceAccount);
		if (refundApi.isSuccess()) {
			JsonNode data = refundApi.getData();
			String refundTransactionId = data.get("refundTransactionId").asText();
			String refundTransactionDate = data.get("refundTransactionDate").asText();
			DateTimeFormatter fmt = DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ssZ").withZone(DateTimeZone.forOffsetHours(8));
			DateTime refundTransactionTime = DateTime.parse(refundTransactionDate, fmt);
			lineRechargeRecord.setPayStatus(2);
			lineRechargeRecord.setRemark(linePayRefundDTO.getRemark());
			lineRechargeRecord.setRefundTransactionId(refundTransactionId);
			lineRechargeRecord.setRefundTransactionTime(refundTransactionTime.toDate());
			this.updateById(lineRechargeRecord);
			return R.success("退款成功");
		}
		return R.fail("退款失敗");
	}



	public R<JsonNode> linePayRefundApi(String transactionId) {
		String requestUri = String.format("/v3/payments/%s/refund", transactionId);
		String requestUrl = linePayConfig.getRequestUrl() + requestUri;
		String nonce = IdWorker.get32UUID();
		String channelSecret = linePayConfig.getChannelSecret();
		String signatureData = channelSecret + requestUri + nonce;
		String signature = encrypt(channelSecret, signatureData);
		Map<String, String> headers = Maps.newHashMap();
		headers.put("X-LINE-ChannelId", linePayConfig.getChannelId());
		headers.put("X-LINE-Authorization-Nonce", nonce);
		headers.put("X-LINE-Authorization", signature);
//		final InetSocketAddress address = new InetSocketAddress("192.168.2.55", 10809);
		JsonNode result = HttpRequest.post(requestUrl)
			.addHeader(headers)
//			.proxy(address)
			.execute()
			.asJsonNode();
		log.info("发起LinePay退款结果======{}", result);
		String returnCode = result.get("returnCode").asText();
		if (Func.equals("0000", returnCode)) {
			JsonNode info = result.get("info");
			return R.data(info);
		}
		return R.fail(result.get("returnMessage").asText());
	}

	public static void main(String[] args)  {
		String date = "2021-08-07T02:30:01Z";
		DateTimeFormatter fmt = DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ssZ").withZone(DateTimeZone.forOffsetHours(8));
		DateTime dateTime = DateTime.parse(date, fmt);
		System.out.println(dateTime.toDate());
	}

	@Override
	public List<LineRechargeRecord> selectListByTime(long begTime, long endTime) {
		List<LineRechargeRecord> lineRechargeRecordList = baseMapper.selectListByTime(begTime, endTime);
		return lineRechargeRecordList ;
	}
}
