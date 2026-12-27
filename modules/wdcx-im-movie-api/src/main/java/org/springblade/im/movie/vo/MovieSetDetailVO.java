package org.springblade.im.movie.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 電影選集詳情
 *
 * @author Tyd
 * @date 2022/01/11 9:32
 */
@Data
public class MovieSetDetailVO implements Serializable {

	@ApiModelProperty(value = "選集Id")
	private Long id;

	@ApiModelProperty(value = "影片Id")
	private Long movieId;

	@ApiModelProperty(value = "選集標題")
	private String movieSetTitle;

	@ApiModelProperty(value = "選集封面")
	private String movieSetCover;

	@ApiModelProperty(value = "时长（单位：秒）")
	private Integer duration;

	@ApiModelProperty(value = "價格設定")
	private BigDecimal movieSetPrice;

	@ApiModelProperty(value = "影片來源 0 上傳影片 1 youtube")
	private Integer movieSource;

	@ApiModelProperty(value = "選集影片")
	private String movieSetUrl;

	@ApiModelProperty(value = "是否需要付費 0 否 1 是")
	private Integer isPay;

	@ApiModelProperty(value = "購買記錄Id")
	private Long buyRecordId;

	@ApiModelProperty(value = "集數")
	private Integer episodeNumber;

	@ApiModelProperty(value = "是否點讚 0 否 1 是")
	private Integer praise;

	@ApiModelProperty(value = "點讚數量")
	private Integer praiseNum;

	@ApiModelProperty(value = "評論數量")
	private Integer commentNum;

	@ApiModelProperty(value = "分享數量")
	private Integer shareNum;

}
