package org.springblade.im.common.tool.utils;

import lombok.extern.slf4j.Slf4j;
import org.springblade.im.common.tool.consant.IMConstants;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 消息工具类
 *
 * @author Tyd
 * @date 2020/07/13 19:34
 */
@Slf4j
public class MessageUtils {

	/**
	 * 检测需要离线推送类型
	 *
	 * @param messageType
	 * @return 需要 返回 true 不需要返回 false
	 */
	public static boolean offlineNoticeType(int messageType) {
		Integer[] types = {
			IMConstants.MSG_TYPE_IMG,
			IMConstants.MSG_TYPE_FILE,
			IMConstants.MSG_TYPE_VOICE,
			IMConstants.MSG_TYPE_RED_PACKET,
			IMConstants.MSG_TYPE_TRANSFER,
			IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE,
			IMConstants.MSG_TYPE_TRANSFER_REC,
			IMConstants.MSG_TYPE_TRANSFER_BACK,
			IMConstants.MSG_TYPE_REDPACKET_BACK,
			IMConstants.MSG_TYPE_SEND_CARD,
			IMConstants.MSG_TYPE_SEND_LOCATION,
			IMConstants.MSG_TYPE_SEND_VIDEO,
			IMConstants.MSG_TYPE_HEARTBEAT,
			IMConstants.MSG_TYPE_EMOJI_YUN,
			IMConstants.MSG_TYPE_REC_MONEY,
			IMConstants.MSG_TYPE_AA_RECEIVE,
			IMConstants.MESSAGE_PUBLIC_ARTICLE,
			IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST,
			IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST,
			IMConstants.AUDIO_VIDEO_START,
			IMConstants.AUDIO_VIDEO_164,
			IMConstants.AUDIO_VIDEO_166,
			IMConstants.MSG_TYPE_FRIEND_REQ,
			IMConstants.MSG_TYPE_INVITE_GROUP,
			IMConstants.NOTICE_OF_GROUP_OUT,
			IMConstants.MSG_TYPE_RECHARGE_MONEY,
			IMConstants.MSG_TYPE_GROUP_TRANS_ME,
			IMConstants.MSG_TYPE_GROUP_TRANS_AGREE,
			IMConstants.MSG_TYPE_GROUP_TRANS_UNAGREE,
			IMConstants.MESSAGE_GROUP_QRCODE_YAOQING,
			IMConstants.MESSAGE_GROUP_ADD_APPLY,
			IMConstants.NOTICE_OF_GROUP_REQUEST_YES,
			IMConstants.NOTICE_OF_GROUP_REQUEST_NO,
			IMConstants.MSG_TYPE_RED_FINISHED,
			IMConstants.MSG_TYPE_REAL_AUTH,
			IMConstants.MSG_TYPE_BANK_CARD,
			IMConstants.MSG_TYPE_GROUP_DISMISS,
			IMConstants.MESSAGE_TYPE_NEW_ANNOUNCEMENT,
			IMConstants.MSG_TYPE_LIVE_OPEN_ROOM,
			IMConstants.MSG_TYPE_CONSUME_NOTICE,
			IMConstants.UPDATE_LIVE_STATUS,
			IMConstants.MSG_TYPE_VOICE_RECOMMEND,
			IMConstants.MSG_TYPE_VOICE_STATUS,
			IMConstants.MSG_TYPE_VOICE_TEXT,
			IMConstants.MSG_TYPE_VOICE_IMAGE,
			IMConstants.MSG_TYPE_VOICE_VOICE,
			IMConstants.MSG_TYPE_VOICE_RECEIVE,
			IMConstants.MSG_TYPE_VOICE_PAYMENT,
			IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST,
			IMConstants.VOICE_TO_MESSAGE_TYPE_VIDEO_REQUEST,
			IMConstants.MSG_TYPE_LIVE_SHARE,
			IMConstants.MSG_TYPE_CREDIT_CARD_CONSUMER,
			IMConstants.MSG_TYPE_DELIVERY_CONSUMER,
			IMConstants.MSG_TYPE_MOVIE_CONSUMER,
			IMConstants.MSG_TYPE_DELIVERY_STATUS,
			IMConstants.MSG_TYPE_VOICE_PASTE,  //
			IMConstants.MSG_TYPE_LIVE_LIFE, //life
			IMConstants.MSG_TYPE_CALL_TAXI_STATUS, //叫車服務狀態變更
			IMConstants.MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE,
			IMConstants.MSG_TYPE_FRIEND_APPLY_PASS_NOTICE,
			IMConstants.MSG_TYPE_LIVE_PLAY_BACK_LIFE,
		};
		Set<Integer> set = new HashSet<>(Arrays.asList(types));
		return set.contains(messageType);
	}

