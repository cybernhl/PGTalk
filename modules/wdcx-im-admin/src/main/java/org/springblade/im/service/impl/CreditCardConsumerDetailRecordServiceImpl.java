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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jcraft.jsch.ChannelSftp;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.enums.TradeType;
import org.springblade.creditcard.props.SinopacCreditCardConfig;
import org.springblade.creditcard.vo.CreditCardConsumerDetailRecordVO;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.config.SinopacSettlementConfig;
import org.springblade.im.excel.CreditCardConsumerDetailRecordExcelVo;
import org.springblade.im.mapper.CreditCardConsumerDetailRecordMapper;
import org.springblade.im.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.util.CsvUtil;
import org.springblade.im.util.SftpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.StringJoiner;

/**
 * 信用卡消费记录明细 服务实现类
 *
 * @author BladeX
 * @since 2021-09-06
 */
@Service
public class CreditCardConsumerDetailRecordServiceImpl extends ServiceImpl<CreditCardConsumerDetailRecordMapper, CreditCardConsumerDetailRecord> implements ICreditCardConsumerDetailRecordService {

	@Autowired
	private SinopacSettlementConfig sinopacSettlementConfig;

	@Autowired
	private SinopacCreditCardConfig sinopacCreditCardConfig;

	@Override
	public IPage<CreditCardConsumerDetailRecordVO> selectCreditCardConsumerDetailRecordPage(IPage<CreditCardConsumerDetailRecordVO> page, CreditCardConsumerDetailRecordVO creditCardConsumerDetailRecord) {
		return page.setRecords(baseMapper.selectCreditCardConsumerDetailRecordPage(page, creditCardConsumerDetailRecord));
	}

    @Override
    public List<CreditCardConsumerDetailRecordExcelVo> exportCreditCardConsumerDetailRecord(CreditCardConsumerDetailRecord creditCardConsumerDetailRecord) {
        return baseMapper.exportCreditCardConsumerDetailRecord(Condition.getQueryWrapper(creditCardConsumerDetailRecord));
    }

	public List<CreditCardConsumerDetailRecord> getCreditCardConsumerDetailRecord(String creditCardType, String startTime, String endTime, Integer...tradeTypes) {
		return this.lambdaQuery()
			.eq(CreditCardConsumerDetailRecord::getCreditCardType, creditCardType)
			.in(CreditCardConsumerDetailRecord::getTradeType, tradeTypes)
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.list();
	}

	public List<CreditCardConsumerDetailRecord> getCreditCardConsumerDetailRecord(String creditCardType, String dateTime, Integer...tradeTypes) {
		String[] array = Func.toStrArray(",", dateTime);
		StringJoiner stringJoiner = new StringJoiner(",", "DATE_FORMAT(create_time,'%Y-%m-%d') in (", ")");
		for (int i = 0, size = array.length; i < size; i++) {
			stringJoiner.add(StringPool.LEFT_BRACE + i + StringPool.RIGHT_BRACE);
		}
		return this.lambdaQuery()
			.eq(CreditCardConsumerDetailRecord::getCreditCardType, creditCardType)
			.in(CreditCardConsumerDetailRecord::getTradeType, tradeTypes)
			.apply(stringJoiner.toString(), array)
			.list();
	}

	public String createTransactionInfo(String date, List<CreditCardConsumerDetailRecord> list) {
		StringBuilder csv = new StringBuilder();
		csv.append("ProcessDate");
		csv.append(",");
		csv.append("Merchant_ID");
		csv.append(",");
		csv.append("ID");
		csv.append(",");
		csv.append("product_name");
		csv.append(",");
		csv.append("pay_style");
		csv.append(",");
		csv.append("card_type");
		csv.append(",");
		csv.append("str_CreditCard");
		csv.append(",");
		csv.append("Authentication");
		csv.append(",");
		csv.append("used_style");
		csv.append(",");
		csv.append("amount");
		csv.append(",");
		csv.append("trans_date");
		csv.append(",");
		csv.append("tick_type");
		csv.append(",");
		csv.append("payment_date");
		csv.append(",");
		csv.append("Terminal_ID");
		csv.append(",");
		csv.append("Order_ID");
		csv.append("\n");
		if (list.size() > 0) {
			for (CreditCardConsumerDetailRecord transactionRecord : list) {
				csv.append(date);
				csv.append(",");
				csv.append(sinopacCreditCardConfig.getMerchantID());
				csv.append(",");
				csv.append(transactionRecord.getUserId());
				csv.append(",");
				csv.append(transactionRecord.getTransactionDesc());
				csv.append(",");
				csv.append("c");
				csv.append(",");
				csv.append("");
				csv.append(",");
				csv.append(transactionRecord.getCardNumber());
				csv.append(",");
				csv.append(transactionRecord.getAuthCode());
				csv.append(",");
				csv.append(transactionRecord.getTradeType() == 3 ? 4 : transactionRecord.getTradeType());
				csv.append(",");
				csv.append(MoneyFormatUtils.toString(transactionRecord.getAmount()));
				csv.append(",");
				csv.append(DateUtils.format(transactionRecord.getPayTime(), "yyyy/MM/dd"));
				csv.append(",");
				csv.append("2");
				csv.append(",");
				csv.append(transactionRecord.getTradeType() == 2 ? DateUtils.format(transactionRecord.getCreateTime(), "yyyy/MM/dd") : "");
				csv.append(",");
				csv.append(sinopacCreditCardConfig.getTerminalID());
				csv.append(",");
				csv.append(transactionRecord.getOrderNo());
				csv.append("\n");
			}
		}
		return csv.toString();
	}

