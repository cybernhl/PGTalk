package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 問題反饋
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(60)
public class FeedbackExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 手机号
	 */
	@ExcelProperty(value = "手机號碼")
	private String phone;
	/**
	 * 问题类型
	 */
	@ExcelProperty(value = "問題類型")
	private String type;
	/**
	 * 1 安卓 2 苹果
	 */
	@ExcelProperty(value = "手機系統")
	private String device;
	/**
	 * 手机型号
	 */
	@ExcelProperty(value = "手機型號")
	private String model;
	/**
	 * 系统版本
	 */
	@ExcelProperty(value = "系统版本")
	private String version;
	/**
	 * 图片
	 */
	@ExcelProperty(value = "照片")
	private String image;
	/**
	 * 描述
	 */
	@ExcelProperty(value = "問題描述")
	private String description;

	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "创建时间", converter = DateStringConverter.class)
	private Date createTime;

}
