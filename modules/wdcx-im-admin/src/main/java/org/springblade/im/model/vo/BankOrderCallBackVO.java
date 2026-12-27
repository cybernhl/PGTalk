package org.springblade.im.model.vo;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 银行订单查询
 *
 * @author Tyd
 * @date 2020/08/10 15:17
 */
@Data
@XStreamAlias("SMX")
public class BankOrderCallBackVO implements Serializable {

	@XStreamAlias("Header")
	private Header header;

	@XStreamAlias("SvcRs")
	private SvcRq SvcRs;

	@Data
	public static class Header {

		// 交易代码
		@XStreamAlias("TxnId")
		private String txnId;
		// 交易结果
		@XStreamAlias("Status")
		private Status status;
	}

	@Data
	public static class Status {

		// 交易結果代碼(0:成功 其它:錯誤)
		@XStreamAlias("StatusCode")
		private String statusCode;
		//交易結果錯誤代碼說明
		@XStreamAlias("StatusDesc")
		private String statusDesc;
	}

	@Data
	public static class SvcRq {

		//實際入帳帳號
		@XStreamAlias("ACCTNO")
		private String ACCTNO;
		//查詢委託單位代碼 0：全部
		@XStreamAlias("INQOPTNO")
		private String INQOPTNO;
		//查詢帳務日起日 YYYYMMDD。與交易日二擇一
		@XStreamAlias("BDATE")
		private String BDATE;
		//查詢帳務日迄日 YYYYMMDD。與交易日二擇一
		@XStreamAlias("EDATE")
		private String EDATE;
		//詢交易日起日 YYYYMMDD。與帳務日二擇一
		@XStreamAlias("SBDATE")
		private String SBDATE;
		//查詢交易日迄日 YYYYMMDD。與帳務日二擇一
		@XStreamAlias("SEDATE")
		private String SEDATE;
		//查詢交易時間起日 HHMM 可空白，若有值限以交易日查詢
		@XStreamAlias("SBTIME")
		private String SBTIME;
		//查詢交易時間迄日 HHMM 可空白，若有值限以交易日查詢
		@XStreamAlias("SETIME")
		private String SETIME;
		//查詢特定虛擬帳號(限以帳務日查詢且查詢區間限 7 日內委託單位代號不得空白或為 0)
		@XStreamAlias("VACNO")
		private String VACNO;
		/**
		 * 中間鍵值資料 第 1 次為空白。
		 * 第 2 次開始直接由前一筆下行資料中遞送(需將此欄位填入上次
		 * 下行電文的 <TEMPDATA>；直至回傳<TEMPDATA>值為空白)
		 */
		@XStreamAlias("TEMPDATA")
		private String TEMPDATA;

		@XStreamAlias("DETAIL")
		private Detail detail;
	}

	@Data
	public static class Detail {

		// 序號
		@XStreamAlias("ITEMNO")
		private String ITEMNO;
		//交易日 YYYYMMDD
		@XStreamAlias("TXNDATE")
		private String TXNDATE;
		//交易時間 HHmmSS
		@XStreamAlias("TXNTIME")
		private String TXNTIME;
		//帳務日 YYYYMMDD
		@XStreamAlias("REODATE")
		private String REODATE;
		//代收通路中文說明
		@XStreamAlias("REOTYPE")
		private String REOTYPE;
		//代收通路代碼
		//（A:臨櫃 B/P:語音 C:網銀 D:行動銀 E/R:匯款 F:FXML G:全繳
		//J:ADM M:MOD T:ATM X:eATM）
		@XStreamAlias("SOURCE")
		private String SOURCE;
		//虛擬帳號
		@XStreamAlias("REOMAIL")
		private String REOMAIL;
		//幣別
		@XStreamAlias("CURRENCY")
		private String CURRENCY;
		//金額正負號(+/-；負號為沖正交易)
		@XStreamAlias("REODCCODE")
		private String REODCCODE;
		//金額
		//(交易幣別為外幣時含小數點及小數位數 2 位)
		@XStreamAlias("AMT")
		private String AMT;
		//代收行/轉出行/匯款行
		//外幣交易時為 SWIFT CODE(自行轉帳交易固定為 CDIBTWTPXXX)
		@XStreamAlias("REOSND")
		private String REOSND;
		//存繳人/匯款人/附言
		//轉出帳號
		@XStreamAlias("REONAME")
		private String REONAME;
		// 外幣轉帳交易之轉出帳號對映統編/身份證字號
		@XStreamImplicit(itemFieldName="REOIDNO")
		private List<String> REOIDNO;
		// 交易序號
		@XStreamAlias("NUM")
		private String NUM;
	}
}
