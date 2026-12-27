package org.springblade.im.connnection.service.chat;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.friend.model.FriendEnum;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.conf.MessageConfig;
import org.springblade.im.connnection.mq.ProducerManger;
import org.springblade.im.connnection.notice.OfflineChatSessionCount;
import org.springblade.im.connnection.notice.OfflineChatSessions;
import org.springblade.im.connnection.notice.OfflineNotice;
import org.springblade.im.connnection.service.announcement.AnnouncementService;
import org.springblade.im.connnection.service.friend.FriendService;
import org.springblade.im.connnection.service.group.GroupService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings({"rawtypes"})
public class ChatService {

	@Autowired
	private GroupService groupService;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private FriendService friendService;
	@Autowired
	private ClientMapService clientService;
	@Autowired
	private OfflineNotice offlineNoticeCache;
	@Autowired
	private ClientMapService clientMapService;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private MsgManager msgManager;
	@Autowired
	private ImSocketConfig imSocketConfig;
	@Autowired
	private EncryptUtil encryptUtil;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private AnnouncementService announcementService;
	@Autowired
	private MessageConfig messageConfig;


	public void pushOfflineNotice(SocketIOClient client, long userId, int device) {
		try {
			// 推送通知类消息
			DeviceType deviceType = clientMapService.getDeviceType(device);
			if (messageConfig.isEnabledOfflineSysNoticeGroup()) {
				offlineNoticeCache.sendAndRemoveSystemOfflineNotice(userId, client, deviceType);
			} else {
				offlineNoticeCache.sendAndRemoveNotice(userId, client, deviceType);
			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
	}


	/**
	 * 推送发送者同步消息
	 *
	 * @param userId
	 * @param data
	 */
	public void pushOtherSysnMsg(SocketIOClient client, long userId, ImMessage data, int device) {
		if (IMConstants.SPEC_MSG_TYPE.contains(data.getMessageType()) || MessageUtils.messageSysn(data.getMessageType())) {
			List<SocketIOClient> clients = clientService.getOtherClient(userId, client);
			for (SocketIOClient otherClient : clients) {
				otherClient.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
					@Override
					public void onSuccess(String result) {
						if (StringUtils.isNotBlank(result)) {
							JSONObject confirmMsg = JSONObject.parseObject(result);
							String msgId = confirmMsg.getString("msgId") != null ? confirmMsg.getString("msgId") : "";
							long fromId = confirmMsg.getLong("fromId") != null ? confirmMsg.getLong("fromId") : 0;
							JSONObject msgBody = confirmMsg.getJSONObject("msgBody");
							int fromType = msgBody.getInteger("fromType") != null ? msgBody.getInteger("fromType") : 0;
							long destId = 0;
							if (fromType == IMConstants.MSG_FROM_P2P) {
								destId = msgBody.get("fromId") != null ? msgBody.getLong("fromId") : 0;
							} else if (fromType == IMConstants.MSG_FROM_GROUP) {
								destId = msgBody.get("destId") != null ? msgBody.getLong("destId") : 0;
							}
							if (fromType == IMConstants.MSG_FROM_SYS) {
								// 处理通知类消息
								DeviceType deviceType = clientMapService.getDeviceType(device);
								String confirmCache = msgManager.getConfirmMsg(fromId, msgId, deviceType);
								if (StringUtils.isNotBlank(confirmCache) && fromId > 0) {
									log.info("清除离线通知");
//									消息确认未处理的进行消息处理
									bladeStringRedis.rPop(RedisConstant.OFFLINE_NOTICE + fromId);
								}
							}
							DeviceType deviceType = clientMapService.getDeviceType(device);
							bladeStringRedis.hDel("Offline:confirm_" + fromId + "_seesion_" + destId + "-1", msgId);
							bladeStringRedis.hDel("Offline:confirm_" + fromId + "_seesion_" + destId + "-2", msgId);
							bladeStringRedis.hDel(RedisConstant.OFFLINE_NOTICE_MSG + fromId, msgId);
							msgManager.removeConfirmMsg(fromId, msgId, deviceType);
						}
					}

					@Override
					public void onTimeout() {
						log.warn("推送给我的其它设备超时，可能已经下线");
					}
				}, encryptUtil.encrypt(JSONObject.toJSONString(data), imSocketConfig.getChatSecretKey()));
			}
		} else {
			log.error("该离线转在线消息不做同步{}", data.getMessageType());
		}
	}

	public FriendEnum messageSendCheck(ImMessage message) {
		FriendEnum friendEnum = FriendEnum.NO_FRIEND;
		if (Objects.isNull(message.getFromType())) {
			return friendEnum;
		}
		if(message.getFromType() == IMConstants.MSG_FROM_VOICE) {
			// 声聊消息
			return FriendEnum.FRIEND;
		}
		if (message.getFromType() == IMConstants.MSG_FROM_P2P) {
			boolean check = msgManager.p2pMessageType(message.getMessageType());
			if (check) {
				return friendService.friendCheck(message.getFromId(), message.getDestId());
			}
			return FriendEnum.FRIEND;
		} else if (message.getFromType() == IMConstants.MSG_FROM_GROUP) {
			if (groupService.isGroupMember(message.getFromId(), message.getDestId())) {
				friendEnum = FriendEnum.FRIEND;
			}
			return friendEnum;
		} else {
			friendEnum = FriendEnum.FRIEND;
			return friendEnum;
		}
	}

