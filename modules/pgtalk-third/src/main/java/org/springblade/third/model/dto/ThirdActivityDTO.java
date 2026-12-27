package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 第三方活动记录
 *
 * @author Tyd
 * @date 2020/08/13 14:22
 */
@Data
public class ThirdActivityDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("中奖记录")
    private List<Prize> prizes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Prize {

        @ApiModelProperty("奖品类型")
        private Integer prize;

        @ApiModelProperty("数量")
        private BigDecimal amount;
    }

}
