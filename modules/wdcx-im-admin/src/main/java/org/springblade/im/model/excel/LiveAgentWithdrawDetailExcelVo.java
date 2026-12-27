package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 代理商钻石提现
 *
 * @author Tyd
 * @date 2021/06/25 15:20
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveAgentWithdrawDetailExcelVo implements Serializable {

	@ExcelProperty("主播ID")
	private Long userId;

	@ExcelProperty("主播暱稱")
	private String nickName;

	@ExcelProperty("結賬時間")
	private String withdrawScope;

	@ExcelProperty("收益(鑽石)")
	private BigDecimal total;

}
