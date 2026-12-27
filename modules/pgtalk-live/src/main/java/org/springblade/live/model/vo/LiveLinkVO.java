package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 直播鏈接
 *
 * @author Tyd
 * @date 2022/03/07 11:45
 */
@Data
@Accessors(chain = true)
public class LiveLinkVO implements Serializable {

	@ApiModelProperty(value = "是否启用LiveLink")
	private Boolean enableLiveLink;

	@ApiModelProperty(value = "主播ID")
	private Long anchorId;

	@ApiModelProperty(value = "標題")
	private String title;

	@ApiModelProperty(value = "封面")
	private String cover;

	@ApiModelProperty(value = "鏈接")
	private String link;

}
