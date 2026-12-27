package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class LiveMessageInfoVO implements Serializable {

	@ApiModelProperty("用戶ID")
	private Long userId;

	@ApiModelProperty("暱稱")
	private String nickName;

	@ApiModelProperty("頭像")
	private String avatar;

	@ApiModelProperty("消息內容")
	private String content;

	@ApiModelProperty("發送時間")
	private Long sendTime;
}
