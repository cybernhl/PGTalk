package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 演唱會門票信息
 *
 * @author Tyd
 * @date 2022/02/09 14:06
 */
@Data
public class ConcertScheduleInfoVO implements Serializable {

	@ApiModelProperty(value = "場次ID")
	private Long scheduleId;

	@ApiModelProperty(value = "活動場次")
	private String schedule;

	@ApiModelProperty(value = "活動日期")
	private LocalDate activityDate;

	@ApiModelProperty(value = "開始時間")
	private String beginTime;

	@ApiModelProperty(value = "結束時間")
	private String endTime;

	@ApiModelProperty(value = "活動地點")
	private String address;

	@ApiModelProperty(value = "場位圖")
	private String seatImgs;

	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;

	@ApiModelProperty(value = "支付狀態 -1 沒有訂單 0 待支付 1 支付成功")
	private Integer payStatus;
}
