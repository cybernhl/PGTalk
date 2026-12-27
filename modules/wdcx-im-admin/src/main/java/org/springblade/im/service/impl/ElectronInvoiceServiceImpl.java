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
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ibm.icu.text.SimpleDateFormat;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.OrderType;
import org.springblade.common.model.vo.BusinessInvoiceInfo;
import org.springblade.common.model.vo.ElectronInvoiceQueryDataVO;
import org.springblade.common.utils.ElectronInvoiceUtil;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RegexUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.ElectronInvoice;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.enums.InvoiceReqUrlEnum;
import org.springblade.im.finance.enums.InvoiceTypeEnum;
import org.springblade.im.finance.vo.ElectronInvoiceVO;
import org.springblade.im.mapper.ElectronInvoiceMapper;
import org.springblade.im.model.vo.ElectronInvoiceResVO;
import org.springblade.im.service.IElectronInvoiceService;
import org.springblade.im.service.ILineRechargeRecordService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 電子發票信息記錄 服务实现类
 *
 * @author lgq
 * @since 2020-12-24
 */
@Slf4j
@Service
public class ElectronInvoiceServiceImpl extends ServiceImpl<ElectronInvoiceMapper, ElectronInvoice> implements IElectronInvoiceService {

	@Autowired
	private IUserService userService;

	@Lazy
	@Autowired
	private ILineRechargeRecordService lineRechargeRecordService;

	@Override
	public IPage<ElectronInvoiceVO> selectElectronInvoicePage(IPage<ElectronInvoiceVO> page, ElectronInvoiceVO electronInvoice) {
		return page.setRecords(baseMapper.selectElectronInvoicePage(page, electronInvoice));
	}

	@Override
	public R liveNoAsyncCreateInvoiceByRechargeObj(LineRechargeRecord lineRechargeRecord) {
		return liveCreateInvoiceByRechargeObj(lineRechargeRecord);
	}

	private boolean isEnableCreateInvoice(Integer bizType) {
		OrderType orderType = OrderType.acquireByCode(bizType);
		String key = "IsEnable" + orderType.name() + "CreateInvoice";
		return Func.toBoolean(ParamCache.getValue(key), true);
	}

