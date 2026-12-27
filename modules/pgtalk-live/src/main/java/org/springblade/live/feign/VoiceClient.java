package org.springblade.live.feign;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.live.dto.CreateVoiceChatUserDTO;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.ChatStatus;
import org.springblade.im.live.feign.IVoiceClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.common.mq.ProducerManger;
import org.springblade.live.service.VoiceChatUserService;
import org.springblade.live.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author Tyd
 * @date 2021/04/27 16:29
 */
@ApiIgnore()
@RestController
public class VoiceClient implements IVoiceClient {
	@Autowired
	private IAppUserClient userService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private VoiceChatUserService voiceChatUserService;

	@Override
	public void sendVoiceNotice(Long userId, Integer status, Integer messageType, String failureReason) {
		Long robotId = IMConstants.ROBOT_ID;
		ImUser robot = PGTalkUserCache.getImUser(robotId);
		ImMessage msg = msgFactory.voiceNotice(robot, userId, status, messageType,failureReason);
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}

	@Override
	public void createVoiceChatUser(CreateVoiceChatUserDTO createVoiceChatUserDTO) {
		voiceChatUserService.createVoiceChatUser(createVoiceChatUserDTO.getUserId());
	}

    @Override
    public void updateChatStatus(Long userId, ChatStatus chatStatus) {
		// 声聊主播状态
		VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(userId);
		voiceChatUserService.updateChatStatus(voiceChatUser,chatStatus);
    }
}
