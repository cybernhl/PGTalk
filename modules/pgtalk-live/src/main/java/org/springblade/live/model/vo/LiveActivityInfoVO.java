package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.im.live.entity.LiveActivity;
import org.springblade.im.live.vo.LiveActivityRoomDetail;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * 直播活動
 *
 * @author Tyd
 * @date 2022-12-19 14:21
 */
@Data
@Accessors(chain = true)
public class LiveActivityInfoVO implements Serializable {

    @ApiModelProperty(value = "活動ID")
    private Long activityId;

    @ApiModelProperty(value = "標題")
    private String title;

    @ApiModelProperty(value = "榜單禮物廣告圖")
    private String giftBanner;

    @ApiModelProperty(value = "禮物")
    private List<LiveActivityGiftInfoVO> gifts;

    public static LiveActivityInfoVO of(LiveActivity liveActivity) {
        LiveActivityInfoVO liveActivityInfoVO = new LiveActivityInfoVO();
        liveActivityInfoVO.setActivityId(liveActivity.getId());
        liveActivityInfoVO.setTitle(liveActivity.getTitle());
        liveActivityInfoVO.setGiftBanner(Optional.ofNullable(liveActivity.getLiveRoomDetail()).map(LiveActivityRoomDetail::getGiftBanner).orElse(""));
        return liveActivityInfoVO;
    }
}