	/**
	 * 处理websocket收到的消息，如果接收者也在本机的话
	 *
	 * @param data
	 */
	public void handleLocalServerRecMessage(ImMessage data, FriendEnum friendEnum) {
		if (data != null) {
			if (data.getMessageType() == IMConstants.MESSAGE_OFFLINE_GET_LIST || data.getMessageType() == IMConstants.MESSAGE_OFFLINE_GET || data.getMessageType() == IMConstants.MSG_TYPE_READY) {
				return;
			}
			// 个人消息
			if (data.getFromType() == IMConstants.MSG_FROM_P2P) {
				// 如果 是机器人账号
				if (data.getDestId() == 21499) {
					// 服务器接收后直接忽略不做存储
					return;
				}
				producerManger.sendForwardMsg(data.getDestId(), data);
			}
			// 群组消息
			else if (data.getFromType() == IMConstants.MSG_FROM_GROUP) {
				producerManger.sendForwardMsg(data.getDestId(), data);
			}
			// 功能公众号聊天
			else if (data.getFromType() == IMConstants.MSG_FROM_PUBLIC) {
				producerManger.sendForwardMsg(data.getDestId(), data);
			}
			// 声聊
			else if (data.getFromType() == IMConstants.MSG_FROM_VOICE) {
				producerManger.sendForwardMsg(data.getDestId(),data);
			}
		}
	}


