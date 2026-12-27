package org.springblade.user.feign;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IUserBankCardClient;
import org.springblade.user.service.UserService;
import org.springblade.user.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author Tyd
 * @date 2021/04/28 11:05
 */
@Slf4j
@ApiIgnore()
@RestController
public class UserBankCardClient implements IUserBankCardClient {

	@Autowired
	private UserService userService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;

	@Override
	public void sendUserBankCardNotice(Long userId, Integer status, Integer messageType, String failureReason) {
		log.info("实名认证->用户ID:{},状态:{},消息类型:{}，失败原因:{}", userId, status, messageType, failureReason);
		Long robotId = IMConstants.ROBOT_ID;
		ImUser robot = PGTalkUserCache.getImUser(robotId);
		ImMessage msg = msgFactory.realAuthNotice(robot, userId, status, failureReason, messageType);
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}
}
