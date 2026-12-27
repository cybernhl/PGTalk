package org.springblade.common.cache.friend.model;

import lombok.Data;

/**
 * @author Tyd
 * @date 2020/08/07 20:03
 */
@Data
public class FriendInfo {
	private int isBlack = 0;
	private int receiveTip = 1;
	private String remark;
	private String nickName;
}