	@Override
	public R createInvoice(Long userId, String transactionId, Integer bizScene, Integer bizType, BigDecimal amount) {
		if (!isEnableCreateInvoice(bizType)) {
			return R.fail("暫未開放");
		}
		//需要判断 是不是 台湾的手机号，有才进行调用
		//查询用户信息
		ImUser imUser = PGTalkUserCache.getImUser(userId);
		R checkPhone = checkPhone(imUser);
		if (!checkPhone.isSuccess()) {
			return checkPhone;
		}
		//查詢是否已經生成電子發票記錄
		ElectronInvoice electronInvoice = baseMapper.selectOne(Wrappers.<ElectronInvoice>query().lambda().eq(ElectronInvoice::getBizType, bizType).eq(ElectronInvoice::getRechargeId, transactionId));
		Long timestampTmp = new DateTime().getMillis();
		if (null == electronInvoice) {
			electronInvoice = new ElectronInvoice();
			electronInvoice.setType(InvoiceTypeEnum.NO.getCode());
			electronInvoice.setRechargeId(transactionId);
			electronInvoice.setCreateTime(timestampTmp);
		}
		electronInvoice.setBizType(bizType);
		electronInvoice.setBizScene(bizScene);
		electronInvoice.setInvoiceType(0);
		electronInvoice.setUpdateTime(timestampTmp);
		//得到金額
		BigDecimal realMoneyTem = amount;
		//判斷金額
		String remark = null;
		if (null == realMoneyTem || realMoneyTem.compareTo(BigDecimal.ZERO) <= 0) {
			remark = "發票金額需大于零";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return R.fail(remark);
		}
		String realMoney = realMoneyTem.setScale(0, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
		electronInvoice.setMoney(new BigDecimal(realMoney));

		//得到手機號 、url、特店编号，当前时间戳 接口版本、key、iv
		String phone = (String) checkPhone.getData();
		String email = imUser.getMail();
		Long timestamp = timestampTmp / 1000;
		String invoiceUrl = ParamCache.getValue(ParamConstant.INVOICE_URL);
		String merchantId = ParamCache.getValue(ParamConstant.INVOICE_MERCHANT_ID);
		String revision = ParamCache.getValue(ParamConstant.INVOICE_REVISION);
		String key = ParamCache.getValue(ParamConstant.INVOICE_KEY);
		String iv = ParamCache.getValue(ParamConstant.INVOICE_IV);
		String relateNumber = IdWorker.getIdStr();
		//得到手機條碼
		String carrierNum = imUser.getPhoneCode();
		if (Func.isNotBlank(carrierNum)) {
			//檢查手機條形碼
			R checkR = checkBarcode(electronInvoice, invoiceUrl, carrierNum, merchantId, key, iv, timestamp, revision);
			if (!checkR.isSuccess()) {
				log.error("用戶：{}手機條形碼錯誤===={}", imUser.getId(), carrierNum);
				carrierNum = "";
			}
		}
		String itemName = OrderType.acquireByCode(bizType).getValue();
		//創建發票
		R<Map<String, Object>> createInvoiceR = createInvoice(electronInvoice, invoiceUrl, merchantId, relateNumber, phone, email, realMoney, carrierNum, key, iv, timestamp, revision, itemName);
		if (!createInvoiceR.isSuccess()) {
			return createInvoiceR;
		}
		Map createInvoiceResMap = createInvoiceR.getData();
		//得到 隨機碼
		String randomNumber = (String) createInvoiceResMap.get("RandomNumber");
		String invoiceDate = (String) createInvoiceResMap.get("InvoiceDate");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");

		electronInvoice.setCustomerEmail(email);
		electronInvoice.setType(InvoiceTypeEnum.SUSS.getCode());
		electronInvoice.setUserId(userId);
		electronInvoice.setRechargeId(transactionId);
		electronInvoice.setMerchantId(merchantId);
		electronInvoice.setRelateNumber(relateNumber);
		electronInvoice.setInvoiceNo(invoiceNo);
		electronInvoice.setInvoiceDate(ElectronInvoiceUtil.stringToDate(invoiceDate, "yyyy-MM-dd HH:mm:ss").getTime());
		electronInvoice.setRandomNumber(randomNumber);
		electronInvoice.setCarrierNum(carrierNum);
		return R.status(this.saveOrUpdate(electronInvoice));
	}

	@Override
	@Async
	public R liveCreateInvoiceByRechargeObj(LineRechargeRecord lineRechargeRecord) {
		if (!isEnableCreateInvoice(OrderType.BuyPGP.getCode())) {
			return R.fail("暫未開放");
		}
		//需要判断 是不是 台湾的手机号，有才进行调用
		//查询用户信息
		ImUser imUser = userService.getById(lineRechargeRecord.getUserId());
		R checkPhone = checkPhone(imUser);
		if (!checkPhone.isSuccess()) {
			return checkPhone;
		}
		//查詢是否已經生成電子發票記錄
		ElectronInvoice electronInvoice = baseMapper.selectOne(Wrappers.<ElectronInvoice>query().lambda().eq(ElectronInvoice::getBizType, OrderType.BuyPGP.getCode()).eq(ElectronInvoice::getRechargeId, lineRechargeRecord.getId()));
		Long timestampTmp = new DateTime().getMillis();
		if (null == electronInvoice) {
			electronInvoice = new ElectronInvoice();
			electronInvoice.setType(InvoiceTypeEnum.NO.getCode());
			electronInvoice.setRechargeId(lineRechargeRecord.getId().toString());
			electronInvoice.setCreateTime(timestampTmp);
		}
		electronInvoice.setAuditId(lineRechargeRecord.getAuditId());
		electronInvoice.setAuditName(lineRechargeRecord.getAuditName());
		electronInvoice.setUpdateTime(timestampTmp);
		//得到金額
		BigDecimal realMoneyTem = BigDecimal.ZERO;
		if (null != lineRechargeRecord.getAmount() && lineRechargeRecord.getAmount().compareTo(BigDecimal.ZERO) > 0) {
			realMoneyTem = lineRechargeRecord.getAmount();
		} else {
			realMoneyTem = lineRechargeRecord.getRealMoney();
		}
		//判斷金額
		String remark = null;
		if (null == realMoneyTem || realMoneyTem.compareTo(BigDecimal.ZERO) <= 0) {
			remark = "發票金額需大于零";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return R.fail(remark);
		}
		String realMoney = realMoneyTem.setScale(0, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
		electronInvoice.setMoney(new BigDecimal(realMoney));

		//得到手機號 、url、特店编号，当前时间戳 接口版本、key、iv
		String phone = (String) checkPhone.getData();
		String email = imUser.getMail();
		Long timestamp = timestampTmp / 1000;
		String invoiceUrl = ParamCache.getValue(ParamConstant.INVOICE_URL);
		String merchantId = ParamCache.getValue(ParamConstant.INVOICE_MERCHANT_ID);
		String revision = ParamCache.getValue(ParamConstant.INVOICE_REVISION);
		String key = ParamCache.getValue(ParamConstant.INVOICE_KEY);
		String iv = ParamCache.getValue(ParamConstant.INVOICE_IV);
		String relateNumber = IdWorker.getIdStr();
		//得到手機條碼
		String carrierNum = imUser.getPhoneCode();
		if (Func.isNotBlank(carrierNum)) {
			//檢查手機條形碼
			R checkR = checkBarcode(electronInvoice, invoiceUrl, carrierNum, merchantId, key, iv, timestamp, revision);
			if (!checkR.isSuccess()) {
				log.error("用戶：{}手機條形碼錯誤===={}", imUser.getId(), carrierNum);
				carrierNum = "";
			}
		}
		String itemName = OrderType.BuyPGP.getValue();
		//創建發票
		R createInvoiceR = createInvoice(electronInvoice, invoiceUrl, merchantId, relateNumber, phone, email, realMoney, carrierNum, key, iv, timestamp, revision, itemName);
		if (!createInvoiceR.isSuccess()) {
			return createInvoiceR;
		}
		Map createInvoiceResMap = (Map) createInvoiceR.getData();

		//得到 隨機碼
		String randomNumber = (String) createInvoiceResMap.get("RandomNumber");
		String invoiceDate = (String) createInvoiceResMap.get("InvoiceDate");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");

		electronInvoice.setBizType(OrderType.BuyPGP.getCode());
		electronInvoice.setType(InvoiceTypeEnum.SUSS.getCode());
		electronInvoice.setUserId(lineRechargeRecord.getUserId());
		electronInvoice.setRechargeId(lineRechargeRecord.getId().toString());
		electronInvoice.setMerchantId(merchantId);
		electronInvoice.setRelateNumber(relateNumber);
		electronInvoice.setInvoiceNo(invoiceNo);
		electronInvoice.setInvoiceDate(ElectronInvoiceUtil.stringToDate(invoiceDate, "yyyy-MM-dd HH:mm:ss").getTime());
		electronInvoice.setRandomNumber(randomNumber);
		electronInvoice.setCarrierNum(carrierNum);
		this.saveOrUpdate(electronInvoice);
		return R.success("成功");
	}

	/**
	 * 檢查手機條形碼
	 *
	 * @param electronInvoice
	 * @param invoiceUrl
	 * @param carrierNum
	 * @param merchantId
	 * @param key
	 * @param iv
	 * @param timestamp
	 * @param revision
	 * @return
	 */
	private R checkBarcode(ElectronInvoice electronInvoice, String invoiceUrl, String carrierNum, String merchantId, String key, String iv, Long timestamp, String revision) {
		//測試 觸發開立發票接口
		//調用接口
//		String checkBarcodeUrl1 = invoiceUrl + InvoiceReqUrlEnum.觸發開立發票.getCode();
//		//得到訪問數據
//		String carrierNumEncryptData1 = ElectronInvoiceUtil.getTriggerIssueReqEncryptData(merchantId, "1236547895452565",key,iv);
//		String checkBarcodeJson1 = ElectronInvoiceUtil.getReqEncryptData(merchantId,timestamp,revision,carrierNumEncryptData1);
//		String checkBarcodeResult1 = HttpUtil.postJson(checkBarcodeUrl1,checkBarcodeJson1);

		//調用接口
		String checkBarcodeUrl = invoiceUrl + InvoiceReqUrlEnum.手機條碼驗證.getCode();
		//得到訪問數據
		String carrierNumEncryptData = ElectronInvoiceUtil.getBarCodeReqEncryptData(merchantId, carrierNum, key, iv);
		String remark = null;
		if (StringUtil.isBlank(carrierNumEncryptData)) {
			remark = "手機條碼驗證加密異常";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return R.fail(remark);
		}
		String checkBarcodeJson = ElectronInvoiceUtil.getReqEncryptData(merchantId, timestamp, revision, carrierNumEncryptData);
		String checkBarcodeResult = HttpUtil.postJson(checkBarcodeUrl, checkBarcodeJson);
		if (StringUtils.isBlank(checkBarcodeResult)) {
			remark = "手機條碼驗證請求接口異常";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return R.fail("請求手機條碼驗證接口異常");
		}
		ElectronInvoiceResVO checkBarcodeResultVO = JSONObject.parseObject(checkBarcodeResult, ElectronInvoiceResVO.class);
		if (Objects.isNull(checkBarcodeResultVO) || !checkBarcodeResultVO.isOk()) {
			remark = "手機條碼驗證返回數據解析出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + checkBarcodeResult);
			return R.fail("請求手機條碼驗證接口異常");
		}
		//得到加密數據
		String barcodeResData = checkBarcodeResultVO.getData();
		//解密
		Map barcodeResMap = ElectronInvoiceUtil.decrypt(barcodeResData, key, iv);
		if (Objects.isNull(barcodeResMap) || !barcodeResMap.containsKey("RtnCode") || !barcodeResMap.containsKey("IsExist")) {
			remark = "手機條碼驗證返回數據解密data出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + barcodeResData);
			return R.fail("請求手機條碼驗證接口異常");
		}
		//如果返回的結果成功，且 手機條碼存在 的時候，才能使用
		int rtnCode = (int) barcodeResMap.get("RtnCode");
		if (1 != rtnCode) {
			String rtnMsg = (String) barcodeResMap.get("RtnMsg");
			remark = "手機條碼驗證返回數據,校驗失敗:" + rtnMsg;
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark);
			return R.fail(rtnMsg);
		}
		return R.data(carrierNum);
	}

	/**
	 * 創建異常記錄
	 *
	 * @param invoiceUrl
	 * @param merchantId
	 * @param relateNumber
	 * @param phone
	 * @param realMoney
	 * @param carrierNum
	 * @param key
	 * @param iv
	 * @param timestamp
	 * @param revision
	 * @return
	 */
	private R<Map<String, Object>> createInvoice(ElectronInvoice electronInvoice, String invoiceUrl, String merchantId, String relateNumber, String phone, String email, String realMoney, String carrierNum, String key, String iv, Long timestamp, String revision,String itemName) {
		//開始創建發票
		String createInvoiceUrl = invoiceUrl + InvoiceReqUrlEnum.開立發票.getCode();
		//得到請求 加密 實體
		String createInvoiceEncryptData;
		if (electronInvoice.getBizScene() == 0 && OrderType.BuyPGP.getCode() == electronInvoice.getBizType()) {
			createInvoiceEncryptData = ElectronInvoiceUtil.getNowCreateInvoiceBuyPGPReqEncryptData(merchantId, relateNumber, phone, email, realMoney, carrierNum, key, iv,itemName);
		} else {
			createInvoiceEncryptData = ElectronInvoiceUtil.getNowCreateInvoiceReqEncryptData(merchantId, relateNumber, phone, email, realMoney, carrierNum, key, iv,itemName);
		}
		//延遲
		//String createInvoiceUrl = invoiceUrl + InvoiceReqUrlEnum.延遲開立發票.getCode();
		//String createInvoiceEncryptData = ElectronInvoiceUtil.getDelayCreateInvoiceReqEncryptData(merchantId,relateNumber,phone,realMoney,carrierNum,key,iv);
		//得到請求json
		String createInvoiceJson = ElectronInvoiceUtil.getReqEncryptData(merchantId, timestamp, revision, createInvoiceEncryptData);
		String createInvoiceResult = HttpUtil.postJson(createInvoiceUrl, createInvoiceJson);
		String remark = null;
		if (StringUtils.isBlank(createInvoiceResult)) {
			remark = "創建發票請求接口異常";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return R.fail("創建發票請求接口異常");
		}
		ElectronInvoiceResVO createInvoiceResultVO = JSONObject.parseObject(createInvoiceResult, ElectronInvoiceResVO.class);
		if (Objects.isNull(createInvoiceResultVO) || !createInvoiceResultVO.isOk()) {
			remark = "創建發票返回數據解析出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + createInvoiceResult);
			return R.fail("請求創建發票接口異常");
		}
		//得到加密數據
		String createInvoiceResData = createInvoiceResultVO.getData();
		//解密
		Map createInvoiceResMap = ElectronInvoiceUtil.decrypt(createInvoiceResData, key, iv);
		if (Objects.isNull(createInvoiceResMap) || !createInvoiceResMap.containsKey("RtnCode")) {
			remark = "創建發票返回數據解密出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + createInvoiceResData);
			return R.fail("請求創建發票接口異常");
		}
		//如果返回的結果成功，且 手機條碼存在 的時候，才能使用
		int code = (int) createInvoiceResMap.get("RtnCode");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");
		if (1 != code || StringUtils.isBlank(invoiceNo)) {
			String rtnMsg = (String) createInvoiceResMap.get("RtnMsg");
			remark = "創建發票返回數據，校驗失敗:" + code + rtnMsg;
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark);
			return R.fail(rtnMsg);
		}

		return R.data(createInvoiceResMap);
	}

