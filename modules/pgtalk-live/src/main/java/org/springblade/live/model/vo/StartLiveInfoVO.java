package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 開播信息
 *
 * @author Tyd
 * @date 2022/04/29 14:41
 */
@Data
@Accessors(chain = true)
public class StartLiveInfoVO implements Serializable {

	@ApiModelProperty("RTC憑證")
	private String rtcToken;

	@ApiModelProperty("RTM憑證")
	private String rtmToken;

	@ApiModelProperty("直播記錄ID")
	private Long liveRecordId;

	@ApiModelProperty("開播時間")
	private String openLiveTime;

	@ApiModelProperty("小幫手上限")
	private Integer helperLimit;
}
