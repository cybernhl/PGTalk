package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 声聊记录
 *
 * @author Tyd
 * @date 2021/05/20 10:43
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class VoiceChatRecordExcelVo implements Serializable {

	@ExcelProperty("ID")
	private Long id;

	@ExcelProperty("用戶ID")
	private Long userId;

	@ExcelProperty("用户昵称")
	private String nickName;

	@ExcelProperty("播主ID")
	private Long voiceUserId;

	@ExcelProperty("播主暱稱")
	private String voiceNickName;

	@ExcelProperty("聲聊類型")
	private String chatType;

	@ExcelProperty("語音時長/視訊時長/聊天數")
	private String detail;

	@ExcelProperty("單價")
	private BigDecimal price;

	@ExcelProperty("消費鑽石")
	private BigDecimal consumptionMoney;

	@ExcelProperty(value = "開始時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;

	@ExcelProperty(value = "結束時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime endTime;

}
