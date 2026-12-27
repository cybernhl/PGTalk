package org.springblade.im.connnection.mq.consumer.offline;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.friend.model.FriendEnum;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.cache.msg.SystemNoticeCacheManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.common.tool.enums.SystemNoticeType;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.connnection.common.OfflineVoiceVideoHandler;
import org.springblade.im.connnection.mq.ProducerManger;
import org.springblade.im.connnection.service.announcement.AnnouncementService;
import org.springblade.im.connnection.service.friend.FriendService;
import org.springblade.im.connnection.service.group.GroupService;
import org.springblade.im.connnection.service.push.PushService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 離線處理
 *
 * @author Tyd
 * @date 2022/02/25 17:50
 */
@Slf4j
@Component
public class OfflineMessageHandle {

    @Autowired
    private MsgManager msgManager;

    @Autowired
    private PushService pushService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private OfflineVoiceVideoHandler offlineVoiceVideoHandler;

	@Autowired
	private FriendService friendService;

	@Autowired
	private GroupService groupService;

	@Autowired
	private AnnouncementService announcementService;

	@Autowired
	private SystemNoticeCacheManager systemNoticeCacheManager;

    /**
     * 離線處理
     * @param userId
     * @param msg
     */
    public void offlineMessageProcessing(long userId, ImMessage msg) {
        if (msg.getMessageType() == IMConstants.MSG_TYPE_REBACK) {
            msgManager.addOfflineReBackMsg(userId, JSONObject.toJSONString(msg));
            return;
        }
        if (msg.getMessageType() == IMConstants.MSG_TYPE_READED) {
            String content = msg.getContent();
			List<JSONObject> list = JSONObject.parseArray(content, JSONObject.class);
			List<String> msgIds = list.parallelStream().map(jsonObject -> jsonObject.getString("id")).collect(Collectors.toList());
			msgManager.addOfflineReadMsg(userId, msg.getFromId(), msgIds);
            return;
        }
        if (MessageUtils.isVoiceCalls(msg.getMessageType()) || MessageUtils.isMultipleVoiceCalls(msg.getMessageType())) {
            if (!offlineVoiceVideoHandler.handlingOfflineVoiceAndVideo(userId, msg)) {
                return;
            }
        }
		if (IMConstants.MSG_FROM_GROUP == msg.getFromType() && IMConstants.MSG_TYPE_EMOJI_YUN == msg.getMessageType() && (msg.getContent().contains("aiteId") || (msg.getContent().contains("aiteGroupId") && msg.getContent().contains("aiteGroupCreaterId")))) {
			JSONObject content = JSON.parseObject(msg.getContent());
			List<Long> atUserIdList = Lists.newArrayList();
			boolean isAtAll = false;
			if (content.containsKey("aiteGroupId") && content.containsKey("aiteGroupCreaterId")) {
				isAtAll = true;
			} else if (content.containsKey("aiteId")) {
				JSONArray aiteId = content.getJSONArray("aiteId");
				if (aiteId.size() > 0) {
					atUserIdList = aiteId.toJavaList(Long.class);
				}
			}
			if (isAtAll || atUserIdList.contains(userId)) {
				msgManager.addGroupAtUser(userId, msg.getDestId(), msg.getMsgId());
			}
		}
		if (checkOfflineNotice(userId, msg)) {
			log.info("用戶：{},不在線轉離線推送,消息：{}", userId, Func.toJson(msg));
			producerManger.sendNotice(userId, msg, pushService.getPushCustom(msg));
		}
	}

	/**
	 * 校驗是否發送離線通知
	 * @param userId
	 * @param msg
	 * @return
	 */
	public boolean checkOfflineNotice(Long userId, ImMessage msg) {
		Integer fromType = msg.getFromType();
		if (fromType == IMConstants.MSG_FROM_P2P) {
			FriendEnum friendEnum = friendService.friendCheck(msg.getFromId(), msg.getDestId());
			if (friendEnum == FriendEnum.RECEIVE) {
				return true;
			}
			return false;
		}
		if (fromType == IMConstants.MSG_FROM_GROUP) {
			boolean receiveTip = groupService.isReceiveTip(userId, msg.getDestId());
			if (receiveTip) {
				return true;
			}
			return false;
		}
		if (fromType == IMConstants.MSG_FROM_OFFICIAL) {
			return announcementService.getAnnouncementSubscriptionStatus(userId, AnnouncementType.PGTalk官方.getType());
		}
		if (fromType == IMConstants.MSG_FROM_ANNOUNCEMENT) {
			return announcementService.getAnnouncementSubscriptionStatus(userId, chooseAnnouncementType(msg.getFromId()));
		}
		if (fromType == IMConstants.MSG_FROM_SYS && isExistDoNotDisturb(msg.getMessageType())) {
			return systemNoticeDoNotDisturb(userId, msg.getMessageType());
		}
		return true;
	}

	/**
	 * 公告類型
	 * @param userId
	 * @return
	 */
	private int chooseAnnouncementType(Long userId) {
		if (userId == IMConstants.SYSTEM_ANNOUNCEMENT_ID) {
			return AnnouncementType.系統公告.getType();
		} else if (userId == IMConstants.BUSINESS_ANNOUNCEMENT_ID) {
			return AnnouncementType.商家公告.getType();
		} else if (userId == IMConstants.NEWS_ANNOUNCEMENT_ID) {
			return AnnouncementType.PG新聞.getType();
		} else if (userId == IMConstants.HOT_NEWS_ANNOUNCEMENT_ID) {
			return AnnouncementType.熱門訊息.getType();
		} else if (userId == IMConstants.MOVIE_ANNOUNCEMENT_ID) {
			return AnnouncementType.PGTV公告.getType();
		}
		return AnnouncementType.PGTalk官方.getType();
	}

	/**
	 * 有勿擾功能
	 * @param messageType
	 * @return
	 */
	private static boolean isExistDoNotDisturb(int messageType) {
		Set<Integer> set = new HashSet<Integer>() {{
			add(IMConstants.MSG_TYPE_LIVE_OPEN_ROOM);
		}};
		return set.contains(messageType);
	}

	/**
	 * 系統通知勿擾狀態
	 * @param userId
	 * @param messageType
	 * @return
	 */
	private boolean systemNoticeDoNotDisturb(Long userId, Integer messageType) {
		SystemNoticeType systemNoticeType = null;
		if (messageType == IMConstants.MSG_TYPE_LIVE_OPEN_ROOM) {
			systemNoticeType = SystemNoticeType.開播通知;
		}
		if (Func.isEmpty(systemNoticeType)) {
			return true;
		}
		return systemNoticeCacheManager.getSystemNoticeReceiveStatus(userId, systemNoticeType.getType());
	}
}
