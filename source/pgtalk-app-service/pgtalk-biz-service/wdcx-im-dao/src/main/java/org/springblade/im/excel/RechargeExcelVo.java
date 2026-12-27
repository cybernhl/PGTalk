package org.springblade.im.excel;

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
public class RechargeExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("流水號")
	private Long id;

	@ExcelProperty("钱包记录ID")
	private Long destId;

	@ExcelProperty("交易單據號")
	private String transactionId;

	@ExcelProperty("用戶ID")
	private Long userId;

	@ExcelProperty("支付金额")
	private BigDecimal money;

	@ExcelProperty("充值方式")
	private String source;

	@ExcelProperty("來源幣種")
	private String currency;

	@ExcelProperty("充值匯率")
	private BigDecimal exchangeRate;

	@ExcelProperty("充值金额")
	private BigDecimal amount;

	@ExcelProperty("來源賬戶ID")
	private String sourceId;

	@ExcelProperty(value = "充值時間", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
	private Long createTime;

	@ExcelProperty(" 充值狀態")
	private String status;

	@ExcelProperty(value = "期初餘額")
	private BigDecimal initBalance;

	@ExcelProperty(value = "期末餘額")
	private BigDecimal currentBalance;
}

