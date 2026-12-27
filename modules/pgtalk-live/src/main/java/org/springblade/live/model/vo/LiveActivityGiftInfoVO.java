package org.springblade.live.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;
import org.springblade.im.live.entity.LiveActivityGift;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 直播活動禮物
 *
 * @author Tyd
 * @date 2022-12-19 14:21
 */
@Data
public class LiveActivityGiftInfoVO implements Serializable {

    @ApiModelProperty(value = "禮物ID")
    private Long giftId;

    @ApiModelProperty(value = "活動ID")
    private Long activityId;

    @ApiModelProperty(value = "礼物名称")
    private String name;

    @ApiModelProperty(value = "价值")
    @JsonSerialize(using = BigDecimalToStringSerialize.class)
    private BigDecimal price;

    @ApiModelProperty(value = "礼物图标")
    private String icon;

    @ApiModelProperty(value = "禮物類型 0 普通禮物 1 隨機禮物")
    private Integer giftType;

    public static LiveActivityGiftInfoVO of(LiveActivityGift liveActivityGift) {
        LiveActivityGiftInfoVO liveActivityGiftInfoVO = new LiveActivityGiftInfoVO();
        liveActivityGiftInfoVO.setGiftId(liveActivityGift.getId());
        liveActivityGiftInfoVO.setName(liveActivityGift.getName());
        liveActivityGiftInfoVO.setPrice(liveActivityGift.getPrice());
        liveActivityGiftInfoVO.setIcon(liveActivityGift.getIcon());
        liveActivityGiftInfoVO.setGiftType(liveActivityGift.getGiftType());
        return liveActivityGiftInfoVO;
    }
}
