package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播活動房間詳情
 *
 * @author Tyd
 * @date 2022-12-19 11:21
 */
@Data
public class LiveActivityRoomDetail implements Serializable {

    /**
     * 活動圖標
     */
    @ApiModelProperty(value = "活動圖標")
    private String activityIcon;
    /**
     * 榜單禮物廣告圖
     */
    @ApiModelProperty(value = "榜單禮物廣告圖")
    private String giftBanner;
}
