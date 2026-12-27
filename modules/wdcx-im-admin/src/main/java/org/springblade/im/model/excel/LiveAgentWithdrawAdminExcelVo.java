package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 代理商钻石提现
 *
 * @author Tyd
 * @date 2021/06/25 15:20
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveAgentWithdrawAdminExcelVo implements Serializable {

	@ExcelProperty("結算單號")
	private Long id;

	@ExcelProperty("代理商ID")
	private Long userId;

	@ExcelProperty("結賬類型")
	private String checkoutPeriod;

	@ExcelProperty("結賬時間")
	private String withdrawScope;

	@ExcelProperty("總收益(鑽石)")
	private BigDecimal amount;

	@ExcelProperty("手續費(鑽石)")
	private BigDecimal handlingFee;

	@ExcelProperty("結算金額NTD")
	private BigDecimal withdrawAmount;

	@ExcelProperty("保底金額 NTD")
	private BigDecimal guaranteedAmount;

	@ExcelProperty("狀態")
	private String status;

	@ExcelProperty("收款銀行")
	private String bankName;

	@ExcelProperty("分行名稱")
	private String bankBranch;

	@ExcelProperty("銀行賬戶")
	private String account;

	@ExcelProperty("收款人")
	private String payee;

	@ExcelProperty(value = "創建時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;

	@ExcelProperty(value = "修改時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;

	@ExcelProperty("修改人")
	private String operator;

	@ExcelProperty("備註")
	private String remark;

}
