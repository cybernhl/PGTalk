package org.springblade.im.dispatcher.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.push.common.BatchMsgCounter;
import org.springblade.im.push.common.SingleMsgCounter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2021/07/09 11:13
 */
@Slf4j
@Service
public class MsgCounterService implements SingleMsgCounter, BatchMsgCounter {

    @Autowired
    private BladeStringRedis bladeStringRedis;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
    @Autowired
    private MsgManager msgManager;

	/**
	 * 分批限制
	 */
	public static final int GROUP_LIMIT = 1000;

    /**
     * 云存储消息，计数器计算
     *
     * @param message 消息
     * @param userId  用户id
     */
    @Override
    public void saveMsgCounter(ImMessage message, long userId, boolean isOnline) {
        log.info("用户：{},在线状态:{},云存储计数===={}", userId, isOnline, JSONObject.toJSONString(message));
        if (!isOnline && !MessageUtils.saveOfflineMessageType(message.getMessageType())) {
            log.info("{}======================离线消息不存储该消息======================{}", userId, message.getMessageType());
            return;
        }
        if (message.getMessageType() == IMConstants.MSG_TYPE_REBACK) {
            // 刷新撤回數據
            updateReBack(message, userId, isOnline);
            return;
        }
        if (message.getMessageType() == IMConstants.MSG_TYPE_READED) {
            log.info("======================已读消息不存储该消息======================");
            return;
        }

        String sessionObj = message.getFromId() + "-" + message.getFromType();
        if (message.getFromType() == IMConstants.MSG_FROM_GROUP) {
            sessionObj = message.getDestId() + "-" + message.getFromType();
        }
        // 计入统计的消息类型检测，并更新最后一条未读消息
        if (MessageUtils.saveCountMessageType(message.getMessageType())) {
            if (!isOnline) {
                msgManager.incrBySessionCount(userId, sessionObj);
            } else {
				msgManager.incrOnlineCount(userId, sessionObj);
			}
            String sessionDialog = RedisConstant.getSessionsMsgKey(userId, sessionObj);
            msgManager.updateNewMsg(sessionDialog, JSONObject.toJSONString(message));

        }
    }