	@Override
	public R queryInvoiceItem(Long id) {
		//根據id查詢 發票數據
		ElectronInvoice electronInvoice = baseMapper.selectById(id);
		if (null == electronInvoice || !InvoiceTypeEnum.SUSS.getCode().equals(electronInvoice.getType())) {
			return R.fail("查詢失敗");
		}
		String invoiceUrl = ParamCache.getValue(ParamConstant.INVOICE_URL);     //電子發票url
		String merchantId = ParamCache.getValue(ParamConstant.INVOICE_MERCHANT_ID);   //電子發票特店編號
		String revision = ParamCache.getValue(ParamConstant.INVOICE_REVISION);    //電子發票版本號
		String key = ParamCache.getValue(ParamConstant.INVOICE_KEY);     //電子發票key
		String iv = ParamCache.getValue(ParamConstant.INVOICE_IV);     //電子發票iv
		//開始創建發票
		String queryInvoiceUrl = invoiceUrl + InvoiceReqUrlEnum.發票明細.getCode();
		//得到 發票號碼、發票開立日期
		String invoiceNo = electronInvoice.getInvoiceNo();
		String invoiceDate = ElectronInvoiceUtil.format(new Date(electronInvoice.getInvoiceDate()), "yyyy-MM-dd");
		//得到請求 加密 實體
		String queryInvoiceEncryptData = ElectronInvoiceUtil.getQueryInvoiceReqEncryptData(merchantId, invoiceNo, invoiceDate, key, iv);
		//得到請求json
		String queryInvoiceJson = ElectronInvoiceUtil.getReqEncryptData(merchantId, new DateTime().getMillis() / 1000, revision, queryInvoiceEncryptData);
		String queryInvoiceResult = HttpUtil.postJson(queryInvoiceUrl, queryInvoiceJson);
		if (StringUtils.isBlank(queryInvoiceResult)) {
			return R.fail("查詢失敗");
		}
		ElectronInvoiceResVO queryInvoiceResultVO = JSONObject.parseObject(queryInvoiceResult, ElectronInvoiceResVO.class);
		if (Objects.isNull(queryInvoiceResultVO) || !queryInvoiceResultVO.isOk()) {
			log.error("請求查詢發票接口異常,解析異常" + queryInvoiceResult);
			return R.fail("查詢失敗");
		}
		//得到加密數據
		String queryInvoiceResData = queryInvoiceResultVO.getData();
		Map queryInvoiceResMap = ElectronInvoiceUtil.decrypt(queryInvoiceResData, key, iv);
		if (Objects.isNull(queryInvoiceResMap) || !queryInvoiceResMap.containsKey("RtnCode") || 1 != (int) queryInvoiceResMap.get("RtnCode")) {
			log.error("請求查詢發票接口,解密異常" + JSONObject.toJSONString(queryInvoiceResMap));
			return R.fail("查詢失敗");

		}
		ElectronInvoiceQueryDataVO result = ElectronInvoiceUtil.queryInvoiceMapToBean(queryInvoiceResMap);
		return R.data(result);
	}

