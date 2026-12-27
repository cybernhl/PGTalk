package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/05/19 10:12
 */
@Data
public class VoiceChatSubscribeCountVO {

	@ApiModelProperty(value = "我的粉丝数量")
	private int fansCount;
	@ApiModelProperty(value = "我追踪的主播数量")
	private int subscribeCount;

}
