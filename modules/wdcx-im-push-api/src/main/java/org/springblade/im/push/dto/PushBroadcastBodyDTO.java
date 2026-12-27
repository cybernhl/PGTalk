package org.springblade.im.push.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 推送广播
 *
 * @author Tyd
 * @date 2021/04/29 16:50
 */
@Data
public class PushBroadcastBodyDTO implements Serializable {
	@ApiModelProperty("标题")
	private String title;
	@ApiModelProperty("内容")
	private String body;
}