	public static boolean p2pMessageType(int messageType) {
		Integer[] types = {
			IMConstants.MSG_TYPE_IMG,//图片
			IMConstants.MSG_TYPE_FILE,//文件
			IMConstants.MSG_TYPE_VOICE,//离线语音
			IMConstants.MSG_TYPE_RED_PACKET,//有红包
			IMConstants.MSG_TYPE_TRANSFER,//有人转账给我，接受转账
			IMConstants.MSG_TYPE_SEND_CARD,//发送名片
			IMConstants.MSG_TYPE_SEND_LOCATION,//位置信息
			IMConstants.MSG_TYPE_SEND_VIDEO,//小视频
			IMConstants.MSG_TYPE_HEARTBEAT,//阅后即焚
			IMConstants.MSG_TYPE_EMOJI_YUN,//表情云消息 包含文本内容
			IMConstants.MSG_TYPE_AA_RECEIVE,//有人发起AA收款
			IMConstants.MESSAGE_PUBLIC_ARTICLE,//图文消息
			IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST,//有人向你发起音频通话
			IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST,//有人向你发起视频通话
			IMConstants.AUDIO_VIDEO_START,
			IMConstants.AUDIO_VIDEO_164,
			IMConstants.MESSAGE_GROUP_QRCODE_YAOQING,// 群邀请
			IMConstants.MSG_TYPE_LIVE_SHARE,
			IMConstants.MSG_TYPE_VOICE_PASTE,  //
			IMConstants.MSG_TYPE_LIVE_LIFE,  ///
			IMConstants.MSG_TYPE_TRANSFER_BACK, // 转账退回
			IMConstants.MSG_TYPE_REDPACKET_BACK, // 红包退回
			IMConstants.MSG_TYPE_TRANSFER_REC, // 确认转账
			IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE, // 红包领取
			IMConstants.MSG_TYPE_RED_FINISHED, // 红包被抢光
			IMConstants.MSG_TYPE_LIVE_PLAY_BACK_LIFE,
		};
		Set<Integer> set = new HashSet<>(Arrays.asList(types));
		return set.contains(messageType);
	}



	/**
	 * 检测需要累计到离线统计的消息
	 *
	 * @param messageType
	 * @return 需要 返回 true 不需要返回 false
	 */
	public static boolean saveCountMessageType(int messageType) {
		Integer[] array = {
			IMConstants.MSG_TYPE_IMG,
			IMConstants.MSG_TYPE_FILE,
			IMConstants.MSG_TYPE_VOICE,
			IMConstants.MSG_TYPE_RED_PACKET,
			IMConstants.MSG_TYPE_TRANSFER,
			IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE,
			IMConstants.MSG_TYPE_RED_FINISHED,
			IMConstants.MSG_TYPE_TRANSFER_REC,
			IMConstants.MSG_TYPE_TRANSFER_BACK,
			IMConstants.MSG_TYPE_REDPACKET_BACK,
			IMConstants.MSG_TYPE_SEND_CARD,
			IMConstants.MSG_TYPE_SEND_LOCATION,
			IMConstants.MSG_TYPE_SEND_VIDEO,
			IMConstants.MSG_TYPE_HEARTBEAT,
			IMConstants.MSG_TYPE_EMOJI_YUN,
			IMConstants.MSG_TYPE_AA_RECEIVE,
			IMConstants.MESSAGE_PUBLIC_ARTICLE,
			IMConstants.AUDIO_VIDEO_START,
			IMConstants.AUDIO_VIDEO_166,
			IMConstants.HANG_UP_THE_CALL,
			IMConstants.MESSAGE_GROUP_QRCODE_YAOQING,
			IMConstants.VOICE_HANG_UP_THE_CALL,
			IMConstants.VOICE_BUSY,
			IMConstants.MSG_TYPE_LIVE_SHARE,
			IMConstants.MSG_TYPE_VOICE_PASTE,  //
			IMConstants.MSG_TYPE_LIVE_LIFE,  ///
			IMConstants.MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE,
			IMConstants.MSG_TYPE_FRIEND_APPLY_PASS_NOTICE,  ///
			IMConstants.MSG_TYPE_LIVE_PLAY_BACK_LIFE,
		};
		Set<Integer> set = new HashSet<>(Arrays.asList(array));
		return set.contains(messageType);
	}