    /**
     * 云存储消息，计数器计算
     *
     * @param message    消息
     * @param userIdList 用户id
     */
    @Override
    public void saveGroupOfflineMsgCounter(ImMessage message, List<Long> userIdList) throws InterruptedException {
        log.info("用户：{},云存储计数===={}", userIdList, JSONObject.toJSONString(message));
        if (!MessageUtils.saveOfflineMessageType(message.getMessageType())) {
            log.info("{}======================离线消息不存储该消息======================{}", userIdList, message.getMessageType());
            return;
        }
        if (message.getMessageType() == IMConstants.MSG_TYPE_READED) {
            log.info("======================已读消息不存储该消息======================");
            return;
        }
		if (MessageUtils.isMultipleVoiceCalls(message.getMessageType())) {
			log.info("======================處理群組多人語音消息======================");
			handlingGroupOfflineVoiceAndVideo(message, userIdList);
		}
		List<List<Long>> list = groupBy(userIdList, GROUP_LIMIT);
		if (message.getMessageType() == IMConstants.MSG_TYPE_REBACK) {
            // 刷新撤回數據
            updateGroupReBack(message, list);
            return;
        }
        // 计入统计的消息类型检测，并更新最后一条未读消息
		if (MessageUtils.saveCountMessageType(message.getMessageType())) {
			Long destId = message.getDestId();
			String sessionObj = destId + "-" + message.getFromType();
			String msg = JSONObject.toJSONString(message);

			List<Long> atUserIdList = Lists.newArrayList();
			boolean isAtAll = false;
			if (IMConstants.MSG_TYPE_EMOJI_YUN == message.getMessageType() && (message.getContent().contains("aiteId") || (message.getContent().contains("aiteGroupId") && message.getContent().contains("aiteGroupCreaterId")))) {
				JSONObject content = JSON.parseObject(message.getContent());
				if (content.containsKey("aiteGroupId") && content.containsKey("aiteGroupCreaterId")) {
					isAtAll = true;
				} else if (content.containsKey("aiteId")) {
					JSONArray aiteId = content.getJSONArray("aiteId");
					if (aiteId.size() > 0) {
						atUserIdList = aiteId.toJavaList(Long.class);
					}
				}
			}
			CountDownLatch countDownLatch = new CountDownLatch(list.size());
			List<Long> finalAtUserIdList = atUserIdList;
			boolean finalIsAtAll = isAtAll;
			long seconds = TimeUnit.DAYS.toSeconds(30);
			for (List<Long> users : list) {
				asyncTaskExecutor.execute(() -> {
					bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<Object>) connection -> {
						Map<byte[], byte[]> sessionDialogMap = new HashMap<>();
						String sessions = "", sessionDialog = "", atUserKey = "";
						for (Long userId : users) {
							sessions = RedisConstant.SESSIONS_ + userId;
							connection.hIncrBy(sessions.getBytes(StandardCharsets.UTF_8), sessionObj.getBytes(StandardCharsets.UTF_8), 1);
							sessionDialog = RedisConstant.getSessionsMsgKey(userId, sessionObj);
							sessionDialogMap.put(sessionDialog.getBytes(StandardCharsets.UTF_8), msg.getBytes(StandardCharsets.UTF_8));
							if (finalIsAtAll || finalAtUserIdList.contains(userId)) {
								atUserKey = RedisConstant.getAtUserKey(userId);
								connection.hSet(atUserKey.getBytes(StandardCharsets.UTF_8), destId.toString().getBytes(StandardCharsets.UTF_8), message.getMsgId().getBytes(StandardCharsets.UTF_8));
								connection.expire(atUserKey.getBytes(StandardCharsets.UTF_8), seconds);
							}
						}
						connection.hMSet(RedisConstant.NEW_MSG.getBytes(StandardCharsets.UTF_8), sessionDialogMap);
						countDownLatch.countDown();
						return null;
					});
				});
			}
			countDownLatch.await();
		}
    }

    private void updateReBack(ImMessage message, long userId, boolean isOnline) {
        String sessionObj = message.getFromId() + "-" + message.getFromType();
        String sessionDialog = RedisConstant.getSessionsMsgKey(userId, sessionObj);
        String msg = JSONObject.toJSONString(message);
        msgManager.updateNewMsg(sessionDialog, msg);
        if (!isOnline) {
            msgManager.addOfflineReBackMsg(userId, msg);
        }
		JSONObject content = JSON.parseObject(message.getContent());
		if (content.containsKey("WithdrawMessage")) {
			JSONObject withdrawMessage = content.getJSONObject("WithdrawMessage");
			JSONObject withdrawContent = withdrawMessage.getJSONObject("content");
			if (withdrawContent.containsKey("aiteGroupId") && withdrawContent.containsKey("aiteGroupCreaterId")) {
				// 移除@消息
				msgManager.delGroupAtUser(userId, message.getDestId());
			} else if (withdrawContent.containsKey("aiteId")) {
				JSONArray aiteId = withdrawContent.getJSONArray("aiteId");
				if (aiteId.contains(userId)) {
					// 移除@消息
					msgManager.delGroupAtUser(userId, message.getDestId());
				}
			}
		}
    }

    private void updateGroupReBack(ImMessage message, List<List<Long>> userIdList) throws InterruptedException {
        String sessionObj = message.getDestId() + "-" + message.getFromType();
        String msg = JSONObject.toJSONString(message);
		List<Long> atUserIdList = Lists.newArrayList();
		boolean isAtAll = false;
		JSONObject content = JSON.parseObject(message.getContent());
		if (content.containsKey("WithdrawMessage")) {
			JSONObject withdrawMessage = content.getJSONObject("WithdrawMessage");
			JSONObject withdrawContent = withdrawMessage.getJSONObject("content");
			if (withdrawContent.containsKey("aiteGroupId") && withdrawContent.containsKey("aiteGroupCreaterId")) {
				isAtAll = true;
			} else if (withdrawContent.containsKey("aiteId")) {
				JSONArray aiteId = withdrawContent.getJSONArray("aiteId");
				if (aiteId.size() > 0) {
					atUserIdList = aiteId.toJavaList(Long.class);
				}
			}
		}
		List<Long> finalAtUserIdList = atUserIdList;
		boolean finalIsAtAll = isAtAll;
		CountDownLatch countDownLatch = new CountDownLatch(userIdList.size());
		for (List<Long> list : userIdList) {
			// 批量插入撤回消息
			asyncTaskExecutor.execute(() -> {
				bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<Long>) connection -> {
					Map<byte[], byte[]> sessionDialogMap = new HashMap<>();
					String reBackMsgOfflineKey = "", sessionDialog = "", atUserKey = "";
					for (Long userId : list) {
						reBackMsgOfflineKey = RedisConstant.RE_BACK_MSG_OFFLINE + userId;
						connection.lPush(reBackMsgOfflineKey.getBytes(), msg.getBytes());
						sessionDialog = RedisConstant.getSessionsMsgKey(userId, sessionObj);
						sessionDialogMap.put(sessionDialog.getBytes(StandardCharsets.UTF_8), msg.getBytes(StandardCharsets.UTF_8));
						if (finalIsAtAll || finalAtUserIdList.contains(userId)) {
							atUserKey = RedisConstant.getAtUserKey(userId);
							connection.hDel(atUserKey.getBytes(StandardCharsets.UTF_8), message.getDestId().toString().getBytes(StandardCharsets.UTF_8));
						}
					}
					connection.hMSet(RedisConstant.NEW_MSG.getBytes(StandardCharsets.UTF_8), sessionDialogMap);
					countDownLatch.countDown();
					return null;
				});
			});
		}
		countDownLatch.await();
    }

	public List<List<Long>> groupBy(List<Long> list, int limit) {
		// 分批
		int times = 0;
		if (list.size() % limit == 0) {
			times = list.size() / limit;
		} else {
			times = (list.size() / limit) + 1;
		}
		List<List<Long>> targetList = new ArrayList<>(times);
		for (int i = 0; i < times; i++) {
			List<Long> userList = new ArrayList<>();
			int first = i * limit;
			int last = (i + 1) * limit;
			for (int j = first; j < last && j < list.size(); j++) {
				userList.add(list.get(j));
			}
			targetList.add(userList);
		}
		return targetList;
	}

	private void handlingGroupOfflineVoiceAndVideo(ImMessage data, List<Long> userIdList) {
		String content = data.getContent();
		JSONObject jsonObject = JSONObject.parseObject(content);
		JSONArray invite = jsonObject.getJSONArray("invite");
		for (int i = 0; i < invite.size(); i++) {
			Long userId = invite.getLong(i);
			if (!data.getFromId().equals(userId) && userIdList.contains(userId)) {
				String voiceVideoKey = "voice_video_" + userId;
				bladeStringRedis.hSet(voiceVideoKey, data.getDestId().toString()  + StringPool.UNDERSCORE + data.getFromType(), JSONObject.toJSONString(data));
				bladeStringRedis.expire(voiceVideoKey, TimeUnit.MINUTES.toSeconds(1));
			}
		}
	}
}
