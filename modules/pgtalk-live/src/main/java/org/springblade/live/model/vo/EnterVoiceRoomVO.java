package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.mq.entity.ImMessage;

import java.util.List;

/**
 * @author Tyd
 * @date 2021/05/19 15:03
 */
@Data
public class EnterVoiceRoomVO {

	@ApiModelProperty("主播Id")
	private long voiceUserId;
	@ApiModelProperty("主播状态")
	private long userStatus;
	@ApiModelProperty("我的状态")
	private long myStatus;
	@ApiModelProperty("主播介绍，消息列表")
	private List<ImMessage> list;
	@ApiModelProperty("是否置顶1：已置顶 0 未置顶")
	private Long topTime;
	@ApiModelProperty("是否拉黑 1 拉黑 0 未拉黑")
	private Integer isBlack;
	@ApiModelProperty("是否开启声聊")
	private Integer openVoiceChat;
	@ApiModelProperty("状态")
	private Integer chatStatus;
}
