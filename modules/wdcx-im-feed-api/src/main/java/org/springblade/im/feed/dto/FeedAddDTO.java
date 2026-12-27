package org.springblade.im.feed.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 添加朋友圈
 *
 * @author Tyd
 */
@ApiModel
@Data
@Accessors(chain = true)
public class FeedAddDTO {
	@ApiModelProperty(value = "用户id")
	private Long userId;
	@ApiModelProperty(value = "是否发奖", hidden = true)
	private Boolean reward;
	@ApiModelProperty(value = "图片集")
	private String images;
	@ApiModelProperty(value = "文本内容")
	private String text;
	@ApiModelProperty(value = "经度")
	private String lat;
	@ApiModelProperty(value = "纬度")
	private String lng;
	@ApiModelProperty(value = "地点")
	private String address;
	@ApiModelProperty(value = "0 好友可看 1 私密 2 部分人可看 3 部分人不可看 4 全网公开", example = "0")
	private int priv;
	@ApiModelProperty(value = "提醒用户")
	private String at;
	@ApiModelProperty(value = "可看用户")
	private String uids;
	@ApiModelProperty(value = "视频")
	private String video;
	@ApiModelProperty(value = "扩展字段")
	private String ext;
	@ApiModelProperty(value = "縮略圖")
	private String thumbnail;
}
