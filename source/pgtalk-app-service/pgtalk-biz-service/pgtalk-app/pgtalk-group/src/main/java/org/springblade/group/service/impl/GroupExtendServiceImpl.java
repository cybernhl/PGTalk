package org.springblade.group.service.impl;

import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.group.config.GroupConfig;
import org.springblade.group.service.GroupExtendService;
import org.springblade.group.utils.MessageFactory;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 群组扩展
 *
 * @author Tyd
 * @date 2022/09/06 15:49
 */
@Service
public class GroupExtendServiceImpl implements GroupExtendService {

	@Autowired
	private GroupConfig groupConfig;

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private MessageFactory factory;

	@Override
	public void sendApplyUserJoinGroupSuccessNotice(ImUser user, long groupId, long adminId, String groupName) {
		if (!groupConfig.isSendApplyUserJoinGroupSuccessNotice()) {
			return;
		}
		// 通知申请者
		ImMessage joinSuccessMsg = factory.joinGroupSuccessNotice(user, groupId, adminId, groupName);
		producerManger.sendForwardAndStoreMsg(joinSuccessMsg, user.getId());
	}
}
