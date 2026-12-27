package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;

import java.util.List;

/**
 * 消费贈送活动视图实体类
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "ConsumerPresentationActivityVO", description = "消费贈送活动")
public class ConsumerPresentationActivityVO extends ConsumerPresentationActivity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("參與人數")
	private Integer participate;

	@ApiModelProperty("贈送PGP總數")
	private Integer pgpTotal;

	@ApiModelProperty("贈送PT總數")
	private Integer ptTotal;

	@ApiModelProperty("消費贈送活動")
	private List<ConsumerPresentationActivityCondition> consumerPresentationList;
}
