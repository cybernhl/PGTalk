package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 演唱會活動列表
 *
 * @author Tyd
 * @date 2022/02/09 11:05
 */
@Data
public class ConcertActivityListVO implements Serializable {

	@ApiModelProperty(value = "活動ID")
	private Long id;

	@ApiModelProperty(value = "活動名")
	private String name;

	@ApiModelProperty(value = "封面")
	private String cover;

	@ApiModelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer type;
}