	/**
	 * 检测是否存储离线消息
	 *
	 * @param messageType 消息类型
	 * @return 存储返回true  不存储返回 false
	 */
	public static boolean saveOfflineMessageType(int messageType) {
		Integer[] need = {
			IMConstants.MSG_TYPE_IMG,
			IMConstants.MSG_TYPE_FILE,
			IMConstants.MSG_TYPE_READY,
			IMConstants.MSG_TYPE_TEXT,
//                IMConstants.MSG_TYPE_JOIN_GROUP,
//                IMConstants.MSG_TYPE_QUIT_GROUP,
			IMConstants.MSG_TYPE_INVITE_GROUP,
			IMConstants.MSG_TYPE_FRIEND_REQ,
			IMConstants.MSG_TYPE_GROUP_REQ,
			IMConstants.MSG_TYPE_ACCEPT_GROUP,
			IMConstants.MSG_TYPE_VOICE,
			IMConstants.MSG_TYPE_RED_PACKET,
			IMConstants.MSG_TYPE_TRANSFER,
			IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE,
			IMConstants.MSG_TYPE_TRANSFER_REC,
			IMConstants.MSG_TYPE_TRANSFER_BACK,
			IMConstants.MSG_TYPE_REDPACKET_BACK,
			IMConstants.MSG_TYPE_SEND_CARD,
			IMConstants.MSG_TYPE_SEND_LOCATION,
			IMConstants.MSG_TYPE_SEND_VIDEO,
			IMConstants.MSG_TYPE_HEARTBEAT,
			IMConstants.MSG_TYPE_REBACK,
			IMConstants.MSG_TYPE_READED,
			IMConstants.MSG_TYPE_EMOJI_YUN,
			IMConstants.MSG_TYPE_AT,
			IMConstants.MSG_TYPE_NEW_FEED,
			IMConstants.MSG_TYPE_REFER_FEED,
			IMConstants.MSG_TYPE_REFER_PRAISE,
			IMConstants.MSG_TYPE_REC_MONEY,
			IMConstants.MSG_TYPE_AA_RECEIVE,
			IMConstants.MSG_TYPE_CALL_OFFER,
			IMConstants.MSG_TYPE_CALL_ANSWER,
			IMConstants.MSG_TYPE_CALL_ICE,
			IMConstants.MSG_TYPE_GROUP_TRANS_ME,
			IMConstants.MSG_TYPE_GROUP_TRANS_AGREE,
			IMConstants.MSG_TYPE_GROUP_TRANS_UNAGREE,
			IMConstants.MESSAGE_GROUP_ADD_APPLY,
			IMConstants.NOTICE_OF_GROUP_REQUEST_YES,
			IMConstants.NOTICE_OF_GROUP_REQUEST_NO,
			IMConstants.YAOYIYAO_SAY_HELLO,
			IMConstants.MESSAGE_TIP_NOTICE,
			IMConstants.MESSAGE_PUBLIC_ARTICLE,
			IMConstants.MESSAGE_GROUP_OWNER_ZHEN,
			IMConstants.MSG_TYPE_RECHARGE_MONEY,
			IMConstants.HANG_UP_THE_CALL,
			IMConstants.AUDIO_VIDEO_START,
			IMConstants.AUDIO_VIDEO_166,
			IMConstants.MESSAGE_GROUP_QRCODE_YAOQING,
			IMConstants.MSG_TYPE_RED_FINISHED,
			IMConstants.MSG_TYPE_REAL_AUTH,
			IMConstants.MSG_TYPE_BANK_CARD,
			IMConstants.MSG_TYPE_GROUP_DISMISS,
			IMConstants.NOTICE_OF_GROUP_OUT,
			IMConstants.MSG_TYPE_CONSUME_NOTICE,
			IMConstants.UPDATE_LIVE_STATUS,
			IMConstants.MSG_TYPE_VOICE_RECOMMEND,
			IMConstants.MSG_TYPE_VOICE_STATUS,
			IMConstants.MSG_TYPE_LIVE_OPEN_ROOM,
			IMConstants.VOICE_HANG_UP_THE_CALL,
			IMConstants.MSG_TYPE_VOICE_RECEIVE,
			IMConstants.MSG_TYPE_VOICE_PAYMENT,
			IMConstants.MESSAGE_GROUP_FORBIDDEN,
			IMConstants.MESSAGE_GROUP_FORBIDDEN_CANCEL,
			IMConstants.VOICE_BUSY,
			IMConstants.MSG_TYPE_LIVE_SHARE,
			IMConstants.MSG_TYPE_CREDIT_CARD_CONSUMER,
			IMConstants.MSG_TYPE_DELIVERY_CONSUMER,
			IMConstants.MSG_TYPE_MOVIE_CONSUMER,
			IMConstants.MSG_TYPE_DELIVERY_STATUS,
			IMConstants.MSG_TYPE_VOICE_PASTE,  //
			IMConstants.MSG_TYPE_LIVE_LIFE, ///
			IMConstants.MSG_TYPE_CALL_TAXI_STATUS, //叫車服務狀態變更
			IMConstants.MSG_TYPE_BUY_DIAMOND,
			IMConstants.MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE,
			IMConstants.MSG_TYPE_DELETE_FEED_NOTICE,
			IMConstants.MSG_TYPE_DELETE_COMMENT_NOTICE,
			IMConstants.MSG_TYPE_FRIEND_APPLY_PASS_NOTICE,
			IMConstants.MSG_TYPE_REGISTER_ACTIVITY,
			IMConstants.MSG_TYPE_PG_PAY_CONSUME_NOTICE,
			IMConstants.MSG_TYPE_PAYMENT_CODE_CONSUME_NOTICE,
			IMConstants.MSG_TYPE_RECHARGE_CODE_SUCCESS_NOTICE,
			IMConstants.MSG_TYPE_LIVE_PLAY_BACK_LIFE,
			IMConstants.MSG_TYPE_PG_PAY_CONSUME_REFUND_NOTICE,
		};
		Set<Integer> setNeed = new HashSet<Integer>(Arrays.asList(need));
		return setNeed.contains(messageType);
	}

