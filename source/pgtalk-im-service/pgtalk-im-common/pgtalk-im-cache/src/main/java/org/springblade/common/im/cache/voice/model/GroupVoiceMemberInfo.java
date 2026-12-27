package org.springblade.common.im.cache.voice.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Tyd
 * @date 2020/08/07 20:03
 */
@Data
public class GroupVoiceMemberInfo implements Serializable {

	@ApiModelProperty("群組成員")
	private Long userId;
	@ApiModelProperty("角色 0 發起人 1 普通成員")
	private Integer roleType;
	@ApiModelProperty("是否禁言 0 否 1 是")
	private Integer mute;
	@ApiModelProperty("加入通話時間")
	private Long joinTime;
	@ApiModelProperty("是否加入通話 0 否 1 是")
	private Integer joinCall;

	public GroupVoiceMemberInfo(Long userId, Integer roleType, Integer joinCall) {
		this.userId = userId;
		this.mute = 0;
		this.roleType = roleType;
		this.joinCall = joinCall;
		this.joinTime = System.currentTimeMillis();
	}
}
