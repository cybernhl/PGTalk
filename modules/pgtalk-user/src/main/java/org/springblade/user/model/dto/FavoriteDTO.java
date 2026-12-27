package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/07/19 17:05
 */
@Data
@ApiModel(value = "添加收藏")
public class FavoriteDTO {

	@ApiModelProperty(value = "类别")
	int category;
	@ApiModelProperty(value = "内容")
	String content;
	@ApiModelProperty(value = "fromId")
	long fromId;
	@ApiModelProperty(value = "from昵称")
	String fromName;
	@ApiModelProperty(value = "from头像")
	String fromHeadUrl;
}
