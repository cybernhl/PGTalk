package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.TimestampStringConverter;

import java.io.Serializable;

/**
 * 直播消息
 *
 * @author Tyd
 * @date 2021/12/15 14:43
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveMessageExcelVo implements Serializable {

	@ExcelProperty("用戶ID")
	private Long fromId;

	@ExcelProperty("用戶頭像")
	private String headUrl;

	@ExcelProperty("用戶暱稱")
	private String fromName;

	@ExcelProperty("聯繫方式")
	private String phone;

	@ExcelProperty("輸入文字")
	private String content;

	@ExcelProperty(value = "傳送時間", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
	private Long sendTime;
}
