package org.springblade.im.movie.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/10/22 20:09
 */
@Data
public class MovieWatchTimeDTO {

	@ApiModelProperty(value = "影片選集Id")
	private Long movieSetId;

	@ApiModelProperty(value = "影片選集觀看時間")
	private String watchTime;
}
