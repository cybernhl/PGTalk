package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 购买抽奖次数实体
 *
 * @author Tyd
 * @date 2020/6/2 14:46
 */
@Data
public class BuyLotteryCountDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("活动ID")
    private Long activityID;

    @ApiModelProperty("支付密码")
    private String password;
}
