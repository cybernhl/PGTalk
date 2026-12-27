package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.live.entity.LiveActivity;
import org.springblade.im.live.vo.LiveActivityRoomDetail;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 直播活動
 *
 * @author Tyd
 * @date 2022-12-19 14:21
 */
@Data
public class LiveActivityFloatInfoVO implements Serializable {

    @ApiModelProperty(value = "活動ID")
    private Long activityId;

    @ApiModelProperty(value = "標題")
    private String title;

    @ApiModelProperty(value = "活動圖標")
    private String activityIcon;

    @ApiModelProperty(value = "倒計時")
    private Long countdown;

    public static LiveActivityFloatInfoVO of(LiveActivity liveActivity, LocalDateTime now) {
        LiveActivityFloatInfoVO liveActivityFloatInfoVO = new LiveActivityFloatInfoVO();
        liveActivityFloatInfoVO.setActivityId(liveActivity.getId());
        liveActivityFloatInfoVO.setTitle(liveActivity.getTitle());
        liveActivityFloatInfoVO.setActivityIcon(Optional.ofNullable(liveActivity.getLiveRoomDetail()).map(LiveActivityRoomDetail::getActivityIcon).orElse(""));
        liveActivityFloatInfoVO.setCountdown(Duration.between(now, liveActivity.getEndTime()).toMillis());
        return liveActivityFloatInfoVO;
    }
}
