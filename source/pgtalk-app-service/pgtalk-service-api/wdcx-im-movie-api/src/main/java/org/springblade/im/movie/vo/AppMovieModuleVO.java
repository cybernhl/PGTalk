package org.springblade.im.movie.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * ModuleVO
 *
 * @author Tyd
 * @date 2021/12/20 14:53
 */
@Data
public class AppMovieModuleVO implements Serializable {

	/**
	 * 標題
	 */
	@ApiModelProperty(value = "標題")
	private String title;
	/**
	 * 副標題
	 */
	@ApiModelProperty(value = "副標題")
	private String subTitle;
	/**
	 * 主圖
	 */
	@ApiModelProperty(value = "主圖")
	private String mainCover;
	/**
	 * 次圖
	 */
	@ApiModelProperty(value = "次圖")
	private String secondaryCover;
	/**
	 * 關聯ID
	 */
	@ApiModelProperty(value = "關聯ID")
	private String associateId;
	/**
	 * 是否付费
	 */
	@ApiModelProperty(value = "是否付费")
	private Integer isPay;

}
