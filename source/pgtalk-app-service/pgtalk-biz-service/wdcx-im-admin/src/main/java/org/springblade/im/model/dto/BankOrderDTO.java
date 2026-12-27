package org.springblade.im.model.dto;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import lombok.Data;
import org.springblade.core.tool.utils.DateUtil;

import java.io.Serializable;
import java.util.Date;

/**
 * 银行订单查询
 *
 * @author Tyd
 * @date 2020/08/10 15:17
 */
@Data
@XStreamAlias("SMX")
public class BankOrderDTO implements Serializable {

	@XStreamAlias("Header")
	private Header header;

	@XStreamAlias("SvcRq")
	private SvcRq svcRq;

	@Data
	public static class Header {

		// 傳輸日期 YYYYMMDD
		@XStreamAlias("Date")
		private String Date;
		//傳輸時間 HHmmSS
		@XStreamAlias("Time")
		private String Time;
		//傳送端公司統編。
		@XStreamAlias("SenderID")
		private String SenderID;
		//接收端代號(固定 809)
		@XStreamAlias("ReceID")
		private String ReceID;
		//密碼
		@XStreamAlias("Password")
		private String Password;
		//交易代碼(固定 V522)
		@XStreamAlias("TxnId")
		private String TxnId;
	}

	@Data
	public static class SvcRq {

		//客戶統編
		@XStreamAlias("IDNO")
		private String IDNO;
		//實際入帳帳號
		@XStreamAlias("ACNO")
		private String ACNO;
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
		@XStreamAlias("TEMPD")
		private String TEMPD;
	}
}
