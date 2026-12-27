package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单记录
 *
 * @author Tyd
 * @date 2019/6/3 20:36
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LineRechargeRecordExcelVo implements Serializable {
	private static final long serialVersionUID = 1L;

    @ExcelProperty("匯款編號")
    private Long id;

    @ExcelProperty("用戶ID")
    private Long userId;

    @ExcelProperty("用戶暱稱")
    private String nickName;

    @ExcelProperty("匯款金額")
    private String money;

	@ExcelProperty("匯款卡號")
	private String account;

	@ExcelProperty("收款卡號")
	private String flowNo;

	@ExcelProperty("匯款類型")
	private String remittanceType;

    @ExcelProperty(value = "申請時間", converter = DateStringConverter.class)
    private Date createTime;

	@ExcelProperty("付款狀態")
	private String payStatus;

    @ExcelProperty("匯款狀態")
    private String status;

	@ExcelProperty("實際上分點數")
	private String totalAmount;

	@ExcelProperty("實際匯款賬號")
	private String remittanceAccount;

	@ExcelProperty("實際匯款金額")
	private String realMoney;

	@ExcelProperty("匯款時間")
	private String remittanceTime;

	@ExcelProperty(value = "處理時間", converter = DateStringConverter.class)
    private Date auditTime;

    @ExcelProperty("處理人")
    private String auditName;

	@ExcelProperty("發票編號")
	private String invoiceNo;

	@ExcelProperty("發票創建时间")
	private String invoiceDate;

	@ExcelProperty("發票狀態")
	private String invoiceType;

}
