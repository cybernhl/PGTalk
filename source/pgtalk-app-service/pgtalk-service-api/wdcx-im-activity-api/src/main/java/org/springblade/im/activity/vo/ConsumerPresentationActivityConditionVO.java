package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;

/**
 * 消费贈送活动条件视图实体类
 *
 * @author BladeX
 * @since 2020-12-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "ConsumerPresentationActivityConditionVO", description = "消费优惠活动条件")
public class ConsumerPresentationActivityConditionVO extends ConsumerPresentationActivityCondition {
	private static final long serialVersionUID = 1L;
}
