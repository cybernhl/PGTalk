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
public class LiveConsumptionRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("打賞編號")
	private Long id;

	@ExcelProperty("用戶ID")
	private Long userId;

	@ExcelProperty("播主ID")
	private Long anchorId;

	@ExcelProperty("直播編號")
	private Long liveId;

	@ExcelProperty("禮物名稱")
	private String giftName;

	@ExcelProperty("禮物單價")
	private BigDecimal price;

	@ExcelProperty("禮物數量")
	private Integer quantity;

	@ExcelProperty("總價")
	private BigDecimal total;

	@ExcelProperty(value = "打賞時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;

}

