package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 声聊主播
 *
 * @author Tyd
 * @date 2021-05-20 9:45
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class VoiceChatUserAgentExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "用戶ID")
	private Long userId;

	@ExcelProperty("用戶暱稱")
	private String nickName;

	@ExcelProperty("平台佣金")
	private BigDecimal platformCommission;

	@ExcelProperty(value = "加入时间", converter = DateStringConverter.class)
	private Date createTime;

	@ExcelProperty("追踪人数")
	private Integer fansUserCount;

	@ExcelProperty("官方推薦")
	private String isRecommend;

	@ExcelProperty("狀態")
	private String userStatus;
}
