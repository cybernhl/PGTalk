package org.springblade.common.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.common.model.vo.BusinessInvoiceInfo;
import org.springblade.common.model.vo.ElectronInvoiceQueryDataVO;
import org.springblade.core.tool.utils.Func;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 電子發票工具类
 *
 * @author lgq
 * @date 2019/6/10 14:09
 */
public class ElectronInvoiceUtil {

	private static final Logger log = LoggerFactory.getLogger(ElectronInvoiceUtil.class);

	public static final String CHARSET = "UTF-8";


	public static final String UPPERCODE = "QWERTYUIOPASDFGHJKLZXCVBNM";
	public static final String SPECIALCODE = "-.";
	public static final String NUMBERS = "0123456789";
	/**
	 * 請求
	 * @return
	 */
	public static String getReqEncryptData(String merchantId, Long timestamp,String  revision,String data) {
		Map map = new HashMap();
		Map mapItem = new HashMap();
		map.put("MerchantID",merchantId);
		mapItem.put("Timestamp",timestamp);
		mapItem.put("Revision",revision);
		map.put("RqHeader",mapItem);
		map.put("Data",data);
        return JSONObject.toJSONString(map);
    }

	/**
	 * 創建電子發票json
	 * @param merchantId 特店編號
	 * @param phone 手機號
	 * @param phone 郵箱
	 * @param realMoney 發票金額
	 * @return
	 */
	private static Map getCreateInvoiceReqMap(String merchantId, String relateNumber,String phone, String email, String realMoney,String carrierNum, String itemName) {
		String carrierType;
		if (Func.isBlank(carrierNum)) {
			carrierType = "1";
		} else {
			carrierType = "3";
		}
		Map map = new HashMap();
		map.put("MerchantID",merchantId);//特店編號
		map.put("RelateNumber",relateNumber);//特店自訂編號
		map.put("CustomerID","");//客戶編號
		map.put("CustomerIdentifier","");//統一編號
		map.put("CustomerName","");//客戶名稱
		map.put("CustomerAddr","");//客戶地址
		map.put("CustomerPhone",phone);//客戶手機號碼
		map.put("CustomerEmail",email);//客戶電子信箱
		map.put("ClearanceMark","");//通關方式 TaxType=1 為非必填
		map.put("Print","0");//列印註記 0：不列印 1：要列印
		map.put("Donation","0");//捐贈註記
		map.put("LoveCode","");//捐贈碼
		map.put("CarrierType",carrierType);//載具類別 空字串：無載具 1：綠界電子發票載具 2：自然人憑證號碼 3：手機條碼載具
		map.put("CarrierNum",carrierNum);//構建載具編號
		map.put("TaxType","1");//課稅類別
		map.put("SpecialTaxType",0);//特種稅額類別
		map.put("SalesAmount",Long.parseLong(realMoney));//發票總金額(含稅)
		map.put("InvoiceRemark","");//發票備註
		map.put("Items",getCreateInvoiceItemReqMap(itemName, realMoney));//發票明顯
		map.put("InvType","07");//字軌類別
		map.put("vat","1");//字軌類別

		//返回加密數據
		return map;

	}

	/**
	 * 創建電子發票json
	 * @param merchantId 特店編號
	 * @param phone 手機號
	 * @param phone 郵箱
	 * @param realMoney 發票金額
	 * @return
	 */
	private static Map getCreateInvoiceReqBuyPGPMap(String merchantId, String relateNumber,String phone, String email, String realMoney,String carrierNum, String itemName) {
		String carrierType;
		if (Func.isBlank(carrierNum)) {
			carrierType = "1";
		} else {
			carrierType = "3";
		}
		Map map = new HashMap();
		map.put("MerchantID",merchantId);//特店編號
		map.put("RelateNumber",relateNumber);//特店自訂編號
		map.put("CustomerID","");//客戶編號
		map.put("CustomerIdentifier","");//統一編號
		map.put("CustomerName","");//客戶名稱
		map.put("CustomerAddr","");//客戶地址
		map.put("CustomerPhone",phone);//客戶手機號碼
		map.put("CustomerEmail",email);//客戶電子信箱
		map.put("ClearanceMark","");//通關方式 TaxType=1 為非必填
		map.put("Print","0");//列印註記 0：不列印 1：要列印
		map.put("Donation","0");//捐贈註記
		map.put("LoveCode","");//捐贈碼
		map.put("CarrierType",carrierType);//載具類別 空字串：無載具 1：綠界電子發票載具 2：自然人憑證號碼 3：手機條碼載具
		map.put("CarrierNum",carrierNum);//構建載具編號
		map.put("TaxType","1");//課稅類別
		map.put("SpecialTaxType",0);//特種稅額類別
		map.put("SalesAmount",Long.parseLong(realMoney));//發票總金額(含稅)
		map.put("InvoiceRemark","");//發票備註
		map.put("Items",getCreateInvoiceItemReqBuyPGPMap(itemName, realMoney));//發票明顯
		map.put("InvType","07");//字軌類別
		map.put("vat","1");//字軌類別

		//返回加密數據
		return map;

	}

