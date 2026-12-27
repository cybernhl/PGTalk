package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import com.alibaba.excel.converters.doubleconverter.DoubleStringConverter;
import lombok.Data;

import java.io.Serializable;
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
public class ActivityRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "開獎編號")
	private Long activityId;

	@ExcelProperty("開獎標題")
	private String title;

	@ExcelProperty(value = "用戶ID")
	private Long userId;

	@ExcelProperty("暱稱")
	private String nickName;

	@ExcelProperty("手機號")
	private String mobile;

	@ExcelProperty(value = "抽獎結果")
	private String drawResult;

	@ExcelProperty(value = "數量", converter = DoubleStringConverter.class)
	private Double amount;

	@ExcelProperty(value = "抽獎时间", converter = DateStringConverter.class)
	private Date createTime;

}
