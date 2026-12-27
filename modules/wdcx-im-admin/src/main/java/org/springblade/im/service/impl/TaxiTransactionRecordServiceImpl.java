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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.gson.Gson;
import com.jcraft.jsch.ChannelSftp;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.CallbackStatus;
import org.springblade.im.common.PayStatus;
import org.springblade.im.config.TaxiConfig;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.mapper.TaxiTransactionRecordMapper;
import org.springblade.im.model.dto.TaxiTransactionDTO;
import org.springblade.im.model.vo.TaxiResultVO;
import org.springblade.im.model.vo.TaxiTransactionResultVO;
import org.springblade.im.service.ITaxiTransactionCallbackRecordService;
import org.springblade.im.service.ITaxiTransactionRecordService;
import org.springblade.im.util.CsvUtil;
import org.springblade.im.util.SftpUtil;
import org.springblade.im.finance.vo.TaxiTransactionRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 的士交易记录 服务实现类
 *
 * @author BladeX
 * @since 2021-02-02
 */
@Slf4j
@Service
public class TaxiTransactionRecordServiceImpl extends ServiceImpl<TaxiTransactionRecordMapper, TaxiTransactionRecord> implements ITaxiTransactionRecordService {

	public static final Integer FAILURE_COUNT = 3;

	@Autowired
	private TaxiConfig taxiConfig;

	@Autowired
	private ITaxiTransactionCallbackRecordService taxiTransactionCallbackRecordService;

	@Override
	public IPage<TaxiTransactionRecordVO> selectTaxiTransactionRecordPage(IPage<TaxiTransactionRecordVO> page, TaxiTransactionRecordVO taxiTransactionRecord) {
		return page.setRecords(baseMapper.selectTaxiTransactionRecordPage(page, taxiTransactionRecord));
	}

	@Override
	public String createTransactionInfo(Map<String, Object> taxiTransactionRecord) {
		List<TaxiTransactionRecord> list = this.list(Condition.getQueryWrapper(taxiTransactionRecord, TaxiTransactionRecord.class).lambda().orderByDesc(TaxiTransactionRecord::getCreateTime));
		if (list.size() > 0) {
			StringBuilder csv = new StringBuilder();
			String now = DateUtil.format(DateUtil.now(), "yyyyMMdd");
			for (TaxiTransactionRecord transactionRecord : list) {
				csv.append(transactionRecord.getId());
				csv.append(",");
				csv.append(transactionRecord.getTeamNumber());
				csv.append(",");
				csv.append(now);
				csv.append(",");
				csv.append(DateUtil.formatDateTime(transactionRecord.getCreateTime()));
				csv.append(",");
				csv.append("+");
				csv.append(",");
				csv.append("0");
				csv.append(",");
				csv.append("0");
				csv.append(",");
				csv.append(transactionRecord.getPayment().intValue());
				csv.append(",");
				csv.append(transactionRecord.getMission());
				csv.append(",");
				csv.append("");
				csv.append(",");
				csv.append("");
				csv.append(",");
				csv.append("");
				csv.append("\n");
			}
			return csv.toString();
		} else {
			return "H9,,,,,,,,,,,";
		}
	}

	@Override
	public R settlement(Map<String, Object> taxiTransactionRecord) {
		String date = taxiTransactionRecord.remove("date").toString();
		if (Func.isBlank(date)) {
			date = DateUtil.format(DateUtil.now(), "yyyyMMdd");
		}
		String transactionInfo = createTransactionInfo(taxiTransactionRecord);
		//CSV文件路径及名称
		String filePath = taxiConfig.getFilePath() + date;
		String fileName = "PGTalk"+ date +".csv";
		CsvUtil.generateCsvFile(fileName, filePath, transactionInfo);
		try {
			ChannelSftp ftp = SftpUtil.getConnectIP(taxiConfig.getFtpAddress(), taxiConfig.getFtpPort(), taxiConfig.getUserName(), taxiConfig.getPassword());
			SftpUtil.upload("/", filePath + File.separator + fileName, ftp);
		} catch (Exception e) {
			log.error("大巴士结算上传ftp失败:" + e.getMessage(), e);
			return R.fail(e.getMessage());
		}
		return R.status(true);
	}

