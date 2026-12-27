package org.springblade.common.cache.constant;


/**
 * @author Tyd
 * @date 2020/07/27 17:38
 */
public class RedisConstant {

	/**
	 * key: session_userId
	 * value: list[key=(fromId-fromType),value=msgId]
	 */
	public static final String SESSIONS_ = "sessions_";

	/**
	 * 同步已读消息到APP
	 */
	public static final String SYNC_ = "sync_";

	/**
	 * 在線消息
	 */
	public static final String ONLINE_SESSIONS = "OnlineSessions:";

	/**
	 * session 消息明细
	 * key: (session_msg_belongUserId_fromId_fromType)
	 * value: (messageObj)
	 */
	public static final String SESSIONS_MSG_ = "sessions_msg_";

	/**
	 * 待确认消息队列
	 */
	public static final String MSG_CONFIRM = "msg_confirm_";

	/**
	 * 离线公告
	 */
	public static final String OFFLINE_NOTICE = "Offline:notice_";

	/**
	 * 已读消息队列
	 */
	public static final String READ_MSG_OFFLINE = "Read_Msg_Offline:";

	/**
	 * 已读消息用戶隊列
	 * key: Read_Msg_Offline_Count:userId
	 * value: set[destId]
	 */
	public static final String READ_MSG_OFFLINE_USER = "Read_Msg_Offline_User:";

	/**
	 * 离线推送
	 */
	public static final String OFFLINE_NOTICE_MSG = "Offline:notice_msg_";

	/**
	 * 撤回消息队列
	 */
	public static final String RE_BACK_MSG_OFFLINE = "Re_Back_Msg_Offline:";

	/**
	 * 新消息
	 * key: new_msg
	 * value: list<消息明细 -> SESSIONS_MSG_>
	 */
	public static final String NEW_MSG = "new_msg";

	/**
	 * 交互憑證
	 */
	public static final String APP_TOKEN = "appToken_";

	public static final String WEB_TOKEN = "webToken_";

	/**
	 * 用户 IP(user_ip_ + ip + port)
	 */
	private static final String USER_IP_ = "user_ip_";

	public static final String ANNOUNCEMENT = "AnnouncementCache:Announcement_";

	public static final String OFFLINE_ANNOUNCEMENT = "AnnouncementOfflineNewCache:Announcement_";

	public static final String OFFLINE_ACTIVITY = "ActivityOfflineNewCache:Activity_";

	public static final String ACTIVITY = "ActivityCache:Activity_";

	public static final String OFFLINE_CONFIRM = "Offline:confirm_";

	public static final String SERVER_DATA = "Server:Node";

	public static final String CHANNEL_SERVER = "Channel:Server";

	public static final String USER_FRIENDS = "UserFriends:";

	public static final String FRIENDS_RELATION = "FriendsCache:";

	public static final String SERVICE_ACCOUNT = "ServiceAccount";

	public static final String SERVICE_ACCOUNT_CONFIG = "ServiceAccountConfig:";

	public static final String THIRD_AUTH = "ThirdAuth:";

	public static final String THIRD_AUTH_ACCESS_TOKEN = "ThirdAuthAccessToken:";

	public static final String THIRD_AUTH_REFRESH_TOKEN = "ThirdAuthRefreshToken:";

	public static final String APPLICATION_DOMAIN = "ApplicationDomain";

	public static final String USER_LANGUAGE_CONFIG = "UserLanguageConfig";

	public static final String PAY_PWD_ERROR_COUNT = "PayPwdErrorCount:";

	public static final String LOGIN_PWD_ERROR_COUNT = "LoginPwdErrorCount:";


	/**
	 * 登录统计 小时
	 */
	public static final String LOGIN_COUNT_HOUR = "LoginCountByHour:";

	/**
	 * 登录统计 天
	 */
	public static final String LOGIN_COUNT_DAY = "LoginCountByDay:";

	public static final String LOGIN_INFO = "loginInfo";

	public static final String WEB_AUTH_CODE = "WebAuthCode:";

	public static final String WEB_PAY_CODE = "WebPayCode:";

	public static final String WEB_PAY_AUTH = "WebPayAuth:";

	public static final String WEB_PAY_SCAN = "WebPayScan:";

	public static final String ONLINE = "online_";

	public static final String LIVE_RTC_TOKEN = "LiveRtcToken:";

	public static final String LIVE_RTM_TOKEN = "LiveRtmToken:";

	public static final String SMS_KEY = "SmsKey";

	public static final String VALIDATERESULT_SMS_KEY = "ValidateResultSmsKey";

	public static final String SMS_CHECK_SLIDER_KEY = "SmsCheckSlider:";

	public static final String ALI_OSS_TOKEN_KEY = "ALiOssToken";

	public static final String PGTALK_ALI_OSS_TOKEN_KEY = "PgTalkAliOssToken";

	public static final String LIVE_ANCHOR = "LiveAnchor:";

	public static final String LIVE_CAVEAT = "LiveCaveat:";

	public static final String ANCHOR_OPEN_NOTIFICATION = "Anchor_Open_Notification";

	public static final String LIVE_IDENTIFY_YELLOW = "LiveIdentifyYellow:";

	public static final String LIVE_RECORDING = "LiveRecording:";

	public static final String LIVE_FANS = "LiveFans:";

	public static final String TALK_MONEY_ACTIVITY = "TalkMoneyActivity:";

	public static final String AT_USER_KEY = "AtUser:";

	public static String getTalkMoneyActivityKey(Long userId, Integer activityType) {
		return TALK_MONEY_ACTIVITY + userId + ":" + activityType;
	}

	public static String keysSessionMsg(long userId) {
		return SESSIONS_MSG_ + userId + "*";
	}

	public static String getSessionsMsgKey(long userId, long fromId, int fromType) {
		return getSessionsMsgKey(userId, fromId + "-" + fromType);
	}

	public static String getSessionsMsgKey(long userId, String sessionObj) {
		return SESSIONS_MSG_ + userId + "-" + sessionObj;
	}

	public static byte[] getUserIpKey(long userId, int deviceType) {
		return (USER_IP_ + userId + "_" + deviceType).getBytes();
	}

	public static String getUserIpStringKey(long userId, int deviceType) {
		return (USER_IP_ + userId + "_" + deviceType);
	}

	public static String getOnlineKey(long userId) {
		return ONLINE + userId;
	}

	public static String getLoginCountHourKey(String date) {
		return LOGIN_COUNT_HOUR + date;
	}

	public static String getLoginCountDayKey(String date) {
		return LOGIN_COUNT_DAY + date;
	}

	public static String getThirdAuthKey(String appId, String code) {
		return THIRD_AUTH + appId + ":" + code;
	}

	public static String getThirdAuthAccessTokenKey(String appId, Long userId) {
		return THIRD_AUTH_ACCESS_TOKEN + appId + ":" + userId;
	}

	public static String getThirdAuthRefreshTokenKey(String appId, Long userId) {
		return THIRD_AUTH_REFRESH_TOKEN + appId + ":" + userId;
	}

	public static String getSmsCheckSliderKey(String nationalCode, String mobile) {
		return SMS_CHECK_SLIDER_KEY + nationalCode + mobile;
	}

	public static String getAtUserKey(Long userId) {
		return AT_USER_KEY + userId;
	}
}
