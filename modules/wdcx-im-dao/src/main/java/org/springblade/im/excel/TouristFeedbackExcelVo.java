package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;

/**
 * 游客問題反饋
 *
 * @author Tyd
 * @date 2020/5/14 9:41
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TouristFeedbackExcelVo extends FeedbackExcelVo implements Serializable {

	/**
	 *  遊客姓名
	 */
	@ExcelProperty(value = " 遊客姓名")
	private String name;

	/**
	 *  遊客姓名
	 */
	@ExcelProperty(value = " 電子郵箱")
	private String email;

}
