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
 * 用户记录
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(60)
public class UserExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

    @ExcelProperty("用戶ID")
    private Long id;

    @ExcelProperty("用戶暱稱")
    private String nickName;

	@ExcelProperty("頭像")
	private String headUrl;

	@ExcelProperty("手機號")
	private String mobile;

	@ExcelProperty("狀態")
	private String status;

	@ExcelProperty("推薦人ID")
	private Long recommandUserId;

	@ExcelProperty("錢包餘額")
	private BigDecimal money;

    @ExcelProperty(value = "註冊時間", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
    private Long createTime;

}
