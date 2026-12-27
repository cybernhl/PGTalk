package org.springblade.finance.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 消费折扣
 *
 * @author Tyd
 * @date 2020/12/09 17:54
 */
@Data
public class ComplaintDiscountVO implements Serializable {
    @ApiModelProperty("优惠类型 0 满减优惠 1 折扣优惠")
    private Integer discountType;
    @ApiModelProperty("消费额度")
    private String complaintLimit;
    @ApiModelProperty("优惠金额")
    private String discount;
    @ApiModelProperty("是否满足折扣")
    private Boolean checkCondition;
}