	/**
	 * 創建電子發票json
	 * @param merchantId 特店編號
	 * @param realMoney 發票金額
	 * @return
	 */
	private static Map getCreateCompanyInvoiceReqMap(String itemName, String merchantId, String relateNumber, String realMoney, BusinessInvoiceInfo businessInvoiceInfo) {
		Map map = new HashMap();
		map.put("MerchantID",merchantId);//特店編號
		map.put("RelateNumber",relateNumber);//特店自訂編號
		map.put("CustomerID","");//客戶編號
		map.put("CustomerIdentifier",businessInvoiceInfo.getCustomerIdentifier());//統一編號
		map.put("CustomerName",businessInvoiceInfo.getCustomerName());//客戶名稱
		map.put("CustomerAddr",businessInvoiceInfo.getCustomerAddress());//客戶地址
		map.put("CustomerPhone","");//客戶手機號碼
		map.put("CustomerEmail",businessInvoiceInfo.getCustomerEmail());//客戶電子信箱
		map.put("ClearanceMark","");//通關方式 TaxType=1 為非必填
		map.put("Print","1");//列印註記 0：不列印 1：要列印
		map.put("Donation","0");//捐贈註記
		map.put("LoveCode","");//捐贈碼
		map.put("CarrierType","");//載具類別 空字串：無載具 1：綠界電子發票載具 2：自然人憑證號碼 3：手機條碼載具
		map.put("CarrierNum","");//構建載具編號
		map.put("TaxType","1");//課稅類別
		map.put("SpecialTaxType",0);//特種稅額類別
		map.put("SalesAmount",Long.parseLong(realMoney));//發票總金額(含稅)
		map.put("InvoiceRemark","");//發票備註
		map.put("Items",getCreateInvoiceItemReqMap(itemName, realMoney));//發票明顯
		map.put("InvType","07");//字軌類別
		map.put("vat","1");//字軌類別

		//返回加密數據
		return map;

	}