	@Override
	public ElectronInvoice queryElectronInvoiceByRechargeId(Long rechargeId) {
		return baseMapper.selectOne(Wrappers.<ElectronInvoice>query().lambda().eq(ElectronInvoice::getBizType, OrderType.BuyPGP.getCode()).eq(ElectronInvoice::getBizScene, 0).eq(ElectronInvoice::getRechargeId, rechargeId));
	}

	@Override
	public ElectronInvoice queryElectronInvoiceByRechargeId(String rechargeId, Integer bizType) {
		return baseMapper.selectOne(Wrappers.<ElectronInvoice>query().lambda().eq(ElectronInvoice::getBizType, bizType).eq(ElectronInvoice::getBizScene, 0).eq(ElectronInvoice::getRechargeId, rechargeId));
	}

	/**
	 * 檢查手機號
	 *
	 * @param imUser
	 * @return
	 */
	private R checkPhone(ImUser imUser) {
		if (null == imUser) {
			return R.fail("用戶不存在");
		}
		String phone = imUser.getMobile();
		if (StringUtils.isBlank(phone)) {
			return R.fail("手機號為空");
		}
		//手機號碼 小于 4位
		if (phone.length() < 4) {
			return R.fail("手機號異常");
		}
		if (StringUtils.isAllBlank(imUser.getPhoneCode(), imUser.getMail())) {
			return R.fail("載具號跟郵箱都沒有,無法生成發票");
		}
		if (StringUtils.isBlank(imUser.getPhoneCode()) && !RegexUtil.match(RegexUtil.EMAIL, imUser.getMail())) {
			return R.fail("郵箱格式不對");
		}
		String country = phone.substring(0, 4);
		if (!"+886".equals(country)) {
			return R.fail("手機號為非臺灣地區");
		}
		String phoneTemp = phone.substring(4);
		//判斷是否 0 開始
		if (!"0".equals(phoneTemp.substring(0, 1))) {
			phoneTemp = "0" + phoneTemp;
		}

		return R.data(phoneTemp);
	}

