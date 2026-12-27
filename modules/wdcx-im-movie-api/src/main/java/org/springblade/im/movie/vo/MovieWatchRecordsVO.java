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
import lombok.EqualsAndHashCode;
import org.springblade.im.movie.entity.MovieWatchRecords;

import java.math.BigDecimal;

/**
 * 影片觀看記錄视图实体类
 *
 * @author BladeX
 * @since 2021-10-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "MovieWatchRecordsVO对象", description = "影片觀看記錄")
public class MovieWatchRecordsVO extends MovieWatchRecords {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "影片Id")
	private Long movieId;

	@ApiModelProperty(value = "價格 （大於0： 收費 ， 等於0： 免費）")
	private BigDecimal movieSetPrice;

	@ApiModelProperty(value = "選集標題")
	private String movieSetTitle;

	@ApiModelProperty(value = "選集封面")
	private String movieSetCover;

	@ApiModelProperty(value = "时长(单位：秒)")
	private Integer duration;

	@ApiModelProperty(value = "選集影片")
	private String movieSetUrl;

	@ApiModelProperty(value = "影片名稱")
	private String movieName;

	@ApiModelProperty(value = "影片封面")
	private String movieCover;

	@ApiModelProperty(value = "影片封面")
	private String movieIntroduce;
}
