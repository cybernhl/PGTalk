package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Tyd
 * @date 2021/05/11 16:28
 */
@Data
public class ChatAwardDTO implements Serializable {

	@ApiModelProperty("好友ID")
	private Long friendId;

	@ApiModelProperty("读取时间")
	private Long readTime;

	@ApiModelProperty("消息id")
	private String msgId;
}
