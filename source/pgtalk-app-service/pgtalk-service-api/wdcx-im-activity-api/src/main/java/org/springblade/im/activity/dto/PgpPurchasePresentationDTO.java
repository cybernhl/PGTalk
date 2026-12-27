package org.springblade.im.activity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;

import java.util.Date;
import java.util.List;


/**
 * 購PGP滿贈活动数据传输对象实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "PgpPurchasePresentation對象", description = "Pgp活动")
public class PgpPurchasePresentationDTO extends PgpPurchasePresentation {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("搜索开始时间")
	private Date searchStartTime;

	@ApiModelProperty("搜索结束时间")
	private Date searchEndTime;

	@ApiModelProperty("購點滿贈")
	private List<PgpPurchasePresentationCondition> presentationConditionList;
}
