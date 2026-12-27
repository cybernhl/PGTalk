package org.springblade.common.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 電子發票信息返回 對象
 *
 * @author lgq
 * @date 2020/08/10 15:17
 */
@Data
public class ElectronInvoiceQueryDataVO implements Serializable {

	//平台商編號
	private Integer RtnCode ;
	//回應訊息
	private String RtnMsg;
	//特店編號
	private Integer IIS_Mer_ID;
	//發票號碼
	private String IIS_Number;
	//特店自訂編號
	private String IIS_Relate_Number;
	//客戶編號
	private String IIS_Customer_ID;
	//買方統編
	private String IIS_Identifier;
	//客戶名稱
	private String IIS_Customer_Name;
	//客戶地址
	private String IIS_Customer_Addr;
	//客戶電話
	private String IIS_Customer_Phone;
	//客戶電子信箱
	private String IIS_Customer_Email;
	//通關方式
	private String IIS_Clearance_Mark;
	//發票種類
	private String IIS_Type;
	//發票類別
	private String IIS_Category;
	//課稅別
	private String IIS_Tax_Type;
	//特種稅額類別
	private Integer SpecialTaxType;
	//稅率
	private BigDecimal IIS_Tax_Rate;
	//稅率
	private Integer IIS_Tax_Amount;
	//發票金額
	private Integer IIS_Sales_Amount;
	//發票檢查碼
	private String IIS_Check_Number;
	//載具類別
	private String IIS_Carrier_Type;
	//載具編號
	private String IIS_Carrier_Num;
	//捐款單位捐贈碼
	private String IIS_Love_Code;
	//發票開立 IP
	private String IIS_IP;
	//發票開立時間
	private String IIS_Create_Date;
	//發票開立狀態
	private String IIS_Issue_Status;
	//發票作廢狀態
	private String IIS_Invalid_Status;
	//發票上傳狀態
	private String IIS_Upload_Status;
	//發票上傳時間
	private String IIS_Upload_Date;
	//發票上傳後 接收狀態
	private String IIS_Turnkey_Status;
	//折讓剩餘金額
	private int IIS_Remain_Allowance_Amt;
	//列印旗標
	private String IIS_Print_Flag;
	//中獎期標
	private String IIS_Award_Flag;
	//中獎種類
	private Integer IIS_Award_Type;
	//隨機碼
	private String IIS_Random_Number;
	//發票備註
	private String InvoiceRemark;
	//顯示電子發
	//票 BARCODE
	//用
	private String PosBarCode;
	//顯示電子發
	private String QRCode_Left;

//顯示電子發
//票 QRCODE
//右邊用

	private String QRCode_Right;

	//回傳資料
	private List<InvoiceItem> Items;

	@Data
	public static class InvoiceItem implements Serializable {
		//商品序號
		private Integer ItemSeq;
		//商品名稱
		private String ItemName;
		//商品名稱
		private BigDecimal ItemCount;
		//商品名稱
		private String ItemWord;
		//商品單價
		private BigDecimal ItemPrice;
		//商品課稅別
		private String ItemTaxType;
		//商品合計
		private BigDecimal ItemAmount;
		//商品備註說
		//明
		private String ItemRemark;

	}

}
