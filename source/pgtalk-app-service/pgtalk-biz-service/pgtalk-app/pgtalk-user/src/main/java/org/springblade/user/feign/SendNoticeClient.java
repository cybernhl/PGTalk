package org.springblade.user.feign;

import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.ISendNoticeClient;
import org.springblade.user.service.UserService;
import org.springblade.user.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/05/10 16:07
 */
@ApiIgnore()
@RestController
public class SendNoticeClient implements ISendNoticeClient {

	@Autowired
	private UserService userService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;


	@Override
	public void sendTalkMoneyNotification(Long userId, Integer type, BigDecimal amount) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.talkMoneyAwardNotice(user, type, amount);
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}
}
