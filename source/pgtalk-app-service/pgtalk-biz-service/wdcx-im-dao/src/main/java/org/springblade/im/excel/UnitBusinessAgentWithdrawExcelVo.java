package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Tyd
 * @date 2021/09/11 16:12
 */

@Data
@ApiModel(description = "统一商家结算")
public class UnitBusinessAgentWithdrawExcelVo {

	@ExcelProperty("結算單號")
	private Long id;

	@ExcelProperty("結賬類型")
	private String payType;

	@ExcelProperty("结算类型")
	private String checkoutPeriod;

	@ExcelProperty("店家ID")
	private Long userId;

	@ExcelProperty("店家名稱")
	private String nickName;

	@ExcelProperty("結賬時間")
	private LocalDateTime completeTime;

	@ExcelProperty("結賬金額")
	private BigDecimal amount;

	@ExcelProperty("狀態")
	private Integer status;

	@ExcelProperty("創建時間")
	private LocalDateTime createTime;

	@ExcelProperty("修改時間")
	private LocalDateTime updateTime;
}