	/**
	 * 推送离线语音视频队列
	 *
	 * @author Tyd
	 * @date 2020/3/20 10:18
	 */
	public void readOfflineVoiceAndVideo(SocketIOClient client, long userId) {

		String voiceVideoKey = "voice_video_" + userId;

		Map<String, String> map = bladeStringRedis.hGetAll(voiceVideoKey);

		ImMessage message = null;

		List<ImMessage> list = Lists.newLinkedList();

		if (map.size() > 0) {
			for (Entry<String, String> entry : map.entrySet()) {

				String destId = entry.getKey();

				message = JSONObject.parseObject(entry.getValue(), ImMessage.class);

				Long minute = System.currentTimeMillis() - message.getSendTime();

				// 判断是否超过等待通话时间
				if (minute > TimeUnit.MINUTES.toMillis(1)) {

					// 超过一分钟移除
					bladeStringRedis.hDel(voiceVideoKey, destId);

					continue;
				}

				list.add(message);
			}
		}

		if (list.size() > 0) {
			log.debug("{}开始离线语音视频消息推送", userId);
			for (ImMessage imMessage : list) {
				client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
					@Override
					public void onSuccess(String result) {
						log.info("{}接收{}({})离线语音视频消息推送成功=={}", userId, imMessage.getFromName(), imMessage.getFromId(), JSONObject.toJSONString(imMessage));
					}
				}, encryptUtil.encrypt(JSONObject.toJSONString(imMessage), imSocketConfig.getChatSecretKey()));
			}
		}
	}


	/**
	 * 未确认在线消息重新作为离线消息推送
	 *
	 * @param userId
	 */
	public void saveMsgConfirm(long userId, DeviceType deviceType) {
		log.info("用户{}上线  清除未确认的消息并重新推送", userId);
		// 将未确认消息直接存库
		Map<String, String> confirmCache = msgManager.getConfirmMsgList(userId, deviceType);
		for (Entry<String, String> m : confirmCache.entrySet()) {
			boolean breakFlag = false;
			String cacheMsgStr = m.getValue();
			ImMessage message = JSONObject.parseObject(cacheMsgStr, ImMessage.class);
			if (!MessageUtils.saveOfflineMessageType(message.getMessageType())) {
				msgManager.removeConfirmMsg(userId, message.getMsgId(), deviceType);
				breakFlag = true;
			}
			// 存储session会话信息
			String sessionObj = message.getFromId() + "-" + message.getFromType();
			if (message.getFromType() == IMConstants.MSG_FROM_SYS) {
				// 加入通知类消息
				msgManager.addOfflineNoticeMsg(userId, message.getMsgId(), JSONObject.toJSONString(message));
				msgManager.removeConfirmMsg(userId, message.getMsgId(), deviceType);
				breakFlag = true;
			}
			if (message.getFromType() == IMConstants.MSG_FROM_GROUP) {
				sessionObj = message.getDestId() + "-" + message.getFromType();
			}
			if (message.getMessageType() == IMConstants.MSG_TYPE_READED && message.getFromType() == IMConstants.MSG_FROM_GROUP) {
				msgManager.removeConfirmMsg(userId, message.getMsgId(), deviceType);
				breakFlag = true;
			}
			if (!breakFlag) {
				// 计入统计的消息类型检测
				if (MessageUtils.saveCountMessageType(message.getMessageType())) {
					msgManager.incrBySessionCount(userId, sessionObj);
					msgManager.decrOnlineCount(userId, sessionObj);
				}
				if (message.getFromType() == IMConstants.MSG_FROM_P2P && message.getMessageType() == IMConstants.MSG_TYPE_READED) {
					// 保存已读消息
					String content = message.getContent();
					List<JSONObject> list = JSONObject.parseArray(content, JSONObject.class);
					List<String> msgIds = list.parallelStream().map(jsonObject -> jsonObject.getString("id")).collect(Collectors.toList());
					msgManager.addOfflineReadMsg(userId, message.getFromId(), msgIds);
				}
			}
			msgManager.removeConfirmMsg(userId, message.getMsgId(), deviceType);
		}
		//  清除确认标记
		if (!bladeStringRedis.exists((RedisConstant.OFFLINE_NOTICE + userId))) {
			bladeStringRedis.del((RedisConstant.OFFLINE_NOTICE_MSG + userId));
		}
	}

	/**
	 * 获取离线消息数量
	 */
	public void readOffline(SocketIOClient client, long userId, int device, boolean syncMsg) {
		try {
			DeviceType deviceType = clientMapService.getDeviceType(device);
			// 将待确认数据转换成离线消息进行推送 开始
			saveMsgConfirm(userId, deviceType);
			// 将待确认数据转换成离线消息进行推送  结束

			// 個人群組消息計數
            Future<OfflineChatSessions> messageSessions = asyncTaskExecutor.submit(() -> getOfflineChatSessions(userId, deviceType, syncMsg));
            // 官方公告
			Future<OfflineChatSessionCount> officialSessions = asyncTaskExecutor.submit(() -> announcementService.addOfficialSession(userId));
			// 其他公告
			Future<List<OfflineChatSessionCount>> announcementSessions = asyncTaskExecutor.submit(() -> announcementService.addAnnouncementSession(userId));

			List<OfflineChatSessionCount> sessions = new ArrayList<>();

			OfflineChatSessions offlineChatSessions = messageSessions.get();
			List<OfflineChatSessionCount> messageSessionList = offlineChatSessions.getMessageSessionList();
			sessions.addAll(messageSessionList);
			OfflineChatSessionCount official = officialSessions.get();
			if (official != null) {
				log.debug("用戶：{}, 官方訊息紅點===={}", userId, Func.toJson(official));
				sessions.add(official);
			}
			List<OfflineChatSessionCount> announcementList = announcementSessions.get();
			if (announcementList.size() > 0) {
				log.debug("用戶：{}, 公告紅點===={}", userId, Func.toJson(announcementList));
				sessions.addAll(announcementList);
			}
			long offlineMsgTotal = offlineChatSessions.getOfflineMsgTotal();
			if (sessions.size() > 0) {
				// 根據時間排序
				List<OfflineChatSessionCount> sessionSortList = sessions.stream()
						.sorted((s1, s2) -> JSON.parseObject(s2.getNewMsg(), ImMessage.class).getSendTime().compareTo(JSON.parseObject(s1.getNewMsg(), ImMessage.class).getSendTime()))
						.collect(Collectors.toList());
				// 仅仅在有离线消息计数进行推送
				Map<String, Object> contentMap = new HashMap<>();
				contentMap.put("syncMsgStatus", syncMsg ? 1 : 0);
				contentMap.put("msgTotal", offlineMsgTotal);
				contentMap.put("sessions", sessionSortList);
				ImMessage noticeMessage = new ImMessage();
				noticeMessage.setFromId(userId);
				noticeMessage.setDestId(userId);
				noticeMessage.setContent(JSON.toJSONString(contentMap));
				noticeMessage.setMessageType(IMConstants.MESSAGE_OFFLINE_TOTAL);
				noticeMessage.setFromType(IMConstants.MSG_FROM_SYS);
				noticeMessage.setMsgId(StringUtil.randomUUID());
				noticeMessage.setSendTime(System.currentTimeMillis());
				client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
					@Override
					public void onSuccess(String result) {
						log.info("{}离线消息统计推送成功:{}", userId, JSON.toJSONString(noticeMessage));
					}

					@Override
					public void onTimeout() {
						log.info("{}离线消息统计推送超時:{}", userId, JSON.toJSONString(noticeMessage));
					}
				}, encryptUtil.encrypt(JSONObject.toJSONString(noticeMessage), imSocketConfig.getChatSecretKey()));
			}
		} catch (Exception e) {
			log.error("離線消息計數異常：{}", e.getMessage(), e);
		}
	}

    public OfflineChatSessions getOfflineChatSessions(long userId, DeviceType deviceType, boolean syncMsg) throws ExecutionException, InterruptedException {
		Multimap<String, String> multiMap = LinkedListMultimap.create();
		// 离线消息数量  原始数据👇
		String userIdStr = userId + "";
		Set<String> sessionKeyList = new HashSet<>();
		Set<String> groupList = new HashSet<>();
		Set<String> friendList = new HashSet<>();

		// 離線消息數量
		Map<String, String> offlineCache = msgManager.getSessionCountList(userId);
		if (!offlineCache.isEmpty()) {
			offlineCache.forEach((key, value) -> initSessionData(key, groupList, friendList, userId, sessionKeyList, multiMap, "offline:", value, syncMsg));
		}

		// 在線消息数量
		Map<String, String> onlineCache;
		if (syncMsg) {
			onlineCache = msgManager.getOnlineCountList(userId);
			if (!onlineCache.isEmpty()) {
				onlineCache.forEach((key, value) -> initSessionData(key, groupList, friendList, userId, sessionKeyList, multiMap, "online:", value, true));
			}
		}

		// 同步消息数量
		Map<String, String> syncCache = msgManager.getSyncCountList(userId);
		if (!syncCache.isEmpty()) {
			syncCache.forEach((key, value) -> initSessionData(key, groupList, friendList, userId, sessionKeyList, multiMap, "sync:", value, true));
		}

		// 最新最後一條消息
		Future<Map<String, String>> newMsgSessionFuture = asyncTaskExecutor.submit(() -> getNewMsgSessionCacheMap(new ArrayList<>(sessionKeyList)));
		// 好友緩存
		Future<Map<Long, FriendEnum>> friendReceiveTipFuture = asyncTaskExecutor.submit(() -> getFriendReceiveTip(new ArrayList<>(friendList), userIdStr));
		// 群組緩存
		Future<Map<Long, Boolean>> groupMemberReceiveTipFuture = asyncTaskExecutor.submit(() -> getGroupMemberReceiveTip(new ArrayList<>(groupList), userIdStr));

		Map<String, String> newMsgSessionCacheMap = new HashMap<>();
		if (Func.isNotEmpty(newMsgSessionFuture)) {
			newMsgSessionCacheMap = newMsgSessionFuture.get();
		}

		Map<Long, FriendEnum>  friendReceiveTip = new HashMap<>();
		if (Func.isNotEmpty(friendReceiveTipFuture)) {
			friendReceiveTip = friendReceiveTipFuture.get();
		}

		Map<Long, Boolean> groupMemberReceiveTip = new HashMap<>();
		if (Func.isNotEmpty(groupMemberReceiveTip)) {
			groupMemberReceiveTip = groupMemberReceiveTipFuture.get();
		}

		Map<String, Collection<String>> sessionsCache = multiMap.asMap();
		// 群組@消息
		Map<String, String> groupAtUserMap = msgManager.getGroupAtUserMap(userId);
		long offlineMsgTotal = 0;
		List<OfflineChatSessionCount> messageSessionList = new ArrayList<>();
		OfflineChatSessionCount offlineChatSessionCount = null;
		log.info("用戶：{},個人群組角標===={}", userId, Func.toJson(sessionsCache));
		for (Entry<String, Collection<String>> entry : sessionsCache.entrySet()) {
			String key = entry.getKey();
			String[] sessionObj = key.split("-");
			if (sessionObj.length != 2) {
				continue;
			}
			Collection<String> collection = entry.getValue();
			String[] array = collection.toArray(new String[0]);
			if (array.length == 0) {
				continue;
			}
			int offlineCount = 0, syncCount = 0, onlineCount = 0;
			for (String str : array) {
				if (str.startsWith("offline:")) {
					offlineCount = Integer.parseInt(str.split(":")[1]);
				} else if (str.startsWith("sync:")) {
					syncCount = Integer.parseInt(str.split(":")[1]);
				} else if (str.startsWith("online:")) {
					onlineCount = Integer.parseInt(str.split(":")[1]);
				}
			}
			String newMsg = newMsgSessionCacheMap.getOrDefault(key, "");
			long destId = Long.parseLong(sessionObj[0]);
			int fromType = Integer.parseInt(sessionObj[1]);
			String atMsgId = IMConstants.MSG_FROM_GROUP == fromType ? Func.toStr(groupAtUserMap.get(destId + ""), "") : "";
			if (Func.isBlank(newMsg)) {
				newMsg = msgManager.getNewMsg(RedisConstant.getSessionsMsgKey(userId, key));
				log.info("用戶：{}, 對方ID：{}, 類型：{}, 最後一條消息不存在, 再次獲取結果======{}", userId, destId, fromType, Func.isNotBlank(newMsg));
			}
			offlineChatSessionCount = new OfflineChatSessionCount(destId, fromType, offlineCount, syncCount, onlineCount, atMsgId, newMsg);
			if (StringUtils.isNotBlank(newMsg)) {
				if (fromType == IMConstants.MSG_FROM_P2P) {
					FriendEnum friendEnum = Func.isEmpty(friendReceiveTip.get(destId)) ? FriendEnum.RECEIVE : friendReceiveTip.get(destId);
					if (friendEnum == FriendEnum.RECEIVE) {
						offlineMsgTotal = offlineMsgTotal + offlineCount + syncCount;
					}
				} else if (fromType == IMConstants.MSG_FROM_GROUP) {
					Boolean receiveTip = Func.toBoolean(groupMemberReceiveTip.get(destId), true);
					if (receiveTip) {
						offlineMsgTotal = offlineMsgTotal + offlineCount + syncCount;
					}
				} else if (fromType == IMConstants.MSG_FROM_OFFICIAL) {
					offlineMsgTotal = offlineMsgTotal + offlineCount + syncCount;
				}
				messageSessionList.add(offlineChatSessionCount);
			} else {
				//	清除已推送的未读消息会话
				msgManager.updateSessionCount(userId, key);
				msgManager.updateOnlineCount(userId, key);
				if (syncCount > 0) {
					messageSessionList.add(offlineChatSessionCount);
				}
			}
			if (deviceType == DeviceType.MOBILE && Func.isNotBlank(syncCache.get(key))) {
				msgManager.removeSyncCount(userId, key);
			}
		}
		return new OfflineChatSessions(offlineMsgTotal, messageSessionList);
	}

	/**
	 * 初始化session數據
	 * @param key
	 * @param groupList
	 * @param friendList
	 * @param userId
	 * @param sessionKeyList
	 * @param multiMap
	 * @param prefix
	 * @param value
	 */
	private static void initSessionData(String key, Set<String> groupList, Set<String> friendList, long userId, Set<String> sessionKeyList, Multimap<String, String> multiMap, String prefix, String value, boolean syncMsg) {
		if (!syncMsg) {
			if ("0".equals(value)) {
				return;
			}
		}
		String[] keyArrays = Func.split(key, "-");
		int fromType = Func.toInt(keyArrays[1]);
		String destId = keyArrays[0];
		if (Func.isNotBlank(destId)) {
			if (fromType == IMConstants.MSG_FROM_GROUP) {
				groupList.add(destId);
			}
			if (fromType == IMConstants.MSG_FROM_P2P) {
				friendList.add(destId);
			}
		}
		sessionKeyList.add(RedisConstant.getSessionsMsgKey(userId, key));
		multiMap.put(key, prefix + value);
	}

	/**
	 * 批量獲取最新消息
	 * @param sessionKeyList
	 * @return
	 */
	public Map<String, String> getNewMsgSessionCacheMap(List<String> sessionKeyList) {
		Map<String, String> newMsgSessionCacheMap = new HashMap<>();
		if (sessionKeyList.size() > 0) {
			Collections.sort(sessionKeyList);
			List<String> newMsgCache = bladeStringRedis.getHashOps().multiGet(RedisConstant.NEW_MSG, sessionKeyList);
			String sessionObj, newMsg;
			for (int i = 0; i < sessionKeyList.size(); i++) {
				sessionObj = sessionKeyList.get(i);
				newMsg = newMsgCache.get(i);
				newMsgSessionCacheMap.put(sessionObj.substring(sessionObj.indexOf("-") + 1), newMsg);
			}
		}
		return newMsgSessionCacheMap;
	}

	/**
	 * 批量獲取群組勿擾狀態
	 * @param groupList
	 * @param userIdStr
	 * @return
	 */
	public Map<Long, Boolean> getGroupMemberReceiveTip(List<String> groupList, String userIdStr) {
		Map<Long, Boolean> groupMemberReceiveTip = new HashMap<>();
		if (groupList.size() == 0) {
			return groupMemberReceiveTip;
		}
		Collections.sort(groupList);
		String prefix = "GroupMemberCache:";
		List<Object> groupMemberCacheList = bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<String>) connection -> {
			StringRedisConnection conn = (StringRedisConnection) connection;
			for (String key : groupList) {
				conn.hGet(prefix + key, userIdStr);
			}
			return null;
		});
		for (int i = 0; i < groupList.size(); i++) {
			Long groupId = Func.toLong(groupList.get(i));
			Object groupMember = groupMemberCacheList.get(i);
			if (Func.isNotEmpty(groupMember)) {
				JSONObject jsonObject = JSONObject.parseObject(groupMember.toString());
				groupMemberReceiveTip.put(groupId, Func.toInt(jsonObject.getInteger("receiveTip"), 1) == 1);
			} else {
				groupMemberReceiveTip.put(groupId, true);
			}
		}
		return groupMemberReceiveTip;
	}

	/**
	 * 批量獲取好友勿擾狀態
	 * @param friendList
	 * @param userIdStr
	 * @return
	 */
	public Map<Long, FriendEnum> getFriendReceiveTip(List<String> friendList, String userIdStr) {
		Map<Long, FriendEnum> friendReceiveTip = new HashMap<>();
		if (friendList.size() == 0) {
			return friendReceiveTip;
		}
		Collections.sort(friendList);
		List<Object> friendCacheList = bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<String>) connection -> {
			StringRedisConnection conn = (StringRedisConnection)connection;
			for (String key : friendList) {
				conn.hGet(RedisConstant.FRIENDS_RELATION + key, userIdStr);
			}
			return null;
		});
		for (int i = 0; i < friendList.size(); i++) {
			Long friendId = Func.toLong(friendList.get(i));
			Object friend = friendCacheList.get(i);
			if (Func.isNotEmpty(friend)) {
				JSONObject jsonObject = JSONObject.parseObject(friend.toString());
				int isBlack = Func.toInt(jsonObject.getInteger("isBlack"), 0);
				int receiveTip = Func.toInt(jsonObject.getInteger("receiveTip"), 1);
				if (isBlack == 1) {
					friendReceiveTip.put(friendId, FriendEnum.BLACKLISTED);
					continue;
				}
				if (receiveTip == 0) {
					friendReceiveTip.put(friendId, FriendEnum.BLOCK);
					continue;
				}
			}
			friendReceiveTip.put(friendId, FriendEnum.RECEIVE);
		}
		return friendReceiveTip;
	}


	/**
	 * 推送单一会话聊天消息
	 * 将离线消息转为在线消息推送
	 */
	public void pushOfflineSession(SocketIOClient client, long userId, long destId, int fromType, int device) {
		String sessionDialog = RedisConstant.getSessionsMsgKey(userId, destId, fromType);
		List<ImMessage> offlineList = getSessionMessagePacket(userId, destId, fromType);
		DeviceType deviceType = clientMapService.getDeviceType(device);
		if (offlineList != null) {
			for (int i = 0; i <= offlineList.size() - 1; i++) {
				try {
					ImMessage msg = offlineList.get(i);
					if (!MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
						String key = destId + "-" + fromType;
						bladeStringRedis.hDel("Offline:confirm_" + userId + "_seesion_" + key, msg.getMsgId());
						msgManager.removeConfirmMsg(userId, msg.getMsgId(), deviceType);
						bladeStringRedis.hDel("Offline:+" + userId, msg.getMsgId());
						continue;
					}

					String confirmCache = msgManager.getConfirmMsg(userId, msg.getMsgId(), deviceType);
					if (StringUtils.isNotBlank(confirmCache)) {
						// 等待确认消息不做处理
						log.info("离线单会话消息等待确认中===============================");
						continue;
					}
					msgManager.addConfirmMsg(userId, msg.getMsgId(), JSONObject.toJSONString(msg), deviceType);
					log.info("推送离线消息：" + JSONObject.toJSONString(msg));
					client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
						@Override
						public void onSuccess(String result) {
							log.info("确认收到" + result);
							//确认收到消息后 清除缓存消息
							if (StringUtils.isNotBlank(result)) {
								JSONObject confirmMsg = JSONObject.parseObject(result);
								String msgId = confirmMsg.get("msgId") != null ? String.valueOf(confirmMsg.get("msgId")) : "";
								long fromId = confirmMsg.getLong("fromId") != null ? confirmMsg.getLong("fromId") : 0;
								JSONObject msgBody = confirmMsg.getJSONObject("msgBody");
								int fromType = msgBody.getInteger("fromType") != null ? msgBody.getInteger("fromType") : 0;
								long destId = 0L;
								if (fromType == IMConstants.MSG_FROM_P2P) {
									destId = msgBody.getLong("fromId") != null ? msgBody.getLong("fromId") : 0;
								} else if (fromType == IMConstants.MSG_FROM_GROUP) {
									destId = msgBody.getLong("destId") != null ? msgBody.getLong("destId") : 0;
								} else if (fromType == IMConstants.MSG_FROM_SYS) {
									// 处理通知类消息
									String confirmCache = msgManager.getConfirmMsg(fromId, msgId, deviceType);
									if (StringUtils.isNotBlank(confirmCache) && fromId > 0) {
										log.info("清除离线通知");
										//消息确认未处理的进行消息处理
										bladeStringRedis.rPop(RedisConstant.OFFLINE_NOTICE + fromId);
									}
								}
								bladeStringRedis.hDel("Offline:confirm_" + fromId + "_seesion_" + destId + "-1", msgId);
								bladeStringRedis.hDel("Offline:confirm_" + fromId + "_seesion_" + destId + "-2", msgId);
								bladeStringRedis.hDel(RedisConstant.OFFLINE_NOTICE_MSG + fromId, msgId);
								msgManager.removeConfirmMsg(fromId, msgId, deviceType);

							}
						}

						@Override
						public void onTimeout() {
						}
					}, encryptUtil.encrypt(JSONObject.toJSONString(msg), imSocketConfig.getChatSecretKey()));

					//给他的其它在线设备推送
					pushOtherSysnMsg(client, userId, msg, device);
				} catch (Exception e) {
					continue;
				}
			}
		}
		List<String> list = bladeStringRedis.lRange(sessionDialog, 0, -1);
		if (list != null) {
			for (int i = list.size() - 1; i >= 0; i--) {
				String msgStr = list.get(i);
				ImMessage msg = JSONObject.parseObject(msgStr, ImMessage.class);
				if (!MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
					continue;
				}
				String confirmCache = msgManager.getConfirmMsg(userId, msg.getMsgId(), deviceType);
				if (StringUtils.isNotBlank(confirmCache)) {
					// 等待确认消息不做处理
					log.info("离线单会话消息等待确认中===============================");
					continue;
				}
				msgManager.addConfirmMsg(userId, msg.getMsgId(), JSONObject.toJSONString(msg), deviceType);
				log.info(userId + "取消息出队列，开始推送离线消息，需要消息确认" + msgStr);
				try {
					client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
						@Override
						public void onSuccess(String result) {
							if (StringUtils.isNotBlank(result)) {
								log.info("客户端收到离线消息:" + result);
								JSONObject confirmMsg = JSONObject.parseObject(result);
								String msgId = confirmMsg.get("msgId") != null ? String.valueOf(confirmMsg.get("msgId")) : "";
								long fromId = confirmMsg.getLong("fromId") != null ? confirmMsg.getLong("fromId") : 0;
								JSONObject msgBody = confirmMsg.getJSONObject("msgBody");
								String confirmCache = msgManager.getConfirmMsg(fromId, msgId, deviceType);
								if (fromId > 0 && msgBody != null) {
									int fromType = msgBody.getInteger("fromType") != null ? msgBody.getInteger("fromType") : 0;
									long destId = 0L;
									if (fromType == IMConstants.MSG_FROM_P2P) {
										destId = msgBody.getLong("fromId") != null ? msgBody.getLong("fromId") : 0;
									} else if (fromType == IMConstants.MSG_FROM_GROUP) {
										destId = msgBody.getLong("destId") != null ? msgBody.getLong("destId") : 0;
									}
									String key = destId + "-" + fromType;
									if (StringUtils.isNotBlank(confirmCache)) {//	消息确认未处理的进行消息处理
										if (fromType == IMConstants.MSG_FROM_SYS) {
											//清除已推送的未读通知
											msgManager.removeConfirmMsg(fromId, msgId, deviceType);
											msgManager.removeOfflineNotice(fromId, msgId);
										} else {
											String sessionDialog = RedisConstant.getSessionsMsgKey(fromId, destId, fromType);
											log.info("获取会话" + sessionDialog);
											int msgType = msgBody.getInteger("messageType") != null ? msgBody.getInteger("messageType") : 0;
											//清除已推送的未读消息会话
											if (MessageUtils.saveCountMessageType(msgType)) {
                                                // 离线统计数量更新

												msgManager.incrBySessionCount(fromId, key);
											}
											msgManager.removeConfirmMsg(fromId, msgId, deviceType);
											bladeStringRedis.rPop(sessionDialog);
										}
									}
								}
							}
						}

						@Override
						public void onTimeout() {
						}
					}, encryptUtil.encrypt(JSONObject.toJSONString(msg), imSocketConfig.getChatSecretKey()));

					//给他的其它在线设备推送
					//pushSysnMsg(client, userId, msg.build());
				} catch (Exception e) {
					continue;
				}
			}

		}
		// 更新对象离线消息计数器+校验
		long msgCount = bladeStringRedis.lLen(sessionDialog);
		if (msgCount > 0) {
			msgManager.updateSessionCount(userId, destId + "-" + fromType, msgCount);
		} else {
			msgManager.removeSessionCount(userId, destId + "-" + fromType);
		}
	}

	/**
	 * 获取会话离线消息数据包
	 *
	 * @return
	 */
	public List<ImMessage> getSessionMessagePacket(long userId, long destId, int fromType) {
		String sessionDialog = RedisConstant.getSessionsMsgKey(userId, destId, fromType);
		log.info("开始获取离线消息数据包");
		String key = destId + "-" + fromType;
		log.info("session_dialog:" + sessionDialog);
		log.info("key:" + key);
		List<ImMessage> offlineMessage = new ArrayList<>();
		try {
			// 离线未确认消息
			String confirmCacheKey = "Offline:confirm_" + userId + "_seesion_" + key;
			Map<String, String> confirmCache = bladeStringRedis.hGetAll(confirmCacheKey);
			Long unConfirmCount = 0L;
			for (Entry<String, String> m : confirmCache.entrySet()) {
				String cacheMsgId = m.getKey();
				String cacheMsgStr = m.getValue();
				ImMessage msg = JSONObject.parseObject(cacheMsgStr, ImMessage.class);
				if (msg.getFromType() == IMConstants.MSG_FROM_GROUP && !groupService.isGroupMember(msg.getFromId(), msg.getDestId())) {
					bladeStringRedis.hDel(confirmCacheKey, cacheMsgId);
				} else {
					if (MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
						offlineMessage.add(msg);
					} else {
						bladeStringRedis.hDel("Offline:confirm_" + userId + "_seesion_" + key, msg.getMsgId());
					}
					if (MessageUtils.saveCountMessageType(msg.getMessageType())) {
						unConfirmCount++;
					}
				}
			}
			// 离线消息
			List<String> list = bladeStringRedis.lRange(sessionDialog, 0, -1);
			resetSessionCount(unConfirmCount, list);
			if (list != null) {
				for (int i = list.size() - 1; i >= 0; i--) {
					try {
						bladeStringRedis.rPop(sessionDialog);
						String msgStr = list.get(i);
						ImMessage msg = JSONObject.parseObject(msgStr, ImMessage.class);
						if (msg.getFromType() == IMConstants.MSG_FROM_GROUP && !groupService.isGroupMember(msg.getFromId(), msg.getDestId())) {
							continue;
						}
						if (!MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
							continue;
						}
						bladeStringRedis.hSet("Offline:confirm_" + userId + "_seesion_" + key, msg.getMsgId(), msgStr);
						offlineMessage.add(msg);
						// 离线统计数量更新
						if (MessageUtils.saveCountMessageType(msg.getMessageType())) {
							msgManager.decrBySessionCount(userId, key);
						}
					} catch (Exception e) {
						// TODO: handle exception
						continue;
					}
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
			log.info("获取离线消息失败：" + e.getMessage());
		}
		return offlineMessage;
	}

	/***
	 * *获取会话离线未确认消息数量
	 * @param unConfirmCount
	 * @param list
	 * @return
	 */
	public Long resetSessionCount(Long unConfirmCount, List<String> list) {
		Long sessionCountTotal = 0L;
		try {
			// 离线未确认消息
			sessionCountTotal += unConfirmCount;
			// 离线消息
			if (list != null) {
				for (int i = list.size() - 1; i >= 0; i--) {
					try {
						String msgStr = list.get(i);
						ImMessage msg = JSONObject.parseObject(msgStr, ImMessage.class);
						if (!MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
							continue;
						}
						if (MessageUtils.saveCountMessageType(msg.getMessageType())) {
							sessionCountTotal++;
						}
					} catch (Exception e) {
						log.error(e.getMessage(), e);
						continue;
					}
				}
			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return sessionCountTotal;
	}

	/**
	 * 离线消息确认处理
	 *
	 * @param userId
	 */
	public void updateSessionMessage(long userId, long destId, int fromType, String msgId) {
		log.info("离线消息确认收到" + msgId);
		String key = destId + "-" + fromType;
		log.info("Offline:confirm_" + userId + "_seesion_" + key);
		String[] msgIds = msgId.split(",");
		if (msgIds.length > 0) {
			for (String id : msgIds) {
				bladeStringRedis.hDel("Offline:confirm_" + userId + "_seesion_" + key, id);
			}
		} else {
			bladeStringRedis.hDel("Offline:confirm_" + userId + "_seesion_" + key, msgId);
		}
	}

	/**
	 * *云存储消息
	 *
	 * @param msg
	 */
	public void saveCloudMessage(ImMessage msg) {
		try {
			Integer messageType = msg.getMessageType();
			if (MessageUtils.saveOfflineMessageType(messageType)) {
				producerManger.sendStoreMsgToCloud(msg);
			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
	}

	/**
	 * 发送好友上线通知
	 *
	 * @param userId
	 * @param device
	 */
	public void sendOnlineNotice(long userId, int device) {
		producerManger.sendOnlineMsg(userId, device);
	}


	/**
	 * 发送好友离线通知
	 *
	 * @param userId
	 * @param device
	 */
	public void sendOfflineNotice(long userId, int device) {
		producerManger.sendOfflineMsg(userId, device);
	}


	/**
	 * 推送已读离线消息
	 */
	public void pushOfflineReadMsg(SocketIOClient client, long userId) {
		if (messageConfig.isEnabledNewOfflineReadQueue()) {
			pushOfflineReadMsgNew(client, userId);
		} else {
			pushOfflineReadMsgOld(client, userId);
		}
	}

	public void pushOfflineReadMsgOld(SocketIOClient client, long userId) {
		Set<String> keys = msgManager.getOfflineReadSessionList(userId, messageConfig.getOfflineReadQueueScanCount());
		for (String key: keys) {
			asyncTaskExecutor.execute(() -> {
				Long destId = Long.parseLong(key.substring(key.lastIndexOf(":") + 1));
				log.info("開始推送{}离线未读消息==={}", userId, destId);
				List<String> offlineReadMsgList = msgManager.getOfflineReadMsgList(key);
				ImMessage imMessage = new ImMessage();
				imMessage.setFromId(userId);
				imMessage.setFromType(IMConstants.MSG_FROM_P2P);
				imMessage.setMessageType(IMConstants.MSG_TYPE_UPDATE_READ_STATE);
				imMessage.setDestId(destId);
				imMessage.setMsgId(StringUtil.randomUUID());
				imMessage.setSendTime(System.currentTimeMillis());
				String content = JSONObject.toJSONString(offlineReadMsgList);
				imMessage.setContent(content);
				client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
					@Override
					public void onSuccess(String result) {
						log.info("{}接收{}离线未读消息数量成功=={}", userId, destId, JSONObject.toJSONString(imMessage));
						msgManager.removeOfflineReadMsg(userId,destId);
					}
				}, encryptUtil.encrypt(JSONObject.toJSONString(imMessage), imSocketConfig.getChatSecretKey()));
			});
		}
	}

	public void pushOfflineReadMsgNew(SocketIOClient client, long userId) {
		Set<String> offlineReadSessionList = msgManager.getOfflineReadSessionList(userId);
		offlineReadSessionList.parallelStream().forEach(item -> {
			Long destId = Long.parseLong(item);
			log.info("開始推送{}离线未读消息==={}", userId, destId);
			List<String> offlineReadMsgList = msgManager.getOfflineReadMsgList(userId, destId);
			ImMessage imMessage = new ImMessage();
			imMessage.setFromId(userId);
			imMessage.setFromType(IMConstants.MSG_FROM_P2P);
			imMessage.setMessageType(IMConstants.MSG_TYPE_UPDATE_READ_STATE);
			imMessage.setDestId(destId);
			imMessage.setMsgId(StringUtil.randomUUID());
			imMessage.setSendTime(System.currentTimeMillis());
			String content = JSONObject.toJSONString(offlineReadMsgList);
			imMessage.setContent(content);
			client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
				@Override
				public void onSuccess(String result) {
					log.info("{}接收{}离线未读消息数量成功=={}", userId, destId, JSONObject.toJSONString(imMessage));
					msgManager.removeOfflineReadMsg(userId,destId);
				}
			}, encryptUtil.encrypt(JSONObject.toJSONString(imMessage), imSocketConfig.getChatSecretKey()));
		});
	}


	/**
	 * 推送撤回离线消息
	 */
	public void pushOfflineReBackMsg(SocketIOClient client, long userId) {
		Long length = msgManager.getOfflineReBackMsgListLength(userId);
		if (length == 0) {
			return;
		}
		log.info("推送离线撤回消息");
		while (length > 0) {
			String msg = msgManager.removeOfflineReBackMsg(userId);
			client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
				@Override
				public void onSuccess(String result) {
					log.info("{}接收离线撤回消息成功=={}", userId, msg);
				}
			}, encryptUtil.encrypt(msg, imSocketConfig.getChatSecretKey()));
			length--;
		}
	}
}
