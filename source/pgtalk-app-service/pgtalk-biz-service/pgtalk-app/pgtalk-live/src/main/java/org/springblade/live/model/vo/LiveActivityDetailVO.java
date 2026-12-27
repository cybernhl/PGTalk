package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.live.entity.LiveActivity;
import org.springblade.im.live.vo.LiveActivityPageDetail;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 直播活動詳情
 *
 * @author Tyd
 * @date 2022-12-19 11:30
 */
@Data
public class LiveActivityDetailVO implements Serializable {

    @ApiModelProperty(value = "活動ID")
    private Long activityId;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "活動開始時間")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "活動結束時間")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "鑽石計數量詞")
    private String unitValue;

    @ApiModelProperty(value = "倒計時")
    private Long countdown;

	@ApiModelProperty(value = "活動狀態 0 未開始 1 活動中 2 已結束")
	private Integer activityStatus;

    @ApiModelProperty(value = "活動頁面詳情")
    private LiveActivityPageDetail activityPageDetail;


    public static LiveActivityDetailVO of(LiveActivity liveActivity, LocalDateTime now) {
        LiveActivityDetailVO liveActivityDetailVO = new LiveActivityDetailVO();
        liveActivityDetailVO.setActivityId(liveActivity.getId());
        liveActivityDetailVO.setTitle(liveActivity.getTitle());
        liveActivityDetailVO.setStartTime(liveActivity.getStartTime());
        liveActivityDetailVO.setEndTime(liveActivity.getEndTime());
        liveActivityDetailVO.setUnitValue(liveActivity.getUnitValue());
		if (liveActivity.getStartTime().isAfter(now)) {
			liveActivityDetailVO.setActivityStatus(0);
		} else if (liveActivity.getEndTime().isBefore(now)) {
			liveActivityDetailVO.setActivityStatus(2);
		} else {
			liveActivityDetailVO.setActivityStatus(1);
		}
        long finishTime = Duration.between(now, liveActivity.getEndTime()).toMillis();
        liveActivityDetailVO.setCountdown(finishTime > 0 ? finishTime : 0);
        liveActivityDetailVO.setActivityPageDetail(liveActivity.getActivityPageDetail());
        return liveActivityDetailVO;
    }
}
