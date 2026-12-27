package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 声聊主播
 *
 * @author Tyd
 * @date 2021-05-20 9:45
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class VoiceChatUserExcelVo extends VoiceChatUserAgentExcelVo {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "代理商ID")
	private Long userId;

	@ExcelProperty("排序")
	private Integer sort;

	@ExcelProperty(value = "修改時間", converter = DateStringConverter.class)
	private Date updateTime;

	@ExcelProperty(value = "修改人")
	private String operator;


}
