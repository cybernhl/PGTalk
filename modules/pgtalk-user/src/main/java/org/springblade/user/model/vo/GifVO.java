package org.springblade.user.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/09/01 17:58
 */
@Data
@ApiModel("缩略图")
public class GifVO {

	@ApiModelProperty(value = "缩略图URL")
	private String imageUrl;

	@ApiModelProperty(value = "标签")
	private String tag;

}
