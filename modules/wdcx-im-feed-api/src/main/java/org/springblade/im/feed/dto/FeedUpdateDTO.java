package org.springblade.im.feed.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 修改life貼文
 *
 *
 */
@ApiModel
@Data
@Accessors(chain = true)
public class FeedUpdateDTO {
	@ApiModelProperty(value = "life貼文id")
	private Long feedId;
	@ApiModelProperty(value = "图片集")
	private String feedImgs;
	@ApiModelProperty(value = "文本内容")
	private String feedText;
	@ApiModelProperty(value = "经度")
	private String lat;
	@ApiModelProperty(value = "纬度")
	private String lng;
	@ApiModelProperty(value = "地点")
	private String address;
	@ApiModelProperty(value = "提醒用户")
	private String at;
	@ApiModelProperty(value = "视频")
	private String feedVideo;
	@ApiModelProperty(value = "扩展字段")
	private String ext;
	@ApiModelProperty(value = "縮略圖")
	private String thumbnail;
}
