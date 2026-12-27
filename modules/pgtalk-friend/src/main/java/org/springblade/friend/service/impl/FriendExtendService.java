package org.springblade.friend.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.friend.config.FriendConfig;
import org.springblade.friend.utils.MessageFactory;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FriendExtendService {

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private MessageFactory msgFactory;

	@Autowired
	private FriendConfig friendConfig;

	@Async
	public void addFriendAfter(ImUser user, ImUser destUser) {
		try {
			// 等待1秒后推送,防止App未处理完成
			Thread.sleep(1000L);

			Long userId = user.getId();
			Long destId = destUser.getId();

			ImMessage msg1 = msgFactory.acceptFriendSuccessNotice(userId, destId, user);
			producerManger.sendForwardAndStoreMsg(msg1, destId);

			if (friendConfig.isOpenNewFriendApplyPassNotice()) {
				ImMessage msg2 = msgFactory.addFriendSuccessNotice(destId, userId, destUser);
				producerManger.sendForwardAndStoreMsg(msg2, userId);
			}

		} catch (Exception e) {
			log.error("发送加好友消息失败:{}", e.getMessage(), e);
		}
	}
}
