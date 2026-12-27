package org.springblade.group.service;

import org.springblade.im.user.entity.ImUser;

public interface GroupExtendService {
	/**
	 * 发送申请人加群成功通知
	 *
	 * @param user
	 * @param groupId
	 * @param adminId
	 * @param groupName
	 */
	void sendApplyUserJoinGroupSuccessNotice(ImUser user, long groupId, long adminId, String groupName);
}
