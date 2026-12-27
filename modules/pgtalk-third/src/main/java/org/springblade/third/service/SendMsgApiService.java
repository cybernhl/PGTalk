package org.springblade.third.service;

import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.third.model.dto.ChatMessageDTO;

public interface SendMsgApiService {
    /**
     * 转发消息
     *
     * @param message
     * @return
     */
    ApiResult forwardMessage(ChatMessageDTO message);

    /**
     * 发送语音拒绝消息
     *
     * @param message
     * @return
     */
    Result sendVoiceRejectionMsg(ChatMessageDTO message);

	Result<Integer> ifReceive(Long userId, Long destId, Integer fromType);
}
