/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.movie.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 影片视图实体类
 *
 * @author BladeX
 * @since 2021-10-21
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "MovieDetailVO对象", description = "影片")
public class MovieDetailVO implements Serializable {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "影片ID")
	private Long id;

	@ApiModelProperty(value = "影片名稱")
	private String movieName;

	@ApiModelProperty(value = "影片封面")
	private String movieCover;

	@ApiModelProperty(value = "时长(单位：秒)")
	private Integer duration;

	@ApiModelProperty(value = "是否付费")
	private Integer isPay;

	@ApiModelProperty(value = "影片主打封面")
	private String movieGoodCover;

	@ApiModelProperty(value = "影片分類(一級分類)", example = "1")
	private String movieCategory;

	@ApiModelProperty(value = "影片類型(二級分類)", example = "1,2,5")
	private String movieType;

	@ApiModelProperty(value = "影片介紹")
	private String movieIntroduce;

	@ApiModelProperty(value = "價格")
	private BigDecimal price;

	@ApiModelProperty(value = "影片选集列表")
	private List<MovieSetDetailVO> movieSetList;

	@ApiModelProperty(value = "狀態 0 下架 1 上架")
	private Integer status;

}
