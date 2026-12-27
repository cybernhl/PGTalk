package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.live.entity.LiveActivityAdvert;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 直播活動廣告
 *
 * @author Tyd
 * @date 2022-12-19 10:34
 */
@Data
public class LiveActivityAdvertInfoVO implements Serializable {

    @ApiModelProperty(value = "廣告ID")
    private Long advertId;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "封面")
    private String cover;

    @ApiModelProperty(value = "跳轉类型 0 直播活動 1 外鏈")
    private Integer jumpType;

    @ApiModelProperty(value = "活動类型")
    private String activityType;

    @ApiModelProperty(value = "外链", notes = "jumpType為0此字段為活動ID,jumpType為1此字段為跳轉外鏈")
    private String outerLink;

    @ApiModelProperty(value = "倒計時(毫秒)")
    private Long countdown;

    @ApiModelProperty(value = "是否携带token 0 否 1 是")
    private Integer carryToken;

    @ApiModelProperty(value = "活動狀態 0 未開始 1 活動中 2 已結束")
    private Integer activityStatus;

    public static LiveActivityAdvertInfoVO of(LiveActivityAdvert liveActivityAdvert, LocalDateTime now) {
        LiveActivityAdvertInfoVO liveActivityAdvertInfoVO = new LiveActivityAdvertInfoVO();
        liveActivityAdvertInfoVO.setAdvertId(liveActivityAdvert.getId());
        liveActivityAdvertInfoVO.setTitle(liveActivityAdvert.getTitle());
        liveActivityAdvertInfoVO.setCover(liveActivityAdvert.getCover());
        liveActivityAdvertInfoVO.setJumpType(liveActivityAdvert.getJumpType());
        liveActivityAdvertInfoVO.setActivityType(liveActivityAdvert.getActivityType());
        liveActivityAdvertInfoVO.setOuterLink(liveActivityAdvert.getOuterLink());
        liveActivityAdvertInfoVO.setCarryToken(liveActivityAdvert.getCarryToken());
        if (liveActivityAdvert.getStartTime().isAfter(now)) {
            liveActivityAdvertInfoVO.setActivityStatus(0);
        } else if (liveActivityAdvert.getEndTime().isBefore(now)) {
            liveActivityAdvertInfoVO.setActivityStatus(2);
        } else {
            liveActivityAdvertInfoVO.setActivityStatus(1);
        }
        long finishTime = Duration.between(now, liveActivityAdvert.getEndTime()).toMillis();
        liveActivityAdvertInfoVO.setCountdown(finishTime > 0 ? finishTime : 0);
        return liveActivityAdvertInfoVO;
    }
}