	@Override
	public R createYesterdayInvoice(String date) throws Exception {
		if (Func.isNotEmpty(date)) {
			String[] split = Func.split(date, "~");
			String startTime = split[0];
			String endTime = split[1];
			startTime = startTime + " 00:00:00";
			endTime = endTime + " 00:00:00";
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			long parse1 = formatter.parse(startTime).getTime();
			long parse2 = formatter.parse(endTime).getTime();
			buildCreateYesterdayInvoice(parse1,parse2);
		}else {
		// 獲取今天凌晨毫秒值
		Long endTime = DateUtils.getBeforeDayZeroTime(0).getTime();
		// 獲取昨天凌晨毫秒值
		Long begTime = DateUtils.getBeforeDayZeroTime(1).getTime();
			buildCreateYesterdayInvoice(begTime,endTime);
		}
		return R.status(true);
	}

	public R buildCreateYesterdayInvoice(long startTime, long endTime) {
		String invoiceUrl = ParamCache.getValue(ParamConstant.INVOICE_URL);
		String merchantId = ParamCache.getValue(ParamConstant.INVOICE_MERCHANT_ID);
		String revision = ParamCache.getValue(ParamConstant.INVOICE_REVISION);
		String key = ParamCache.getValue(ParamConstant.INVOICE_KEY);
		String iv = ParamCache.getValue(ParamConstant.INVOICE_IV);
		String relateNumber = IdWorker.getIdStr();

		List<LineRechargeRecord> lineRechargeRecordList = lineRechargeRecordService.selectListByTime(startTime, endTime);
		// 將昨天所有充值記錄根據用戶id分組
		Map<Long, List<LineRechargeRecord>> userRechargeRecordMap = lineRechargeRecordList.stream()
			.collect(Collectors.groupingBy(LineRechargeRecord::getUserId));
		// 遍歷昨天每個用戶充值記錄
		userRechargeRecordMap.forEach((uid, recordList) -> {
			// 查询用户信息
			ImUser imUser = PGTalkUserCache.getImUser(uid);
			R phoneR = checkPhone(imUser);
			List<ElectronInvoice> list = new ArrayList<>();
			BigDecimal sumMoney = recordList.stream().map(LineRechargeRecord::getRealMoney).reduce(BigDecimal.ZERO, BigDecimal::add);

			// 先對每條充值記錄生成發票
			R<Map<String, Object>> mapR = buildElectronInvoice(imUser, (String) phoneR.getData(), sumMoney, invoiceUrl, merchantId, revision, key, iv);
			if (!mapR.isSuccess()) {
				return;
			}
			Map<String, Object> map = mapR.getData();
			//得到 隨機碼
			String randomNumber = (String) map.get("RandomNumber");
			String invoiceDate = (String) map.get("InvoiceDate");
			String invoiceNo = (String) map.get("InvoiceNo");

			for (LineRechargeRecord rechargeRecord : recordList) {
				// 創建對象
				ElectronInvoice electronInvoice = new ElectronInvoice();
				electronInvoice.setBizType(2);
				electronInvoice.setType(InvoiceTypeEnum.SUSS.getCode());
				electronInvoice.setUserId(uid);
				electronInvoice.setMerchantId(merchantId);
				electronInvoice.setRelateNumber(relateNumber);
				electronInvoice.setInvoiceNo(invoiceNo);
				electronInvoice.setInvoiceDate(ElectronInvoiceUtil.stringToDate(invoiceDate, "yyyy-MM-dd HH:mm:ss").getTime());
				electronInvoice.setRandomNumber(randomNumber);
				electronInvoice.setCarrierNum(imUser.getPhoneCode());
				electronInvoice.setRechargeId(rechargeRecord.getId().toString());
				String realMoney = rechargeRecord.getRealMoney().setScale(0, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString(); //實際金額
				electronInvoice.setMoney(new BigDecimal(realMoney));
				Long timeMillis = System.currentTimeMillis();
				electronInvoice.setUpdateTime(timeMillis);
				electronInvoice.setCreateTime(timeMillis);
				list.add(electronInvoice);
			}
			this.saveBatch(list);
		});
		return R.status(true);

	}

	/**
	 * 構建發票對象
	 *
	 * @param user  當前登錄用戶
	 * @param phone 手機號
	 * @param money 發票金額
	 * @return
	 */
	private R<Map<String, Object>> buildElectronInvoice(ImUser user, String phone, BigDecimal money, String invoiceUrl, String merchantId, String revision, String key, String iv) {
		// 創建對象
		ElectronInvoice electronInvoice = new ElectronInvoice();

		// 得到手機號 、url、特店编号，当前时间戳 接口版本、key、iv
		String email = user.getMail();
		Long timestamp = new DateTime().getMillis() / 1000;
		String relateNumber = IdWorker.getIdStr();
		//得到手機條碼
		String carrierNum = user.getPhoneCode();
		if (Func.isNotBlank(carrierNum)) {
			//檢查手機條形碼
			R checkR = yesterdaycheckBarcode(electronInvoice, invoiceUrl, carrierNum, merchantId, key, iv, timestamp, revision);
			if (!checkR.isSuccess()) {
				log.error("用戶：{}手機條形碼錯誤===={}", user.getId(), carrierNum);
				carrierNum = "";
			}
		}

		// 格式化金額
		money = money.setScale(0, BigDecimal.ROUND_DOWN).stripTrailingZeros();
		String moneyStr = money.toPlainString();

		//創建發票
		return yesterdayCreateInvoice(electronInvoice, invoiceUrl, merchantId, relateNumber, phone, email, moneyStr, carrierNum, key, iv, timestamp, revision);
	}

	/**
	 * 昨天發票異常記錄
	 *
	 * @param invoiceUrl
	 * @param merchantId
	 * @param relateNumber
	 * @param phone
	 * @param realMoney
	 * @param carrierNum
	 * @param key
	 * @param iv
	 * @param timestamp
	 * @param revision
	 * @return
	 */
	private R<Map<String, Object>> yesterdayCreateInvoice(ElectronInvoice electronInvoice, String invoiceUrl, String merchantId, String relateNumber, String phone, String email, String realMoney, String carrierNum, String key, String iv, Long timestamp, String revision) {
		//開始創建發票
		String createInvoiceUrl = invoiceUrl + InvoiceReqUrlEnum.開立發票.getCode();
		//得到請求 加密 實體
		String createInvoiceEncryptData = ElectronInvoiceUtil.getNowCreateInvoiceBuyPGPReqEncryptData(merchantId, relateNumber, phone, email, realMoney, carrierNum, key, iv, "PG點數");
		//延遲
		//String createInvoiceUrl = invoiceUrl + InvoiceReqUrlEnum.延遲開立發票.getCode();
//		String createInvoiceEncryptData = ElectronInvoiceUtil.getDelayCreateInvoiceReqEncryptData(merchantId,relateNumber,phone,realMoney,carrierNum,key,iv);
		//得到請求json
		String createInvoiceJson = ElectronInvoiceUtil.getReqEncryptData(merchantId, timestamp, revision, createInvoiceEncryptData);
		String createInvoiceResult = HttpUtil.postJson(createInvoiceUrl, createInvoiceJson);
		String remark = null;
		if (StringUtils.isBlank(createInvoiceResult)) {
			return R.fail("創建發票請求接口異常");
		}
		ElectronInvoiceResVO createInvoiceResultVO = JSONObject.parseObject(createInvoiceResult, ElectronInvoiceResVO.class);
		if (Objects.isNull(createInvoiceResultVO) || !createInvoiceResultVO.isOk()) {
			return R.fail("創建發票返回數據解析出錯");
		}
		//得到加密數據
		String createInvoiceResData = createInvoiceResultVO.getData();
		//解密
		Map createInvoiceResMap = ElectronInvoiceUtil.decrypt(createInvoiceResData, key, iv);
		if (Objects.isNull(createInvoiceResMap) || !createInvoiceResMap.containsKey("RtnCode")) {
			return R.fail("創建發票返回數據解密出錯");
		}
		//如果返回的結果成功，且 手機條碼存在 的時候，才能使用
		int code = (int) createInvoiceResMap.get("RtnCode");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");
		// 查询用户信息
		ImUser imUser = PGTalkUserCache.getImUser(electronInvoice.getUserId());
		if (1 != code || StringUtils.isBlank(invoiceNo)) {
			String rtnMsg = (String) createInvoiceResMap.get("RtnMsg");
			remark = "創建發票返回數據，校驗失敗:" + code + rtnMsg;
			log.error(remark);
			return R.fail(rtnMsg);
		}
		return R.data(createInvoiceResMap);
	}

	/**
	 * 檢查手機條形碼
	 *
	 * @param electronInvoice
	 * @param invoiceUrl
	 * @param carrierNum
	 * @param merchantId
	 * @param key
	 * @param iv
	 * @param timestamp
	 * @param revision
	 * @return
	 */
	private R yesterdaycheckBarcode(ElectronInvoice electronInvoice, String invoiceUrl, String carrierNum, String merchantId, String key, String iv, Long timestamp, String revision) {
		//測試 觸發開立發票接口
		//調用接口
//		String checkBarcodeUrl1 = invoiceUrl + InvoiceReqUrlEnum.觸發開立發票.getCode();
//		//得到訪問數據
//		String carrierNumEncryptData1 = ElectronInvoiceUtil.getTriggerIssueReqEncryptData(merchantId, "1236547895452565",key,iv);
//		String checkBarcodeJson1 = ElectronInvoiceUtil.getReqEncryptData(merchantId,timestamp,revision,carrierNumEncryptData1);
//		String checkBarcodeResult1 = HttpUtil.postJson(checkBarcodeUrl1,checkBarcodeJson1);

		//調用接口
		String checkBarcodeUrl = invoiceUrl + InvoiceReqUrlEnum.手機條碼驗證.getCode();
		//得到訪問數據
		String carrierNumEncryptData = ElectronInvoiceUtil.getBarCodeReqEncryptData(merchantId, carrierNum, key, iv);
		String remark = null;
		if (StringUtil.isBlank(carrierNumEncryptData)) {
			remark = "手機條碼驗證加密異常";
			return R.fail(remark);
		}
		String checkBarcodeJson = ElectronInvoiceUtil.getReqEncryptData(merchantId, timestamp, revision, carrierNumEncryptData);
		String checkBarcodeResult = HttpUtil.postJson(checkBarcodeUrl, checkBarcodeJson);
		if (StringUtils.isBlank(checkBarcodeResult)) {
			remark = "手機條碼驗證請求接口異常";
			return R.fail("請求手機條碼驗證接口異常");
		}
		ElectronInvoiceResVO checkBarcodeResultVO = JSONObject.parseObject(checkBarcodeResult, ElectronInvoiceResVO.class);
		if (Objects.isNull(checkBarcodeResultVO) || !checkBarcodeResultVO.isOk()) {
			remark = "手機條碼驗證返回數據解析出錯";
			log.error(remark + checkBarcodeResult);
			return R.fail("請求手機條碼驗證接口異常");
		}
		//得到加密數據
		String barcodeResData = checkBarcodeResultVO.getData();
		//解密
		Map barcodeResMap = ElectronInvoiceUtil.decrypt(barcodeResData, key, iv);
		if (Objects.isNull(barcodeResMap) || !barcodeResMap.containsKey("RtnCode") || !barcodeResMap.containsKey("IsExist")) {
			remark = "手機條碼驗證返回數據解密data出錯";
			log.error(remark + barcodeResData);
			return R.fail("請求手機條碼驗證接口異常");
		}
		//如果返回的結果成功，且 手機條碼存在 的時候，才能使用
		int rtnCode = (int) barcodeResMap.get("RtnCode");
		if (1 != rtnCode) {
			String rtnMsg = (String) barcodeResMap.get("RtnMsg");
			remark = "手機條碼驗證返回數據,校驗失敗:" + rtnMsg;
			log.error(remark);
			return R.fail(rtnMsg);
		}
		return R.data(carrierNum);
	}

	@Override
	public R createCompanyInvoice(Long userId, String transactionId, Integer invoiceType, Integer bizScene, Integer bizType, BigDecimal amount, BusinessInvoiceInfo businessInvoiceInfo) {
		amount = MoneyFormatUtils.moneyFormatToBigDecimal(amount, 0);
		if (invoiceType == 1 && (Func.isEmpty(businessInvoiceInfo) || Func.isAnyBlank(businessInvoiceInfo.getCustomerName(), businessInvoiceInfo.getCustomerIdentifier(), businessInvoiceInfo.getCustomerAddress(), businessInvoiceInfo.getCustomerEmail()))) {
			log.error("用戶：{}, 訂單號：{}, 由於公司開票信息不完善,無法開具公司發票==={}", userId, transactionId, Func.toJson(businessInvoiceInfo));
			return R.fail("由於公司開票信息不完善,無法開具公司發票");
		}
		String merchantId = ParamCache.getValue(ParamConstant.INVOICE_MERCHANT_ID);
		String relateNumber = IdWorker.getIdStr();
		ElectronInvoice electronInvoice = this.lambdaQuery()
			.eq(ElectronInvoice::getUserId, userId)
			.eq(ElectronInvoice::getRechargeId, transactionId)
			.eq(ElectronInvoice::getBizType, bizType)
			.eq(ElectronInvoice::getBizScene, bizScene).one();
		if (Func.isEmpty(electronInvoice)) {
			electronInvoice = new ElectronInvoice();
			electronInvoice.setCreateTime(System.currentTimeMillis());
		}
		electronInvoice.setBizType(bizType);
		electronInvoice.setBizScene(bizScene);
		electronInvoice.setInvoiceType(invoiceType);
		electronInvoice.setUserId(userId);
		electronInvoice.setRechargeId(transactionId);
		electronInvoice.setMerchantId(merchantId);
		electronInvoice.setRelateNumber(relateNumber);
		electronInvoice.setUpdateTime(System.currentTimeMillis());
		R<Map<String, Object>> createInvoiceR;
		String itemName = "服務費";
		if (invoiceType == 1) {
			electronInvoice.setCustomerName(businessInvoiceInfo.getCustomerName());
			electronInvoice.setCustomerIdentifier(businessInvoiceInfo.getCustomerIdentifier());
			electronInvoice.setCustomerEmail(businessInvoiceInfo.getCustomerEmail());
			electronInvoice.setCustomerAddress(businessInvoiceInfo.getCustomerAddress());
			electronInvoice.setCarrierNum("");
			createInvoiceR = createCompanyInvoice(electronInvoice, businessInvoiceInfo, MoneyFormatUtils.toString(amount), itemName);
		} else {
			Long timestamp = new DateTime().getMillis() / 1000;
			String invoiceUrl = ParamCache.getValue(ParamConstant.INVOICE_URL);
			String revision = ParamCache.getValue(ParamConstant.INVOICE_REVISION);
			String key = ParamCache.getValue(ParamConstant.INVOICE_KEY);
			String iv = ParamCache.getValue(ParamConstant.INVOICE_IV);
			// 查询用户信息
			ImUser user = PGTalkUserCache.getImUser(userId);
			R checkPhone = checkPhone(user);
			if (!checkPhone.isSuccess()) {
				return checkPhone;
			}
			String phone = (String) checkPhone.getData();
			String email = user.getMail();
			//得到手機條碼
			String carrierNum = user.getPhoneCode();
			if (Func.isNotBlank(carrierNum)) {
				//檢查手機條形碼
				R checkR = checkBarcode(electronInvoice, invoiceUrl, carrierNum, merchantId, key, iv, timestamp, revision);
				if (!checkR.isSuccess()) {
					log.error("用戶：{}手機條形碼錯誤===={}", user.getId(), carrierNum);
					carrierNum = "";
				}
			}
			electronInvoice.setCustomerEmail(email);
			electronInvoice.setCarrierNum(carrierNum);
			createInvoiceR = createInvoice(electronInvoice, invoiceUrl, merchantId, relateNumber, phone, email, MoneyFormatUtils.toString(amount), carrierNum, key, iv, timestamp, revision, itemName);
		}
		//創建發票
		if (!createInvoiceR.isSuccess()) {
			log.error("用戶：{}，訂單號：{}開立發票失敗===={}", userId, transactionId, createInvoiceR.getMsg());
			return createInvoiceR;
		}
		Map createInvoiceResMap = createInvoiceR.getData();
		//得到 隨機碼
		String randomNumber = (String) createInvoiceResMap.get("RandomNumber");
		String invoiceDate = (String) createInvoiceResMap.get("InvoiceDate");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");
		electronInvoice.setType(InvoiceTypeEnum.SUSS.getCode());
		electronInvoice.setRemark(InvoiceTypeEnum.SUSS.getValue());
		electronInvoice.setInvoiceNo(invoiceNo);
		electronInvoice.setInvoiceDate(ElectronInvoiceUtil.stringToDate(invoiceDate, "yyyy-MM-dd HH:mm:ss").getTime());
		electronInvoice.setRandomNumber(randomNumber);
		return R.status(this.saveOrUpdate(electronInvoice));
	}

	private R<Map<String, Object>> createCompanyInvoice(ElectronInvoice electronInvoice, BusinessInvoiceInfo businessInvoiceInfo, String realMoney, String itemName) {
		Long timestamp = new DateTime().getMillis() / 1000;
		String invoiceUrl = ParamCache.getValue(ParamConstant.INVOICE_URL);
		String revision = ParamCache.getValue(ParamConstant.INVOICE_REVISION);
		String key = ParamCache.getValue(ParamConstant.INVOICE_KEY);
		String iv = ParamCache.getValue(ParamConstant.INVOICE_IV);
		String merchantId = electronInvoice.getMerchantId();
		String relateNumber = electronInvoice.getRelateNumber();
		//開始創建發票
		String createInvoiceUrl = invoiceUrl + InvoiceReqUrlEnum.開立發票.getCode();
		//得到請求 加密 實體
		String createInvoiceEncryptData = ElectronInvoiceUtil.getNowCreateCompanyInvoiceReqEncryptData(itemName, merchantId, relateNumber, realMoney, key, iv, businessInvoiceInfo);
		//得到請求json
		String createInvoiceJson = ElectronInvoiceUtil.getReqEncryptData(merchantId, timestamp, revision, createInvoiceEncryptData);
		String createInvoiceResult = HttpUtil.postJson(createInvoiceUrl, createInvoiceJson);
		String remark = null;
		if (StringUtils.isBlank(createInvoiceResult)) {
			remark = "創建發票請求接口異常";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return R.fail("創建發票請求接口異常");
		}
		ElectronInvoiceResVO createInvoiceResultVO = JSONObject.parseObject(createInvoiceResult, ElectronInvoiceResVO.class);
		if (Objects.isNull(createInvoiceResultVO) || !createInvoiceResultVO.isOk()) {
			remark = "創建發票返回數據解析出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + createInvoiceResult);
			return R.fail("請求創建發票接口異常");
		}
		//得到加密數據
		String createInvoiceResData = createInvoiceResultVO.getData();
		//解密
		Map createInvoiceResMap = ElectronInvoiceUtil.decrypt(createInvoiceResData, key, iv);
		if (Objects.isNull(createInvoiceResMap) || !createInvoiceResMap.containsKey("RtnCode")) {
			remark = "創建發票返回數據解密出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + createInvoiceResData);
			return R.fail("請求創建發票接口異常");
		}
		//如果返回的結果成功，且 手機條碼存在 的時候，才能使用
		int code = (int) createInvoiceResMap.get("RtnCode");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");
		if (1 != code || StringUtils.isBlank(invoiceNo)) {
			String rtnMsg = (String) createInvoiceResMap.get("RtnMsg");
			remark = "創建發票返回數據，校驗失敗:" + code + rtnMsg;
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark);
			return R.fail(rtnMsg);
		}

		return R.data(createInvoiceResMap);
	}
}
