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
public class HoldingCurrencyCashBackRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "返利流水號")
	private Long id;

	@ExcelProperty(value = "錢包記錄ID")
	private String associateId;

	@ExcelProperty(value = "用戶ID")
	private Long userId;

	@ExcelProperty(value = "持倉金額（PGP）")
	private String holdingAmount;

	@ExcelProperty(value = "返利金額（PGP）")
	private String cashBackAmount;

	@ExcelProperty(value = "年化率")
	private String cashBackScale;

	@ExcelProperty(value = "返利到賬时间", converter = DateStringConverter.class)
	private Date completeTime;
}