	/**
	 * 創建公司電子發票 加密json
	 *
	 * @param merchantId 特店編號
	 * @param realMoney  發票金額
	 * @return
	 */
	public static String getNowCreateCompanyInvoiceReqEncryptData(String itemName, String merchantId, String relateNumber, String realMoney, String key, String iv, BusinessInvoiceInfo businessInvoiceInfo) {
		try {
			Map map = getCreateCompanyInvoiceReqMap(itemName, merchantId, relateNumber, realMoney, businessInvoiceInfo);
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson, CHARSET);
			//返回加密數據
			return AES128CbcPkcs7Util.encrypt(encodeData, key, iv);
		} catch (UnsupportedEncodingException e) {
			log.error("創建電子發票加密異常", e);
		}
		//返回加密數據
		return null;
	}

	/**
	 * 通用開發票
	 * @param merchantId
	 * @param relateNumber
	 * @param phone
	 * @param email
	 * @param realMoney
	 * @param carrierNum
	 * @param key
	 * @param iv
	 * @param itemName
	 * @return
	 */
    public static String getNowCreateInvoiceReqEncryptData(String merchantId, String relateNumber,String phone, String email,String realMoney,String carrierNum,String key,String iv,String itemName) {
		try {
			Map map = getCreateInvoiceReqMap(merchantId,relateNumber,phone,email,realMoney,carrierNum, itemName);
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			//返回加密數據
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("創建電子發票加密異常",e);
		}
		//返回加密數據
		return null;
	}

	/**
	 * 購買PGP
	 * @param merchantId
	 * @param relateNumber
	 * @param phone
	 * @param email
	 * @param realMoney
	 * @param carrierNum
	 * @param key
	 * @param iv
	 * @param itemName
	 * @return
	 */
	public static String getNowCreateInvoiceBuyPGPReqEncryptData(String merchantId, String relateNumber,String phone, String email,String realMoney,String carrierNum,String key,String iv,String itemName) {
		try {
			Map map = getCreateInvoiceReqBuyPGPMap(merchantId,relateNumber,phone,email,realMoney,carrierNum, itemName);
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			//返回加密數據
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("創建電子發票加密異常",e);
		}
		//返回加密數據
		return null;
	}

	/**
	 * 延遲創建電子發票 加密json
	 * @param merchantId 特店編號
	 * @param phone 手機號
	 * @param realMoney 發票金額
	 * @return
	 */
	public static String getDelayCreateInvoiceReqEncryptData(String merchantId, String relateNumber,String phone, String email,String realMoney,String carrierNum,String key,String iv) {
		try {
			Map map = getCreateInvoiceReqMap(merchantId,relateNumber,phone,email,realMoney,carrierNum,"PG點數");
			map.put("DelayFlag","1");
			map.put("DelayDay",7);
			map.put("Tsr",relateNumber);
			map.put("PayType","2");
			map.put("PayAct","ECPAY");
			map.put("NotifyURL","");
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			//返回加密數據
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("延遲創建電子發票加密異常",e);
		}
		//返回加密數據
		return null;
	}


	private static List<Map> getCreateInvoiceItemReqBuyPGPMap(String name, String realMoney){
		List<Map> result = new ArrayList<>();
		Map map = new HashMap();
		map.put("ItemSeq",1);//商品序號
		map.put("ItemName",name);//商品名稱
		map.put("ItemCount",Long.parseLong(realMoney));//商品數量
		map.put("ItemWord","個");//商品單位
		map.put("ItemPrice",1);//商品單價
		map.put("ItemTaxType","");//商品單價
		//計算 商品合計
		//1. 當 vat = 1, 且 TaxType = 1 或 4:  ItemPrice(含稅)*ItemCount = ItemAmount(含稅)
		map.put("ItemAmount",Long.parseLong(realMoney));//商品單價
		map.put("ItemRemark","");//商品單價
		result.add(map);
		return result;
	}

	private static List<Map> getCreateInvoiceItemReqMap(String name, String realMoney){
		List<Map> result = new ArrayList<>();
		Map map = new HashMap();
		map.put("ItemSeq",1);//商品序號
		map.put("ItemName",name);//商品名稱
		map.put("ItemCount",1);//商品數量
		map.put("ItemWord","個");//商品單位
		map.put("ItemPrice",Long.parseLong(realMoney));//商品單價
		map.put("ItemTaxType","");//商品單價
		//計算 商品合計
		//1. 當 vat = 1, 且 TaxType = 1 或 4:  ItemPrice(含稅)*ItemCount = ItemAmount(含稅)
		map.put("ItemAmount",Long.parseLong(realMoney));//商品單價
		map.put("ItemRemark","");//商品單價
		result.add(map);
		return result;
	}

	/**
	 * 創建查詢 手機條碼
	 * @param merchantId 特店編號
	 * @param carrierNum 手機條碼
	 * @param key
	 * @param iv
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	public static String getBarCodeReqEncryptData(String merchantId, String carrierNum,String key,String iv){
		try {
			Map map = new HashMap();
			map.put("MerchantID",merchantId);//特店編號
			map.put("BarCode",carrierNum);//手機條碼
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("手機條碼加密異常",e);
		}
		//返回加密數據
		return null;
	}


	/**
	 * 觸發開立發票
	 * @param merchantId
	 * @param tsr
	 * @param key
	 * @param iv
	 * @return
	 */
	public static String getTriggerIssueReqEncryptData(String merchantId, String tsr,String key,String iv){
		try {
			Map map = new HashMap();
			map.put("MerchantID",merchantId);//特店編號
			map.put("Tsr",tsr);
			map.put("PayType","2");//手機條碼
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("觸發開立發票",e);
		}
		//返回加密數據
		return null;
	}



	/**
	 * 查詢發票明顯json
	 * @param merchantId
	 * @param invoiceNo
	 * @param invoiceDate
	 * @param key
	 * @param iv
	 * @return
	 */
	public static String getQueryInvoiceReqEncryptData(String merchantId, String invoiceNo,String invoiceDate,String key,String iv){
		try {
			Map map = new HashMap();
			map.put("MerchantID",merchantId);//特店編號
			map.put("InvoiceNo",invoiceNo);//查詢編碼
			map.put("InvoiceDate",invoiceDate);//時間
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("手機條碼加密異常",e);
		}
		//返回加密數據
		return null;
	}

	/**
	 * 根據特店編號查詢電子發票詳情
	 * @param merchantId 特店編號
	 * @param relateNumber 特店自訂編號
	 * @param key
	 * @param iv
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	public static String getInvoiceItemByRelateNumReqEncryptData(String merchantId, String relateNumber,String key,String iv){
		try {
			Map map = new HashMap();
			map.put("MerchantID",merchantId);//特店編號
			map.put("RelateNumber",relateNumber);//特店自訂編號
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			//返回加密數據
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("電子發票詳情加密異常",e);
		}
		//返回加密數據
		return null;
	}

	/**
	 * 根據發票編號與發票開立時間查詢發票
	 * @param merchantId 特店編號
	 * @param invoiceNo 發票號碼
	 * @param invoiceDate 發票開立日期
	 * @param key
	 * @param iv
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	public static String getInvoiceItemByInvoiceNoReqEncryptData(String merchantId, String invoiceNo,String invoiceDate,String key,String iv){
		try {
			Map map = new HashMap();
			map.put("MerchantID",merchantId);//特店編號
			map.put("InvoiceNo",invoiceNo);//特店自訂編號
			map.put("InvoiceDate",invoiceDate);//發票開立日期
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			//返回加密數據
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("電子發票詳情加密異常",e);
		}
		//返回加密數據
		return null;
	}

	/**
	 * 生成手機條碼
	 * @param length
	 * @return
	 */
	public static String getCarrierNum(int length) {
		StringBuffer sb = new StringBuffer(UPPERCODE).append(SPECIALCODE).append(NUMBERS);
		String allCharacters = sb.toString();
		StringBuffer randomString = new StringBuffer();
		Random rnd = new Random();
		for (int i = 0; i < length; i++) {
			int randomIndex = rnd.nextInt(allCharacters.length());
			randomString.append(allCharacters.charAt(randomIndex));
		}
		return randomString.toString();
	}

	/**
	 * 解密，返回Map
	 * @param data
	 * @return
	 */
	public static Map decrypt(String data,String key,String iv){
		try {
			String decryptData = AES128CbcPkcs7Util.decrypt(data,key,iv);
			String URLDecoderData = URLDecoder.decode(decryptData,CHARSET);
			Map map = JSON.parseObject(URLDecoderData);
			return map;
		} catch (UnsupportedEncodingException e) {
			log.error("電子發票解密失敗");
		}
		return null;
	}

	/**
	 * 解密，返回Map
	 * @param data
	 * @return
	 */
	public static String decryptRetDecoderData(String data,String key,String iv){
		try {
			String decryptData = AES128CbcPkcs7Util.decrypt(data,key,iv);
			String URLDecoderData = URLDecoder.decode(decryptData,CHARSET);
			return URLDecoderData;
		} catch (UnsupportedEncodingException e) {
			log.error("電子發票解密失敗");
		}
		return null;
	}

	/**
	 * 時間裝換
	 * @param strDate
	 * @param pattern
	 * @return
	 */
	public static Date stringToDate(String strDate, String pattern) {
		if (StringUtils.isBlank(strDate)){
			return null;
		}

		DateTimeFormatter fmt = DateTimeFormat.forPattern(pattern);
		return fmt.parseLocalDateTime(strDate).toDate();
	}


	/**
	 * 時間
	 * @param date
	 * @param pattern
	 * @return
	 */
	public static String format(Date date, String pattern) {
		if(date != null){
			SimpleDateFormat df = new SimpleDateFormat(pattern);
			return df.format(date);
		}
		return null;
	}


	/**
	 * 作廢發票
	 * @param merchantId
	 * @param invoiceNo
	 * @param invoiceDate
	 * @param reason
	 * @param key
	 * @param iv
	 * @return
	 */
	public static String getInvalidReqEncryptData(String merchantId, String invoiceNo,String invoiceDate, String reason, String key,String iv){
		try {
			Map<String,Object> map = new HashMap();
			map.put("MerchantID",merchantId);
			map.put("InvoiceNo",invoiceNo);
			map.put("InvoiceDate",invoiceDate);//手機條碼
			map.put("Reason",reason);
			String dataJson = JSONObject.toJSONString(map);
			String encodeData = URLEncoder.encode(dataJson,CHARSET);
			return AES128CbcPkcs7Util.encrypt(encodeData,key,iv);
		} catch (UnsupportedEncodingException e) {
			log.error("觸發開立發票",e);
			return null;
		}
	}

	public static ElectronInvoiceQueryDataVO queryInvoiceMapToBean(Map map){
		ElectronInvoiceQueryDataVO result = new ElectronInvoiceQueryDataVO();
		result.setRtnCode((Integer)  map.get("RtnCode"));
		result.setRtnMsg((String) map.get("RtnMsg"));
		result.setIIS_Mer_ID((Integer) map.get("IIS_Mer_ID"));
		result.setIIS_Number((String) map.get("IIS_Number"));
		result.setIIS_Relate_Number((String) map.get("IIS_Relate_Number"));
		result.setIIS_Customer_ID((String) map.get("IIS_Customer_ID"));
		result.setIIS_Identifier((String) map.get("IIS_Identifier"));
		result.setIIS_Customer_Name((String) map.get("IIS_Customer_Name"));
		result.setIIS_Customer_Addr((String) map.get("IIS_Customer_Addr"));
		result.setIIS_Customer_Phone((String) map.get("IIS_Customer_Phone"));
		result.setIIS_Customer_Email((String) map.get("IIS_Customer_Email"));
		result.setIIS_Clearance_Mark((String) map.get("IIS_Clearance_Mark"));
		result.setIIS_Type((String) map.get("IIS_Type"));
		result.setIIS_Category((String) map.get("IIS_Category"));
		result.setIIS_Tax_Type((String) map.get("IIS_Tax_Type"));
		result.setSpecialTaxType((Integer) map.get("SpecialTaxType"));
		result.setIIS_Tax_Rate((BigDecimal) map.get("IIS_Tax_Rate"));
		result.setIIS_Tax_Amount((Integer) map.get("IIS_Tax_Amount"));
		result.setIIS_Sales_Amount((Integer) map.get("IIS_Sales_Amount"));
		result.setIIS_Check_Number((String) map.get("IIS_Check_Number"));
		result.setIIS_Carrier_Type((String) map.get("IIS_Carrier_Type"));
		result.setIIS_Carrier_Num((String) map.get("IIS_Carrier_Num"));
		result.setIIS_Love_Code((String) map.get("IIS_Love_Code"));
		result.setIIS_IP((String) map.get("IIS_IP"));
		result.setIIS_Create_Date((String) map.get("IIS_Create_Date"));
		result.setIIS_Issue_Status((String) map.get("IIS_Issue_Status"));
		result.setIIS_Invalid_Status((String) map.get("IIS_Invalid_Status"));
		result.setIIS_Upload_Status((String) map.get("IIS_Upload_Status"));
		result.setIIS_Upload_Date((String) map.get("IIS_Upload_Date"));
		result.setIIS_Turnkey_Status((String) map.get("IIS_Turnkey_Status"));
		result.setIIS_Remain_Allowance_Amt((int) map.get("IIS_Remain_Allowance_Amt"));
		result.setIIS_Print_Flag((String) map.get("IIS_Print_Flag"));
		result.setIIS_Award_Flag((String) map.get("IIS_Award_Flag"));
		result.setIIS_Award_Type((Integer) map.get("IIS_Award_Type"));
		result.setIIS_Random_Number((String) map.get("IIS_Random_Number"));
		result.setInvoiceRemark((String) map.get("InvoiceRemark"));
		result.setPosBarCode((String) map.get("PosBarCode"));
		result.setQRCode_Left((String) map.get("QRCode_Left"));
		result.setQRCode_Right((String) map.get("QRCode_Right"));
		List<Map> itemMap = (List<Map>) map.get("Items");
		List<ElectronInvoiceQueryDataVO.InvoiceItem> items = new ArrayList<>();
		if(null != itemMap && itemMap.size() > 0){
			for(Map mapItem : itemMap){
				ElectronInvoiceQueryDataVO.InvoiceItem itemObj = new ElectronInvoiceQueryDataVO.InvoiceItem();
				itemObj.setItemSeq((Integer) mapItem.get("ItemSeq"));
				itemObj.setItemName((String) mapItem.get("ItemName"));
				itemObj.setItemCount((BigDecimal) mapItem.get("ItemCount"));
				itemObj.setItemWord((String) mapItem.get("ItemWord"));
				itemObj.setItemPrice((BigDecimal) mapItem.get("ItemPrice"));
				itemObj.setItemTaxType((String) mapItem.get("ItemTaxType"));
				itemObj.setItemAmount((BigDecimal) mapItem.get("ItemAmount"));
				itemObj.setItemRemark((String) mapItem.get("ItemRemark"));
				items.add(itemObj);
			}

		}
		result.setItems(items);
		return result;
	}

}
