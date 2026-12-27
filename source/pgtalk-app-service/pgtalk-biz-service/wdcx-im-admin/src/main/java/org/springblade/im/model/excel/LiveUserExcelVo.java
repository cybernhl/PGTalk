package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import lombok.Data;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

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
public class LiveUserExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("主播ID")
	private Long userId;

	@ExcelProperty("主播暱稱")
	private String userName;

	@ExcelProperty("联系电话")
	private String telephone;

	@ExcelProperty(value = "加入時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;

	@ExcelProperty("直播總時長(分鐘)")
	private Integer openMinute;

	@ExcelProperty("打賞收益總數(PGP)")
	private BigDecimal consumptionMoney;

	@ExcelProperty("主播狀態")
	private String userStatus;

	@ExcelProperty("直播狀態")
	private String liveStatus;

	@ExcelProperty(value = "最近開播時間", converter = DateStringConverter.class)
	private Date lastOpenTime;
}

