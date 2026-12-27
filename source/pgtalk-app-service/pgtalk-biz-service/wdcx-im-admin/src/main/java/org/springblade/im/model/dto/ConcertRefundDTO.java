package org.springblade.im.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springblade.im.activity.entity.ConcertRefundRule;

import java.io.Serializable;
import java.util.List;

/**
 * 退票規則
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class ConcertRefundDTO implements Serializable {

	@ApiModelProperty(value = "活動ID")
	private Long activityId;

	@ApiModelProperty(value = "退票說明")
	private String refundDesc;

	@ApiModelProperty(value = "退票規則")
	private List<ConcertRefundRule> ConcertRefundRuleList;
}
