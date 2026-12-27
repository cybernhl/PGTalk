package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.OrderType;
import org.springblade.common.utils.ElectronInvoiceUtil;
import org.springblade.common.utils.Result;
import org.springblade.common.utils.ResultCode;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RegexUtil;
import org.springblade.finance.model.vo.ElectronInvoiceResVO;
import org.springblade.finance.service.ElectronInvoiceService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.entity.ElectronInvoice;
import org.springblade.im.finance.enums.InvoiceReqUrlEnum;
import org.springblade.im.finance.enums.InvoiceTypeEnum;
import org.springblade.im.mapper.ElectronInvoiceMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.ParamCache;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 電子發票信息記錄 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-04-09
 */
@Slf4j
@Service
public class ElectronInvoiceServiceImpl extends ServiceImpl<ElectronInvoiceMapper, ElectronInvoice> implements ElectronInvoiceService {

	/**
	 * 檢查手機號
	 * @param imUser
	 * @return
	 */
	private Result checkPhone(ImUser imUser){
		if(null == imUser){
			return Result.fail("用戶不存在");
		}
		String phone = imUser.getMobile();
		if(StringUtils.isBlank(phone)){
			return Result.fail("手機號為空");
		}
		//手機號碼 小于 4位
		if(phone.length() < 4){
			return Result.fail("手機號異常");
		}
		if (StringUtils.isAllBlank(imUser.getPhoneCode(), imUser.getMail())) {
			return Result.fail("載具號跟郵箱都沒有,無法生成發票");
		}
		if (StringUtils.isBlank(imUser.getPhoneCode()) && ! RegexUtil.match(RegexUtil.EMAIL, imUser.getMail())){
			return Result.fail("郵箱格式不對");
		}
		String country = phone.substring(0,4);
		if(!"+886".equals(country)){
			return Result.fail("手機號為非臺灣地區");
		}
		String phoneTemp = phone.substring(4);
		//判斷是否 0 開始
		if(!"0".equals(phoneTemp.substring(0,1))){
			phoneTemp = "0" + phoneTemp;
		}

		return Result.data(phoneTemp);
	}

	private boolean isEnableCreateInvoice(Integer bizType) {
		OrderType orderType = OrderType.acquireByCode(bizType);
		String key = "IsEnable" + orderType.name() + "CreateInvoice";
		return Func.toBoolean(ParamCache.getValue(key), true);
	}

