package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.TimestampStringConverter;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 錢包歷史
 *
 * @author Tyd
 * @date 2020/5/13 16:26
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class WalletHistoryExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("流水號")
	private Long id;

	@ExcelProperty("用户ID")
	private Long userId;

	@ExcelProperty("交易对象ID")
	private Long destId;

	@ExcelProperty("交易对象昵稱")
	private String nickName;

	@ExcelProperty("交易来源")
	private String destType;

	@ExcelProperty("交易类型")
	private String moneyType;

	@ExcelProperty("金額")
	private BigDecimal amount;

	@ExcelProperty("交易屬性")
	private String moneyDirect;

	@ExcelProperty(value = "交易时间", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
	private Long occurTime;

	@ExcelProperty("備註")
	private String content;
}

