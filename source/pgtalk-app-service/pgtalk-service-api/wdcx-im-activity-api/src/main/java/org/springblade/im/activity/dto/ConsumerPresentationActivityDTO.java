package org.springblade.im.activity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;

import java.util.Date;
import java.util.List;


/**
 * 消費滿贈活动数据传输对象实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ConsumerPresentationActivityDTO extends ConsumerPresentationActivity {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("搜索开始时间")
	private Date searchStartTime;

	@ApiModelProperty("消費贈送活動")
	private List<ConsumerPresentationActivityCondition> consumerPresentationList;
}
