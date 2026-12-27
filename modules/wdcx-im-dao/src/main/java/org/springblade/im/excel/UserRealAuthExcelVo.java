package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 實名認證
 *
 * @author Tyd
 * @date 2019/6/3 20:36
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UserRealAuthExcelVo implements Serializable {
	private static final long serialVersionUID = 1L;

    @ExcelProperty("編號")
    private Long id;

    @ExcelProperty("用戶ID")
    private Long userId;

    @ExcelProperty("暱稱")
    private String nickName;

	@ExcelProperty(value = "證件類型")
	private String type;

	@ExcelProperty(value = "姓名")
	private String realName;

	@ExcelProperty(value = "聯絡電話")
	private String contactNumber;

	@ExcelProperty(value = "證件號碼")
	private String cardNo;

	@ExcelProperty(value = "證件正面照")
	private String frontUrl;

	@ExcelProperty(value = "證件反面照")
	private String behindUrl;

	@ExcelProperty("銀行卡號")
	private String bankCardNo;

	@ExcelProperty("銀行名稱")
	private String bankName;

	@ExcelProperty("戶名")
	private String account;

	@ExcelProperty("開戶行名稱")
	private String bankBranchName;

	@ExcelProperty("銀行卡圖片")
	private String bankUrl;

	@ExcelProperty(value = "創建時間", format = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

	@ExcelProperty("狀態")
	private String status;

	@ExcelProperty(value = "審核時間", format = "yyyy-MM-dd HH:mm:ss")
	private Date reviewTime;

	@ExcelProperty("審核人")
	private String operator;
}
