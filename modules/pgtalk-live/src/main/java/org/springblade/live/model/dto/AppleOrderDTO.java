package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 苹果订单
 *
 * @author Tyd
 * @date 2020/6/9 17:09
 */
@Data
public class AppleOrderDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("商品ID")
    private String productId;
}
