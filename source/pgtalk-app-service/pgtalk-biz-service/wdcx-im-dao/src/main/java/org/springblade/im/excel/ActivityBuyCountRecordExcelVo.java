package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 抽獎記錄
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ActivityBuyCountRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "購買流水號")
	private Long id;
	/**
	 * 关联id
	 */
	@ExcelProperty(value = "錢包記錄ID")
	private String relationId;
	/**
	 * 用户id
	 */
	@ExcelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 活动id
	 */
	@ExcelProperty(value = "開獎編號")
	private Long activityId;
	/**
	 * 购买价格
	 */
	@ExcelProperty(value = "金額（PGP）")
	private BigDecimal price;

	/**
	 * 次数
	 */
	@ExcelProperty(value = "購買數量")
	private Integer amount;
	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "購買时间", converter = DateStringConverter.class)
	private Date createTime;


}