	@Override
	public Result createInvoice(Long userId, String transactionId, Integer bizType, BigDecimal amount) {
		if (!isEnableCreateInvoice(bizType)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		//需要判断 是不是 台湾的手机号，有才进行调用
		//查询用户信息
		ImUser imUser = PGTalkUserCache.getImUser(userId);
		Result checkPhone = checkPhone(imUser);
		if(!checkPhone.isSuccess()){
			return checkPhone;
		}
		//查詢是否已經生成電子發票記錄
		ElectronInvoice electronInvoice = baseMapper.selectOne(Wrappers.<ElectronInvoice>query().lambda().eq(ElectronInvoice::getBizType, bizType).eq(ElectronInvoice::getRechargeId,transactionId));
		Long timestampTmp = new DateTime().getMillis();
		if(null == electronInvoice){
			electronInvoice = new ElectronInvoice();
			electronInvoice.setType(InvoiceTypeEnum.NO.getCode());
			electronInvoice.setRechargeId(transactionId);
			electronInvoice.setCreateTime(timestampTmp);
		}
		electronInvoice.setBizScene(0);
		electronInvoice.setBizType(bizType);
		electronInvoice.setUpdateTime(timestampTmp);
		//得到金額
		BigDecimal realMoneyTem = amount;
		//判斷金額
		String remark = null;
		if(null == realMoneyTem || realMoneyTem.compareTo(BigDecimal.ZERO) <= 0){
			remark = "發票金額需大于零";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return Result.fail(remark);
		}
		String realMoney = realMoneyTem.setScale(0, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
		electronInvoice.setMoney(new BigDecimal(realMoney));

		//得到手機號 、url、特店编号，当前时间戳 接口版本、key、iv
		String phone = (String)checkPhone.getData();
		String email = imUser.getMail();
		Long timestamp = timestampTmp/1000;
		String invoiceUrl =  ParamCache.getValue(ParamConstant.INVOICE_URL);
		String merchantId =  ParamCache.getValue(ParamConstant.INVOICE_MERCHANT_ID);
		String revision =  ParamCache.getValue(ParamConstant.INVOICE_REVISION);
		String key =  ParamCache.getValue(ParamConstant.INVOICE_KEY);
		String iv =  ParamCache.getValue(ParamConstant.INVOICE_IV);
		String relateNumber = IdWorker.getIdStr();
		//得到手機條碼
		String carrierNum = imUser.getPhoneCode();
		if (Func.isNotBlank(carrierNum)) {
			//檢查手機條形碼
			Result checkR = checkBarcode(electronInvoice,invoiceUrl,carrierNum,merchantId,key,iv,timestamp,revision);
			if(!checkR.isSuccess()){
				log.error("用戶：{}手機條形碼錯誤===={}", imUser.getId(), carrierNum);
				carrierNum = "";
			}
		}
		String itemName = OrderType.acquireByCode(bizType).getValue();
		//創建發票
		Result createInvoiceR = createInvoice(electronInvoice, invoiceUrl, merchantId, relateNumber, phone, email, realMoney, carrierNum, key, iv, timestamp, revision, itemName);
		if(!createInvoiceR.isSuccess()){
			return  createInvoiceR;
		}
		Map createInvoiceResMap = (Map) createInvoiceR.getData();

		//得到 隨機碼
		String randomNumber = (String) createInvoiceResMap.get("RandomNumber");
		String invoiceDate = (String) createInvoiceResMap.get("InvoiceDate");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");

		electronInvoice.setType(InvoiceTypeEnum.SUSS.getCode());
		electronInvoice.setUserId(userId);
		electronInvoice.setRechargeId(transactionId);
		electronInvoice.setMerchantId(merchantId);
		electronInvoice.setRelateNumber(relateNumber);
		electronInvoice.setInvoiceNo(invoiceNo);
		electronInvoice.setInvoiceDate(ElectronInvoiceUtil.stringToDate(invoiceDate,"yyyy-MM-dd HH:mm:ss").getTime());
		electronInvoice.setRandomNumber(randomNumber);
		electronInvoice.setCarrierNum(carrierNum);
		this.saveOrUpdate(electronInvoice);
		return Result.success(ResultCode.SUCCESS);
	}

	@Override
	public Result liveCreateInvoiceByDiamondPurchaseRecord(DiamondPurchaseRecord diamondPurchaseRecord) {
		return createInvoice(diamondPurchaseRecord.getUserId(), diamondPurchaseRecord.getId().toString(), OrderType.Diamond.getCode(), diamondPurchaseRecord.getPayPgp());
	}

	/**
	 * 檢查手機條形碼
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
	private Result checkBarcode(ElectronInvoice electronInvoice,String invoiceUrl,String carrierNum,String merchantId,String key,String iv,Long timestamp,String  revision){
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
		String carrierNumEncryptData = ElectronInvoiceUtil.getBarCodeReqEncryptData(merchantId, carrierNum,key,iv);
		String remark = null;
		if(StringUtil.isBlank(carrierNumEncryptData)){
			remark = "手機條碼驗證加密異常";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return Result.fail(remark);
		}
		String checkBarcodeJson = ElectronInvoiceUtil.getReqEncryptData(merchantId,timestamp,revision,carrierNumEncryptData);
		String checkBarcodeResult = HttpUtil.postJson(checkBarcodeUrl,checkBarcodeJson);
		if(StringUtils.isBlank(checkBarcodeResult)){
			remark = "手機條碼驗證請求接口異常";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return Result.fail("請求手機條碼驗證接口異常");
		}
		ElectronInvoiceResVO checkBarcodeResultVO = JSONObject.parseObject(checkBarcodeResult,ElectronInvoiceResVO.class);
		if(Objects.isNull(checkBarcodeResultVO) || !checkBarcodeResultVO.isOk()){
			remark = "手機條碼驗證返回數據解析出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + checkBarcodeResult);
			return Result.fail("請求手機條碼驗證接口異常");
		}
		//得到加密數據
		String barcodeResData = checkBarcodeResultVO.getData();
		//解密
		Map barcodeResMap = ElectronInvoiceUtil.decrypt(barcodeResData,key,iv);
		if(Objects.isNull(barcodeResMap) || !barcodeResMap.containsKey("RtnCode") || !barcodeResMap.containsKey("IsExist")){
			remark = "手機條碼驗證返回數據解密data出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + barcodeResData);
			return Result.fail("請求手機條碼驗證接口異常");
		}
		//如果返回的結果成功，且 手機條碼存在 的時候，才能使用
		int rtnCode = (int) barcodeResMap.get("RtnCode");
		if(1 != rtnCode){
			String rtnMsg = (String) barcodeResMap.get("RtnMsg");
			remark = "手機條碼驗證返回數據,校驗失敗:" + rtnMsg;
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark);
			return Result.fail(rtnMsg);
		}
		return Result.data(carrierNum);
	}

	/**
	 * 創建異常記錄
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
	private Result createInvoice(ElectronInvoice electronInvoice,String invoiceUrl,String merchantId,String relateNumber,String phone,String email,String realMoney,String carrierNum,String key,String iv,Long timestamp,String revision,String itemName){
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
		String createInvoiceJson = ElectronInvoiceUtil.getReqEncryptData(merchantId,timestamp,revision,createInvoiceEncryptData);
		String createInvoiceResult = HttpUtil.postJson(createInvoiceUrl,createInvoiceJson);
		String remark = null;
		if(StringUtils.isBlank(createInvoiceResult)){
			remark = "創建發票請求接口異常";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			return Result.fail("創建發票請求接口異常");
		}
		ElectronInvoiceResVO createInvoiceResultVO = JSONObject.parseObject(createInvoiceResult,ElectronInvoiceResVO.class);
		if(Objects.isNull(createInvoiceResultVO) || !createInvoiceResultVO.isOk()){
			remark = "創建發票返回數據解析出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark + createInvoiceResult);
			return Result.fail("請求創建發票接口異常");
		}
		//得到加密數據
		String createInvoiceResData = createInvoiceResultVO.getData();
		//解密
		Map createInvoiceResMap = ElectronInvoiceUtil.decrypt(createInvoiceResData,key,iv);
		if(Objects.isNull(createInvoiceResMap) || !createInvoiceResMap.containsKey("RtnCode")){
			remark = "創建發票返回數據解密出錯";
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark +createInvoiceResData);
			return Result.fail("請求創建發票接口異常");
		}
		//如果返回的結果成功，且 手機條碼存在 的時候，才能使用
		int code = (int) createInvoiceResMap.get("RtnCode");
		String invoiceNo = (String) createInvoiceResMap.get("InvoiceNo");
		if(1 !=code || StringUtils.isBlank(invoiceNo)){
			String rtnMsg = (String) createInvoiceResMap.get("RtnMsg");
			remark = "創建發票返回數據，校驗失敗" + code + rtnMsg;
			electronInvoice.setType(InvoiceTypeEnum.FILE.getCode());
			electronInvoice.setRemark(remark);
			this.saveOrUpdate(electronInvoice);
			log.error(remark);
			return Result.fail(rtnMsg);
		}

		return Result.data(createInvoiceResMap);
	}

	@Override
	public void invoiceVoid(Long userId, String rechargeId, Integer bizType, String reason) {
		ElectronInvoice electronInvoice = this.lambdaQuery().eq(ElectronInvoice::getBizType, rechargeId).eq(ElectronInvoice::getRechargeId, bizType).eq(ElectronInvoice::getUserId, userId).eq(ElectronInvoice::getType, InvoiceTypeEnum.SUSS).one();
		if (Func.isEmpty(electronInvoice)) {
			log.error("用戶：{}此交易開立發票失敗,無需作廢發票==={}", userId, rechargeId);
			return;
		}
		String invoiceUrl =  ParamCache.getValue(ParamConstant.INVOICE_URL);
		String merchantId =  ParamCache.getValue(ParamConstant.INVOICE_MERCHANT_ID);
		String revision =  ParamCache.getValue(ParamConstant.INVOICE_REVISION);
		String key =  ParamCache.getValue(ParamConstant.INVOICE_KEY);
		String iv =  ParamCache.getValue(ParamConstant.INVOICE_IV);
		Long timestamp = Instant.now().getEpochSecond();
		String invoiceDate = DateUtils.timeStamp2Date(Func.toStr(electronInvoice.getInvoiceDate() / 1000), "yyyy/MM/dd");
		//開始作廢
		String invoiceVoidUrl = invoiceUrl + InvoiceReqUrlEnum.作廢發票.getCode();
		//得到請求 加密 實體
		String invalidReqEncryptData = ElectronInvoiceUtil.getInvalidReqEncryptData(merchantId, electronInvoice.getInvoiceNo(), invoiceDate, reason, key,iv);
		//得到請求json
		String invalidEncryptData = ElectronInvoiceUtil.getReqEncryptData(merchantId,timestamp,revision,invalidReqEncryptData);
		String invalidVoidResult = HttpUtil.postJson(invoiceVoidUrl,invalidEncryptData);

		if(StringUtils.isBlank(invalidVoidResult)){
			log.error("發票作廢失敗，無數據返回");
			electronInvoice.setType(InvoiceTypeEnum.VOID_FILE.getCode());
			electronInvoice.setRemark("作廢發票請求失敗");
			this.updateById(electronInvoice);
			return;
		}
		ElectronInvoiceResVO electronInvoiceResVO = JSONObject.parseObject(invalidVoidResult,ElectronInvoiceResVO.class);
		if(Func.isEmpty(electronInvoiceResVO) || !electronInvoiceResVO.isOk()){
			log.error("發票作廢失敗===={}", invalidVoidResult);
			electronInvoice.setType(InvoiceTypeEnum.VOID_FILE.getCode());
			electronInvoice.setRemark("作廢發票數據解析失敗");
			this.updateById(electronInvoice);
			return;
		}
		//得到加密數據
		String data = electronInvoiceResVO.getData();
		//解密
		Map invalidResMap = ElectronInvoiceUtil.decrypt(data, key, iv);
		if(Func.isEmpty(invalidResMap) || !invalidResMap.containsKey("RtnCode")){
			log.error("發票作廢解密失敗===={}", data);
			electronInvoice.setType(InvoiceTypeEnum.VOID_FILE.getCode());
			electronInvoice.setRemark("作廢發票數據解密失敗");
			this.updateById(electronInvoice);
			return;
		}
		int code = (int) invalidResMap.get("RtnCode");
		String invoiceNo = (String) invalidResMap.get("InvoiceNo");
		String msg = (String) invalidResMap.get("RtnMsg");
		if (code == 1 && Func.isNotBlank(invoiceNo)) {
			electronInvoice.setType(InvoiceTypeEnum.VOID.getCode());
			electronInvoice.setRemark(reason);
			this.updateById(electronInvoice);
		} else {
			log.error("發票作廢失敗===={}", msg);
			electronInvoice.setType(InvoiceTypeEnum.VOID.getCode());
			electronInvoice.setRemark("作廢理由：" + reason + "，作廢結果:" + msg);
			this.updateById(electronInvoice);
		}
	}
}
