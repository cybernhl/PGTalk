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
 * 錢包歷史
 *
 * @author Tyd
 * @date 2020/5/13 16:26
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveRoomRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("直播編號")
	private Long id;

	@ExcelProperty("播主ID")
	private Long userId;

	@ExcelProperty("播主暱稱")
	private String userName;

	@ExcelProperty("房間標題")
	private String title;

	@ExcelProperty(value = "開播時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;

	@ExcelProperty(value = "關播時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime finishTime;

	@ExcelProperty("直播時長")
	private String openMinute;

	@ExcelProperty("直播分類")
	private String liveClassifyId;

	@ExcelProperty("房間類型")
	private String roomType;

	@ExcelProperty("成就值")
	private Integer totalViewer;

	@ExcelProperty("總觀看人數")
	private Integer audienceCount;

	@ExcelProperty("本場收益(PGP)")
	private BigDecimal consumptionMoney;

	@ExcelProperty("本場收益(鑽石)")
	private BigDecimal consumptionDiamond;

	@ExcelProperty("打賞人數")
	private Integer consumptionUserCount;
}

