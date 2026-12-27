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
 * 用戶兌獎記錄
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UserPrizeExchangeRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "用戶ID")
	private Long userId;

	@ExcelProperty(value = "奖品編號")
	private Long prizeId;

	@ExcelProperty(value = "奖品名稱")
	private String prizeName;

	@ExcelProperty(value = "兌換條件")
	private String exchangeCondition;

	@ExcelProperty(value = "聯係人")
	private String contactPerson;

	@ExcelProperty(value = "聯係電話")
	private String contactNumber;

	@ExcelProperty(value = "用户备注")
	private String userRemark;

	@ExcelProperty(value = "兌獎狀態")
	private String status;

	@ExcelProperty(value = "兌換發起時間", converter = DateStringConverter.class)
	private Date createTime;

	@ExcelProperty(value = "最後處理時間", converter = DateStringConverter.class)
	private Date completeTime;

	@ExcelProperty(value = "最後處理人")
	private String operator;

	@ExcelProperty(value = "備註")
	private String remark;
}
