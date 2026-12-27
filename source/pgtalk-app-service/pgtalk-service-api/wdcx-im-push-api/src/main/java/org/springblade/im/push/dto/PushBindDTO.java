package org.springblade.im.push.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 推送绑定
 *
 * @author Tyd
 * @date 2021/04/29 16:45
 */
@Data
@Accessors(chain = true)
public class PushBindDTO implements Serializable {
	@ApiModelProperty("用户ID")
	private Long userId;
	@ApiModelProperty("推送token")
	private String pushToken;
	@ApiModelProperty("其他token")
	private String otherToken;
	@ApiModelProperty("设备 0 ios 1 android 谷歌 2 android 极光")
	private Integer device;
	@ApiModelProperty("推送类型 0 极光 1 谷歌 2 airship 3 阿里云")
	private Integer pushType;
}
