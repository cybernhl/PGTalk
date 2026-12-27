package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.ConsumerPresentationRecord;

/**
 * 消费贈送活动記錄视图 实体类
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "ConsumerPresentationRecordVO", description = "消费贈送活动記錄")
public class ConsumerPresentationRecordVO extends ConsumerPresentationRecord {
	private static final long serialVersionUID = 1L;
}
