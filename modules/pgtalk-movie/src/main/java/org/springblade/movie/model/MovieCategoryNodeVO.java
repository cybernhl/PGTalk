package org.springblade.movie.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 影片分類節點VO
 *
 * @author Tyd
 * @date 2022/03/08 14:24
 */
@Data
public class MovieCategoryNodeVO {

	@ApiModelProperty(value = "分類表ID")
	private Long id;

	@ApiModelProperty(value = "父ID")
	private Long pid;

	@ApiModelProperty(value = "分類名稱")
	private String cateName;

	@ApiModelProperty(value = "圖標")
	private String pic;

	@ApiModelProperty(value = "子節點")
	private List<MovieCategoryNodeVO> childList = new ArrayList<>();
}
