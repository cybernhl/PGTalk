package org.springblade.movie.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 評論
 *
 * @author Tyd
 * @date 2022-10-27 14:10
 */
@Data
public class CommentDTO implements Serializable {

	/**
	 * 影片ID
	 */
	@ApiModelProperty(value = "影片ID")
	private Long movieId;
	/**
	 * 影片選集ID
	 */
	@ApiModelProperty(value = "影片選集ID")
	private Long movieSetId;
	/**
	 * 父評論ID
	 */
	@ApiModelProperty(value = "父評論ID")
	private Long rootCommentId;
	/**
	 * 評論內容
	 */
	@ApiModelProperty(value = "評論內容")
	private String content;
	/**
	 * 回復用戶ID
	 */
	@ApiModelProperty(value = "回復用戶ID")
	private Long replyUserId;
}
