package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;

/**
 * 問題反饋
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class AppFeedbackExcelVo extends FeedbackExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 用戶ID
	 */
	@ExcelProperty(value = "用戶ID")
	private Long userId;

}
