package org.springblade.finance.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 電子發票詳情返回 對象
 *
 * @author lgq
 * @date 2020/08/10 15:17
 */
@Data
public class ElectronInvoiceItemDataVO implements Serializable {

	//平台商編號
	private int RtnCode ;
	//MerchantID
	private String MerchantID;
	//回傳資料
	private Header RpHeader;
	//回傳代碼
	private int TransCode;
	//回傳訊息
	private String TransMsg;
	//加密資料
	private String Data;

	@Data
	public static class Header implements Serializable {

		//時間戳
		private String Timestamp;

	}

	public boolean isOk() {
		return this.TransCode == 1;
	}
}
