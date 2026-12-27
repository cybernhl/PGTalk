package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.TimestampStringConverter;

import java.io.Serializable;

/**
 * 商家Excel
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class BusinessExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("店家ID")
	private Long id;

	@ExcelProperty("用戶ID")
	private Long userId;

	@ExcelProperty("代理ID")
	private Long agentId;

	@ExcelProperty("店家名稱")
	private String nickName;

	@ExcelProperty("手机号")
	private String mobile;

	@ExcelProperty("類型")
	private String type;

	@ExcelProperty("店家地址")
	private String address;

	@ExcelProperty("状态")
	private String status;

	@ExcelProperty(value = "入駐时间", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
	private Long createTime;
}
