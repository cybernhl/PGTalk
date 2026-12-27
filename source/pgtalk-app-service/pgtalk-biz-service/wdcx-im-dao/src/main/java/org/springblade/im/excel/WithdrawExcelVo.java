package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.TimestampStringConverter;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 錢包歷史
 *
 * @author Tyd
 * @date 2020/5/13 16:26
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class WithdrawExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("流水號")
	private Long id;

	@ExcelProperty("钱包记录ID")
	private String destId;

	@ExcelProperty("用户ID")
	private Long userId;

	@ExcelProperty("店家ID")
	private Long businessID;

	@ExcelProperty("名稱")
	private String nickName;

	@ExcelProperty(value = "申請時間", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
	private Long createTime;

	@ExcelProperty("申請結賬數")
	private BigDecimal amount;

	@ExcelProperty("結賬方式")
	private String payType;

	@ExcelProperty("收款賬戶")
	private String account;

	@ExcelProperty("收款人姓名")
	private String payee;

	@ExcelProperty("結賬到賬數")
	private BigDecimal money;

	@ExcelProperty(" 結賬狀態")
	private String status;

	@ExcelProperty(value = "完成/取消时间", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
	private Long completeTime;

	@ExcelIgnore
	private String extendDataStr;

	@ExcelProperty("發票號碼")
	private String invoiceNo;
}

