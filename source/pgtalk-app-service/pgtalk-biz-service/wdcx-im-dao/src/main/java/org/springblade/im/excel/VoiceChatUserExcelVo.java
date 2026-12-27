package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 声聊主播
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class VoiceChatUserExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "用户ID")
	private Long userId;

	@ExcelProperty(value = "用戶暱稱")
	private String nickName;

	@ExcelProperty(value = "平臺佣金比例")
	private BigDecimal platformCommission;

	@ExcelProperty(value = "加入時間", converter = DateStringConverter.class)
	private Date createTime;

	@ExcelProperty(value = "追蹤人數")
	private Integer fansUserCount;

	@ExcelProperty(value = "代理商ID")
	private Long agentId;

	@ExcelProperty(value = "排序")
	private Integer sort;

	@ExcelProperty(value = "官方推薦")
	private Integer isRecommend;

	@ExcelProperty(value = "狀態")
	private Integer userStatus;

	@ExcelProperty(value = "修改時間", converter = DateStringConverter.class)
	private Date updateTime;

	@ExcelProperty(value = "修改人")
	private String operator;

}
