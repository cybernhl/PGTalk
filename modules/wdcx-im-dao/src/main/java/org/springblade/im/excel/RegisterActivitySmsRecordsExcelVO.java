package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

import java.time.LocalDateTime;

/**
 * @author Tyd
 * @date 2021/10/09 16:03
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class RegisterActivitySmsRecordsExcelVO {

	/**
	 * 名稱
	 */
	@ExcelProperty(value = "名稱")
	private String name;
	/**
	 * 發送時間
	 */
	@ExcelProperty(value = "發送時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 發送內容
	 */
	@ExcelProperty(value = "發送內容")
	private String content;
	/**
	 * 發送總數
	 */
	@ExcelProperty(value = "發送總數")
	private Integer sendCount;
	/**
	 * 發送人
	 */
	@ExcelProperty(value = "發送人")
	private String operator;
}
