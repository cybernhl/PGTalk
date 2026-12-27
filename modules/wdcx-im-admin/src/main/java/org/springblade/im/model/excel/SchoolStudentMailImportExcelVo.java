package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

/**
 * 學生郵箱
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class SchoolStudentMailImportExcelVo {

	private static final long serialVersionUID = 1L;

	/**
	 * 活動ID
	 */
	@ExcelProperty("活動ID")
	private Long activityId;
	/**
	 * 名字
	 */
	@ExcelProperty("名字")
	private String name;
	/**
	 * 學號
	 */
	@ExcelProperty("學號")
	private String studentId;
	/**
	 * 郵箱
	 */
	@ExcelProperty("郵箱")
	private String mail;
}
