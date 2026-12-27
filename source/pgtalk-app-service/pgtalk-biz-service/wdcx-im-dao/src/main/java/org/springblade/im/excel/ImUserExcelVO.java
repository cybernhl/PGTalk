package org.springblade.im.excel;

import lombok.Data;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;

/**
 * 用戶導出表格
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ImUserExcelVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("手機號碼")
	private String mobile;

	@ExcelProperty("姓名")
	private String nickName;

	@ExcelProperty("群組")
	private String group;

	@ExcelProperty("性别")
	private String sex;

	@ExcelProperty("電子信箱")
	private String mail;

	@ExcelProperty("地區")
	private String province;

	@ExcelProperty("生日")
	private String birthday;

	@ExcelProperty("備注")
	private String remark;
}