	/**
	 * 检测是否为同步消息
	 *
	 * @param messageType 消息类型
	 * @return 同步返回true  不同步返回 false
	 */
	public static boolean messageSysn(int messageType) {
		Integer[] types = {
			IMConstants.MSG_TYPE_NEW_FEED,
			IMConstants.MSG_TYPE_REFER_FEED,
			IMConstants.MSG_TYPE_REFER_PRAISE,
			IMConstants.MSG_TYPE_QR_TRANSFER,
			IMConstants.MSG_TYPE_CALL_VOICE_FROM,
			IMConstants.MSG_TYPE_CALL_VOICE_AS,
			IMConstants.MSG_TYPE_CALL_ICE,
			IMConstants.YAOYIYAO_SAY_HELLO,
			69,
			IMConstants.TO_MESSAGE_TYPE_ANNOUNCEMENT,
			IMConstants.TO_MESSAGE_TYPE_ANNOUNCEMENT_HISTORY,
			IMConstants.MSG_TYPE_RECHARGE_MONEY,
			IMConstants.MSG_TYPE_OTHER_DEVICE_ONLINE,
			IMConstants.MSG_TYPE_OTHER_DEVICE_OFFLINE,
			IMConstants.MSG_TYPE_SYSN_HANDLE,
			IMConstants.MESSAGE_OFFLINE_TOTAL,
			IMConstants.MESSAGE_OFFLINE_GET,
			IMConstants.MESSAGE_OFFLINE_GET_LIST,
			IMConstants.MESSAGE_OFFLINE_GET_YES,
			IMConstants.MSG_TYPE_CONSUME_NOTICE,
			IMConstants.MSG_TYPE_VOICE_RECEIVE,
			IMConstants.MSG_TYPE_VOICE_PAYMENT,
			IMConstants.MSG_TYPE_VOICE_PASTE,  //
			IMConstants.MSG_TYPE_DELETE_FEED_NOTICE,
			IMConstants.MSG_TYPE_DELETE_COMMENT_NOTICE,
		};
		Set<Integer> set = new HashSet<Integer>(Arrays.asList(types));
		return !set.contains(messageType);
	}

