package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户记录
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(60)
public class SpreadUserExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

    @ExcelProperty("用戶ID")
    private Long id;

    @ExcelProperty("用戶暱稱")
    private String nickName;

    @ExcelProperty("頭像")
    private String headUrl;

    @ExcelProperty("手機號")
    private String mobile;

	@ExcelProperty("消費總額")
	private BigDecimal consumptionMoney;

	@ExcelProperty("一代推薦人數")
	private Integer recommendedNumber;
}
