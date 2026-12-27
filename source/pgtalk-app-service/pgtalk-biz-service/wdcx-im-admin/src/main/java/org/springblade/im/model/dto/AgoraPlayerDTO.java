package org.springblade.im.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 声网播放器
 *
 * @author Tyd
 * @date 2021/04/07 19:32
 */
@NoArgsConstructor
@Data
public class AgoraPlayerDTO {

	/**
	 * player : {"streamUrl":"https://fubishi.oss-ap-southeast-1.aliyuncs.com/pgtalkcs/19f4443ead5249398d13d75c5c0c1fec.mp4","channelName":"10000011","token":"0060531a2f66e92499e8ef6aa71fd934623IAD76ozYJ1vOZJqD7icem9PWIUSyXcfC7vH1L5ZKIO25QUqMvmIbomuOIgB/CVAiGstuYAQAAQAAAAAAAgAAAAAAAwAAAAAABAAAAAAA","uid":21500,"idleTimeout":600,"playTs":0}
	 */
	@ApiModelProperty("播放器")
	private Player player;

	@NoArgsConstructor
	@Data
	public static class Player implements Serializable {
		/**
		 * streamUrl : https://fubishi.oss-ap-southeast-1.aliyuncs.com/pgtalkcs/19f4443ead5249398d13d75c5c0c1fec.mp4
		 * channelName : 10000011
		 * token : 0060531a2f66e92499e8ef6aa71fd934623IAD76ozYJ1vOZJqD7icem9PWIUSyXcfC7vH1L5ZKIO25QUqMvmIbomuOIgB/CVAiGstuYAQAAQAAAAAAAgAAAAAAAwAAAAAABAAAAAAA
		 * uid : 21500
		 * idleTimeout : 600
		 * playTs : 0
		 */
		@ApiModelProperty("播放地址")
		private String streamUrl;
		@ApiModelProperty("频道")
		private String channelName;
		@ApiModelProperty(value = "凭证", hidden = true)
		private String token;
		@ApiModelProperty(value = "用户id", hidden = true)
		private int uid;
		@ApiModelProperty(value = "空闲时间", hidden = true)
		private int idleTimeout = 600;
		@ApiModelProperty(value = "播放时间", hidden = true)
		private int playTs = 0;
	}
}
