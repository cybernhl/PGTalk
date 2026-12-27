package org.springblade.im.movie.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author Tyd
 * @date 2021/10/26 9:48
 */
@Data
@Accessors(chain = true)
public class MovieTypeVO {
	@ApiModelProperty(value = "值")
	private String value;
	@ApiModelProperty(value = "顯示值")
	private String name;
}
