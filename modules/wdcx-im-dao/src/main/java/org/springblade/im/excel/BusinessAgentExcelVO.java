package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/08/27 14:15
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class BusinessAgentExcelVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 店家ID
	 */
	@ExcelProperty(value = "店家ID")
	private Long userId;
	/**
	 * 店家暱稱
	 */
	@ExcelProperty(value = "店家暱稱")
	private String nickName;
	/**
	 * 联系方式
	 */
	@ExcelProperty(value = "聯絡電話")
	private String contact;

	/**
	 * 加入時間
	 */
	@ExcelProperty(value = "加入時間")
	private Long createTime;

	/**
     * 总收益
	 */
	@ExcelProperty("总收益")
	private BigDecimal totalIncome;

	/**
	 * 店家狀態
	 */
	@ExcelProperty(value = "店家狀態")
	private Integer status;

	@ExcelProperty("登录账号")
	private String mobile;
}