	/**
	 * 回调
	 * @param taxiTransactionRecord
	 * @return
	 */
	@Override
	@RedisLock(value = "TaxiTransactionCallbackLock:", param = "#id")
	public R callback(TaxiTransactionRecord taxiTransactionRecord) {
		String transactionRecordId = taxiTransactionRecord.getId();
		TaxiTransactionDTO taxiTransactionDTO = new TaxiTransactionDTO();
		taxiTransactionDTO.setTRANSACTION_NO(transactionRecordId);
		taxiTransactionDTO.setRESULT(1);
		taxiTransactionDTO.setPAY_TYPE(39);
		taxiTransactionDTO.setAMOUNT(taxiTransactionRecord.getPayment().intValue());
		taxiTransactionDTO.setMEM_NO(taxiTransactionRecord.getTeamNumber());
		taxiTransactionDTO.setACCOUNT(taxiTransactionRecord.getUserId().toString());
		taxiTransactionDTO.setTIME_STAMP(System.currentTimeMillis() / 1000 + "");
		taxiTransactionDTO.setCODE("0000");
		taxiTransactionDTO.setMESSAGE("成功");
		taxiTransactionDTO.setReserve1(taxiTransactionRecord.getTransactionId());
		taxiTransactionDTO.setCS("");
		taxiTransactionDTO.setNOTIFICATION_MODE("0");
		taxiTransactionDTO.setCaller("PGTalk");
		taxiTransactionDTO.setJobID(taxiTransactionRecord.getMission());

		TaxiResultVO request = new TaxiResultVO();
		request.setENCRYPTION(0);
		request.setFORMAT(1);
		request.setVAUCHER("PGTalk");
		request.setDATA(new Gson().toJson(taxiTransactionDTO));

		String requestJson = new Gson().toJson(request);
		Optional<String> response = insertTransaction(transactionRecordId, requestJson);
		if (response.isPresent()) {
			TaxiResultVO taxiResultVO = JSONObject.parseObject(response.get(), TaxiResultVO.class);
			TaxiTransactionResultVO resultVO = JSONObject.parseObject(taxiResultVO.getDATA(), TaxiTransactionResultVO.class);
			// 保存回调记录
			taxiTransactionCallbackRecordService.saveCallbackRecord(transactionRecordId, requestJson, response.get());
			if (resultVO.getRESULT() == 1) {
				log.info("调用ITC新增交易记录成功: {}", resultVO.getID());
				taxiTransactionRecord.setOrderNo(resultVO.getID());
				taxiTransactionRecord.setCallbackStatus(CallbackStatus.SUCCESS.getCode());
				taxiTransactionRecord.setCallbackTime(LocalDateTime.now());
				this.updateById(taxiTransactionRecord);
				return R.success("调用ITC新增交易记录成功:" + resultVO.getID());
			} else {
				log.error("调用ITC新增交易记录失败: {}", resultVO.getREASON());
				return R.fail("调用ITC新增交易记录失败:" + resultVO.getREASON());
			}
		}
		return R.fail("调用ITC新增交易记录网络异常");
	}

	/**
	 * 调用ITC新增交易记录
	 */
	public Optional<String> insertTransaction(String orderNo, String json) {
		HttpRequest httpRequest = HttpRequest.post(taxiConfig.getRequestUrl());
		return httpRequest
			.disableSslValidation()
			.bodyString(json)
			.execute()
			.onFailed(((request, e) -> {
				log.error("调用ITC新增交易记录请求失败: {}", e.getMessage(), e);
				taxiTransactionCallbackRecordService.saveCallbackRecord(orderNo, json, e.getMessage());
			}))
			.onSuccessOpt(ResponseSpec::asString);
	}

	@Override
	public List<TaxiTransactionRecord> getTaxiTransactionRecordByCallbackStatus(Integer callbackStatus) {
		return this.lambdaQuery().eq(TaxiTransactionRecord::getCallbackStatus, callbackStatus).eq(TaxiTransactionRecord::getPayStatus, PayStatus.SUCCESS.getCode()).list();
	}

	@Override
	public R cancelExpiredOrders(Integer hours) {
		Date now = DateUtil.now();
		Date date = DateUtil.minusHours(now, hours);
		this.lambdaUpdate().set(TaxiTransactionRecord::getPayStatus, PayStatus.CANCEL.getCode()).eq(TaxiTransactionRecord::getPayStatus, PayStatus.NO_PAY.getCode()).lt(TaxiTransactionRecord::getCreateTime, date).update();
		return R.success("取消成功");
	}
}
