package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.activity.vo.ConcertScheduleInfoVO;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 演唱會活動詳情
 *
 * @author Tyd
 * @date 2022/02/09 11:19
 */
@Data
public class ConcertActivityDetailVO implements Serializable {

	@ApiModelProperty(value = "活動ID")
	private Long id;

	@ApiModelProperty(value = "活動名")
	private String name;

	@ApiModelProperty(value = "banner位")
	private String banner;

	@ApiModelProperty(value = "活動地址")
	private String address;

	@ApiModelProperty(value = "活動介紹")
	private String introduce;

	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;

	@ApiModelProperty(value = "活動日期")
	private LocalDate activityDate;

	@ApiModelProperty(value = "開始時間")
	private String beginTime;

	@ApiModelProperty(value = "結束時間")
	private String endTime;

	@ApiModelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer type;

	@ApiModelProperty(value = "支付狀態 -1 沒有訂單 0 待支付 1 支付成功")
	private Integer payStatus;

//	@ApiModelProperty(value = "未支付信息")
//	private ConcertPlaceOrderResultVO concertPlaceOrderResultVO;

	@ApiModelProperty(value = "演唱會場次")
	private List<ConcertScheduleInfoVO> concertSchedules;
}