	/**
	 * 检测是否保存消息
	 *
	 * @param messageType 消息类型
	 * @return 保存返回true, 不保存
	 */
	public static boolean messageSaveType(int messageType) {
		Integer[] need = {
			IMConstants.MSG_TYPE_READY,
			IMConstants.MSG_TYPE_TEXT,
			IMConstants.MSG_TYPE_IMG,
			IMConstants.MSG_TYPE_FILE,
//                IMConstants.MSG_TYPE_JOIN_GROUP,
//                IMConstants.MSG_TYPE_QUIT_GROUP,
			IMConstants.MSG_TYPE_INVITE_GROUP,
			IMConstants.MSG_TYPE_FRIEND_REQ,
			IMConstants.MSG_TYPE_GROUP_REQ,
			IMConstants.MSG_TYPE_ACCEPT_GROUP,
			IMConstants.MSG_TYPE_VOICE,
			IMConstants.MSG_TYPE_RED_PACKET,
			IMConstants.MSG_TYPE_TRANSFER,
			IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE,
			IMConstants.MSG_TYPE_TRANSFER_REC,
			IMConstants.MSG_TYPE_TRANSFER_BACK,
			IMConstants.MSG_TYPE_REDPACKET_BACK,
			IMConstants.MSG_TYPE_RED_FINISHED,
			IMConstants.MSG_TYPE_SEND_CARD,
			IMConstants.MSG_TYPE_SEND_LOCATION,
			IMConstants.MSG_TYPE_SEND_VIDEO,
			IMConstants.MSG_TYPE_HEARTBEAT,
			IMConstants.MSG_TYPE_REBACK,
			IMConstants.MSG_TYPE_EMOJI_YUN,
			IMConstants.MSG_TYPE_AT,
			IMConstants.MSG_TYPE_NEW_FEED,
			IMConstants.MSG_TYPE_REFER_FEED,
			IMConstants.MSG_TYPE_REFER_PRAISE,
			IMConstants.MSG_TYPE_REC_MONEY,
			IMConstants.MSG_TYPE_AA_RECEIVE,
			IMConstants.MSG_TYPE_CALL_OFFER,
			IMConstants.MSG_TYPE_CALL_ANSWER,
			IMConstants.MSG_TYPE_CALL_ICE,
			IMConstants.MSG_TYPE_GROUP_TRANS_ME,
			IMConstants.MSG_TYPE_GROUP_TRANS_AGREE,
			IMConstants.MSG_TYPE_GROUP_TRANS_UNAGREE,
			IMConstants.MESSAGE_GROUP_ADD_APPLY,
			IMConstants.NOTICE_OF_GROUP_REQUEST_YES,
			IMConstants.NOTICE_OF_GROUP_REQUEST_NO,
			IMConstants.YAOYIYAO_SAY_HELLO,
			IMConstants.MESSAGE_TIP_NOTICE,
			IMConstants.MESSAGE_PUBLIC_ARTICLE,
			IMConstants.MESSAGE_GROUP_OWNER_ZHEN,
			IMConstants.MSG_TYPE_RECHARGE_MONEY,
			IMConstants.HANG_UP_THE_CALL,
			IMConstants.AUDIO_VIDEO_START,
			IMConstants.AUDIO_VIDEO_166,
			IMConstants.MESSAGE_GROUP_QRCODE_YAOQING,
			IMConstants.MSG_TYPE_CONSUME_NOTICE,
			IMConstants.VOICE_HANG_UP_THE_CALL,
			IMConstants.MSG_TYPE_VOICE_RECEIVE,
			IMConstants.MSG_TYPE_VOICE_PAYMENT,
			IMConstants.VOICE_BUSY,
			IMConstants.MSG_TYPE_LIVE_SHARE,
			IMConstants.MSG_TYPE_VOICE_PASTE,  //
			IMConstants.MSG_TYPE_LIVE_LIFE,
			IMConstants.MSG_TYPE_BUY_DIAMOND,
			IMConstants.MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE,
			IMConstants.MSG_TYPE_DELETE_FEED_NOTICE,
			IMConstants.MSG_TYPE_DELETE_COMMENT_NOTICE,
			IMConstants.MSG_TYPE_FRIEND_APPLY_PASS_NOTICE,
			IMConstants.MSG_TYPE_REGISTER_ACTIVITY,
			IMConstants.MSG_TYPE_PG_PAY_CONSUME_NOTICE,
			IMConstants.MSG_TYPE_PAYMENT_CODE_CONSUME_NOTICE,
			IMConstants.MSG_TYPE_RECHARGE_CODE_SUCCESS_NOTICE,
			IMConstants.MSG_TYPE_LIVE_PLAY_BACK_LIFE,
			IMConstants.MSG_TYPE_PG_PAY_CONSUME_REFUND_NOTICE,
		};
		Set<Integer> setNeed = new HashSet<Integer>(Arrays.asList(need));
		return setNeed.contains(messageType);
	}

