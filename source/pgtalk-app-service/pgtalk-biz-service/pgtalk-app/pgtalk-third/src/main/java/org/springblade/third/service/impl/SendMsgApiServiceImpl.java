package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.common.utils.ResultCode;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.third.model.dto.ChatMessageDTO;
import org.springblade.third.service.SendMsgApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 发送消息Api
 *
 * @author Tyd
 * @date 2020/08/11 15:13
 */
@Slf4j
@Service
public class SendMsgApiServiceImpl implements SendMsgApiService {

    @Autowired
    private IGroupClient groupClient;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private IAppUserClient appUserClient;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    @Override
    public ApiResult forwardMessage(ChatMessageDTO message) {
        ImUser user = PGTalkUserCache.getImUser(message.getFromId());
        if (Objects.isNull(user)) {
            return ApiResult.fail(TipConstant.USER_NOT_EXIT);
        }
        switch (message.getFromType()) {
            case IMConstants.MSG_FROM_P2P:
                return handlingSingleMessages(user, message);
            case IMConstants.MSG_FROM_GROUP:
                return handlingGroupMessages(user, message);
        }
        return ApiResult.fail(TipConstant.SEND_ERROR);
    }

    /**
     * 处理个人消息
     *
     * @author Tyd
     * @date 2020-08-11 15:16
     */
    private ApiResult handlingSingleMessages(ImUser user, ChatMessageDTO message) {

		ImUser destUser = PGTalkUserCache.getImUser(message.getDestId());
        if (Func.isEmpty(destUser)) {
			return ApiResult.fail("接收方不存在");
		}
		ImMessage msg = buildMessage(user, message);
        producerManger.sendForwardAndStoreMsg(msg, message.getDestId());
        return ApiResult.success(ResultCode.API_SUCCESS);
    }

    /**
     * 处理群聊消息
     *
     * @author Tyd
     * @date 2020-08-11 15:16
     */
    private ApiResult handlingGroupMessages(ImUser user, ChatMessageDTO message) {
        List<Map<String, Object>> members = groupClient.getAllGroupMember(message.getDestId()).getData();
        if (members.size() > 0) {
            ImMessage msg = buildMessage(user, message);
            producerManger.sendForwardAndStoreMsg(msg, message.getDestId(), IMConstants.MSG_FROM_GROUP);
        } else {
            return ApiResult.fail("群组不存在");
        }
        return ApiResult.success(ResultCode.API_SUCCESS);
    }

    /**
     * 构造消息
     *
     * @param user
     * @param message
     * @return
     */
    private ImMessage buildMessage(ImUser user, ChatMessageDTO message) {
        ImMessage msg = new ImMessage();
        msg.setMsgId(StringUtil.randomUUID());
        msg.setFromId(user.getId());
        msg.setFromType(message.getFromType());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(message.getDestId());
        msg.setFromName(user.getName());
        msg.setSendTime(System.currentTimeMillis());
        if (IMConstants.MSG_TEXT == message.getMessageType()) {
            Map<String, String> map = Maps.newHashMap();
            map.put("msgType", "texttype");
            map.put("MessageBubbleName", "");
            map.put("msgString", message.getContent());
            msg.setContent(JSONObject.toJSONString(map));
            msg.setMessageType(IMConstants.MSG_TYPE_EMOJI_YUN);
        } else {
            msg.setContent(message.getContent());
            msg.setMessageType(IMConstants.MSG_TYPE_IMG);
        }
        return msg;
    }

    @Override
    public Result sendVoiceRejectionMsg(ChatMessageDTO message) {
        ImUser user = PGTalkUserCache.getImUser(message.getFromId());
        if (Objects.isNull(user)) {
            return Result.createFail(TipConstant.USER_NOT_EXIT);
        }
        ImMessage msg = new ImMessage();
        msg.setMsgId(StringUtil.randomUUID());
        msg.setFromId(user.getId());
        msg.setFromType(message.getFromType());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(message.getDestId());
        msg.setFromName(user.getName());
        msg.setMessageType(154);
        msg.setDevType(message.getDevType());
        msg.setContent(message.getContent());
        msg.setSendTime(System.currentTimeMillis());
        msg.setReceiveTime(System.currentTimeMillis());
        producerManger.sendForwardAndStoreMsg(msg, message.getDestId(), message.getFromType());
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

    /**
     * 是否接听
     * @param userId
     * @param destId
     * @return
     */
    @Override
    public Result<Integer> ifReceive(Long userId, Long destId, Integer fromType) {
        String voiceVideoKey = "voice_video_" + userId;
        String ifReceive = bladeStringRedis.hGet(voiceVideoKey, destId + StringPool.UNDERSCORE + Func.toStr(fromType, "1"));
        if (StringUtils.isNotBlank(ifReceive)) {
            return Result.createSuccessData(1);
        }
        return Result.createSuccessData(0);
    }
}