	public Integer[] generateCsvFile() {
		return new Integer[]{TradeType.授权.getCode(), TradeType.消费.getCode(), TradeType.退款.getCode()};
	}

	@Override
	public String createSinopacTransactionInfo(String date, String creditCardType) {
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyyMMdd");
		LocalDate localDate = LocalDate.parse(date, df).minusDays(1);
		String csvDate = DateUtil.format(localDate, "yyyy/MM/dd");
		String dateTime = DateUtils.formatDate(localDate);
		List<CreditCardConsumerDetailRecord> list = getCreditCardConsumerDetailRecord(creditCardType, dateTime, dateTime, generateCsvFile());
		return createTransactionInfo(csvDate, list);
	}

	private String createSinopacTransactionInfo(String date, String creditCardType, String dateList, String tradeTypes) {
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyyMMdd");
		LocalDate localDate = LocalDate.parse(date, df).minusDays(1);
		String csvDate = DateUtil.format(localDate, "yyyy/MM/dd");
		List<CreditCardConsumerDetailRecord> list = getCreditCardConsumerDetailRecord(creditCardType, dateList, Func.toIntArray(tradeTypes));
		return createTransactionInfo(csvDate, list);
	}

	@Override
	public R settlementRepair(String date, String creditCardType, String dateList, String tradeTypes) {
		if (Func.isBlank(date)) {
			date = DateUtil.format(DateUtil.now(), "yyyyMMdd");
		}
		String transactionInfo = createSinopacTransactionInfo(date, creditCardType, dateList, tradeTypes);
		//CSV文件路径及名称
		String filePath = sinopacSettlementConfig.getFilePath() + "repair";
		String fileName = "pgtalkPrepay_"+ date +".csv";
		CsvUtil.generateCsvFile(fileName, filePath, transactionInfo);
		try {
			ChannelSftp ftp = SftpUtil.getConnectIP(sinopacSettlementConfig.getFtpAddress(), sinopacSettlementConfig.getFtpPort(), sinopacSettlementConfig.getUserName(), sinopacSettlementConfig.getPassword());
			SftpUtil.upload("/upload", filePath + File.separator + fileName, ftp);
		} catch (Exception e) {
			log.error("永丰信用卡结算上传ftp失败:" + e.getMessage(), e);
			return R.fail(e.getMessage());
		}
		return R.status(true);
	}

	@Override
	public R settlement(String date, String creditCardType) {
		if (Func.isBlank(date)) {
			date = DateUtil.format(DateUtil.now(), "yyyyMMdd");
		}
		String transactionInfo = createSinopacTransactionInfo(date, creditCardType);
		//CSV文件路径及名称
		String filePath = sinopacSettlementConfig.getFilePath() + date;
		String fileName = "pgtalkPrepay_"+ date +".csv";
		CsvUtil.generateCsvFile(fileName, filePath, transactionInfo);
		try {
			ChannelSftp ftp = SftpUtil.getConnectIP(sinopacSettlementConfig.getFtpAddress(), sinopacSettlementConfig.getFtpPort(), sinopacSettlementConfig.getUserName(), sinopacSettlementConfig.getPassword());
			SftpUtil.upload("/upload", filePath + File.separator + fileName, ftp);
		} catch (Exception e) {
			log.error("永丰信用卡结算上传ftp失败:" + e.getMessage(), e);
			return R.fail(e.getMessage());
		}
		return R.status(true);
	}
}