	/**
	 * 群组系统消息
	 *
	 * @param messageType
	 * @return
	 */
	public static boolean sysGroupMessageType(int messageType) {
		Integer[] types = {
			IMConstants.MSG_TYPE_JOIN_GROUP,
			IMConstants.MSG_TYPE_QUIT_GROUP,
			IMConstants.MSG_TYPE_MODIFY_GROUP,
			IMConstants.MSG_TYPE_MODIFY_GROUP_COMMENT,
			IMConstants.MSG_TYPE_CALL_OFFER,
			IMConstants.MSG_TYPE_CALL_ANSWER,
			IMConstants.MSG_TYPE_CHANGE_GROUP_HEAD,
			IMConstants.MSG_TYPE_GROUP_DISMISS,
			IMConstants.MSG_TYPE_GROUP_TRANS_AGREE,
			IMConstants.MSG_TYPE_GROUP_SET_MANAGER,
			IMConstants.MSG_TYPE_GROUP_BRIFE,
			IMConstants.NOTICE_OF_GROUP_OUT,
			IMConstants.MESSAGE_GROUP_FORBIDDEN,
			IMConstants.MESSAGE_GROUP_FORBIDDEN_CANCEL,
		};
		Set<Integer> set = new HashSet<>(Arrays.asList(types));
		return set.contains(messageType);
	}

	/**
	 * 检测是否存储离线通知
	 * @param messageType 消息类型
	 * @return 是否存储
	 */
	public static boolean saveOfflineNoticeType(int messageType) {
		Set<Integer> set = new HashSet<Integer>() {{
			add(IMConstants.MSG_TYPE_ONLINE);
			add(IMConstants.MSG_TYPE_OFFLINE);
			add(IMConstants.MSG_TYPE_OTHER_LOGIN);
			add(IMConstants.MSG_TYPE_JOIN_GROUP);
			add(IMConstants.MSG_TYPE_QUIT_GROUP);
		}};
		return !set.contains(messageType);
	}

	/**
	 * 语音通话消息
	 * @param messageType
	 * @return
	 */
	public static boolean isVoiceCalls(int messageType) {
		Set<Integer> set = new HashSet<Integer>() {{
			add(IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST);
			add(IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST);
			add(IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST);
			add(IMConstants.VOICE_TO_MESSAGE_TYPE_VIDEO_REQUEST);
		}};
		return set.contains(messageType);
	}

	/**
	 * 多人语音通话消息
	 * @param messageType
	 * @return
	 */
	public static boolean isMultipleVoiceCalls(int messageType) {
		Set<Integer> set = new HashSet<Integer>() {{
			add(IMConstants.AUDIO_VIDEO_START);
			add(IMConstants.AUDIO_VIDEO_164);
		}};
		return set.contains(messageType);
	}
}
