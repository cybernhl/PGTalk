package org.springblade.im.common.tool.consant;

import java.util.Arrays;
import java.util.List;

public class IMConstants {

	// -----------------------------设备--------------------------------
	/**
	 * 安卓
	 */
	public static final int DEV_ANDROID = 1;
	/**
	 * IOS
	 */
	public static final int DEV_IOS = 2;
	/**
	 * PC
	 */
	public static final int DEV_PC = 3;
	/**
	 * WEB
	 */
	public static final int DEV_WEB = 4;

	// -----------------------------事件--------------------------------
	/**
	 * 聊天事件
	 */
	public static final String IM_EVENT_CHAT = "chat";

	/**
	 * 聊天转发事件
	 */
	public static final String IM_EVENT_CHAT_FORWARD = "chatForward";

	/**
	 * 心跳事件
	 */
	public static final String IM_EVENT_HEART = "heart";

	// -----------------------------消息类型--------------------------------
	/**
	 * p2p
	 */
	public static final int MSG_FROM_P2P = 1;
	/**
	 * 群聊
	 */
	public static final int MSG_FROM_GROUP = 2;
	/**
	 * 系统消息
	 */
	public static final int MSG_FROM_SYS = 3;
	/**
	 * 第三方
	 */
	public static final int MSG_FROM_THIRD = 4;
	/**
	 * 公众号
	 */
	public static final int MSG_FROM_PUBLIC = 5;

	/**
	 * 官方号消息
	 */
	public static final int MSG_FROM_OFFICIAL = 6;

	/**
	 * 声聊消息
	 */
	public static final int MSG_FROM_VOICE = 7;

	/**
	 * 直播消息
	 */
	public static final int MSG_FROM_LIVE = 8;

	/**
	 * 公告消息
	 */
	public static final int MSG_FROM_ANNOUNCEMENT = 9;

	/**
	 * 客户端确认收到ready回应，并且处理完好友列表时，发送给服务器
	 */
	public static final int MSG_TYPE_READY = 1;
	/**
	 * 文本及表情消息
	 */
	public static final int MSG_TYPE_TEXT = 2;
	/**
	 * 图片
	 */
	public static final int MSG_TYPE_IMG = 3;
	/**
	 * 文件
	 */
	public static final int MSG_TYPE_FILE = 4;
	/**
	 * 好友上线
	 */
	public static final int MSG_TYPE_ONLINE = 5;
	/**
	 * 好友离线
	 */
	public static final int MSG_TYPE_OFFLINE = 6;
	/**
	 * 删除好友
	 */
	public static final int MSG_TYPE_DEL_FRIEND = 7;
	/**
	 * 有人加群
	 */
	public static final int MSG_TYPE_JOIN_GROUP = 8;
	/**
	 * 有人退群
	 */
	public static final int MSG_TYPE_QUIT_GROUP = 9;
	/**
	 * 被邀请加群
	 */
	public static final int MSG_TYPE_INVITE_GROUP = 10;
	/**
	 * 有人申请加好友
	 */
	public static final int MSG_TYPE_FRIEND_REQ = 11;
	/**
	 * 申请加好友通过
	 */
	public static final int MSG_TYPE_ACCEPT_FRIEND = 12;
	/**
	 * 有人申请加入群
	 */
	public static final int MSG_TYPE_GROUP_REQ = 13;
	/**
	 * 申请加入群通过
	 */
	public static final int MSG_TYPE_ACCEPT_GROUP = 14;
	/**
	 * 账户从其它地方登陆
	 */
	public static final int MSG_TYPE_OTHER_LOGIN = 15;
	/**
	 * 离线语音
	 */
	public static final int MSG_TYPE_VOICE = 16;
	/**
	 * 有红包
	 */
	public static final int MSG_TYPE_RED_PACKET = 17;
	/**
	 * 有人转账给我，接受转账
	 */
	public static final int MSG_TYPE_TRANSFER = 18;
	/**
	 * 红包被领取的通知
	 */
	public static final int MSG_TYPE_RECEIVE_RED_NOTICE = 19;
	/**
	 * 确认转账，收钱
	 */
	public static final int MSG_TYPE_TRANSFER_REC = 20;
	/**
	 * 转账退回
	 */
	public static final int MSG_TYPE_TRANSFER_BACK = 21;
	/**
	 * 红包退回
	 */
	public static final int MSG_TYPE_REDPACKET_BACK = 22;
	/**
	 * 自动添加好友成功
	 */
	public static final int MSG_TYPE_AUTO_FRIEND = 23;
	/**
	 * 群里红包被抢光
	 */
	public static final int MSG_TYPE_RED_FINISHED = 24;
	/**
	 * 群名称修改
	 */
	public static final int MSG_TYPE_MODIFY_GROUP = 25;
	/**
	 * 更新好友资料
	 */
	public static final int MSG_TYPE_MODIFY_PROFILE = 26;
	/**
	 * 群成员昵称有修改
	 */
	public static final int MSG_TYPE_MODIFY_GROUP_COMMENT = 27;
	/**
	 * 发送名片
	 */
	public static final int MSG_TYPE_SEND_CARD = 28;
	/**
	 * 位置信息
	 */
	public static final int MSG_TYPE_SEND_LOCATION = 29;
	/**
	 * 小视频
	 */
	public static final int MSG_TYPE_SEND_VIDEO = 30;
	/**
	 * 阅后即焚
	 */
	public static final int MSG_TYPE_HEARTBEAT = 31;
	/**
	 * 消息撤回
	 */
	public static final int MSG_TYPE_REBACK = 32;
	/**
	 * 单人消息已读
	 */
	public static final int MSG_TYPE_READED = 33;
	/**
	 * 表情云消息 包含文本内容
	 */
	public static final int MSG_TYPE_EMOJI_YUN = 34;
	/**
	 * @
	 */
	public static final int MSG_TYPE_AT = 35;
	/**
	 * 有好友发布了朋友圈
	 */
	public static final int MSG_TYPE_NEW_FEED = 36;
	/**
	 * 有好友评论了你的朋友圈
	 */
	public static final int MSG_TYPE_REFER_FEED = 37;
	/**
	 * 赞了或者评论了
	 */
	public static final int MSG_TYPE_REFER_PRAISE = 38;
	/**
	 * 收款到账
	 */
	public static final int MSG_TYPE_REC_MONEY = 39;
	/**
	 * 有人发起AA收款
	 */
	public static final int MSG_TYPE_AA_RECEIVE = 40;
	/**
	 * 有人要求你付款
	 */
	public static final int MSG_TYPE_QR_TRANSFER = 41;
	/**
	 * 语音通话请求
	 */
	public static final int MSG_TYPE_CALL_VOICE_FROM = 42;
	/**
	 * 语音通话反馈
	 */
	public static final int MSG_TYPE_CALL_VOICE_AS = 43;
	/**
	 * 视屏通话请求
	 */
	public static final int MSG_TYPE_CALL_VIDEO_FROM = 44;
	/**
	 * 视屏通话反馈
	 */
	public static final int MSG_TYPE_CALL_VIDEO_AS = 45;
	/**
	 * 更换群头像
	 */
	public static final int MSG_TYPE_CHANGE_GROUP_HEAD = 46;
	/**
	 * 群公告新建
	 */
	public static final int MSG_TYPE_CALL_OFFER = 47;
	/**
	 * 现在这个表示：群公告编辑
	 */
	public static final int MSG_TYPE_CALL_ANSWER = 48;
	/**
	 * 朋友圈中有人艾特你
	 */
	public static final int MSG_TYPE_CALL_ICE = 49;
	/**
	 * 口令红包抢光通知
	 */
	public static final int MSG_TYPE_COMMAND_RED_NOTICE = 50;
	/**
	 * 群主解散了群组通知dismiss
	 */
	public static final int MSG_TYPE_GROUP_DISMISS = 51;
	/**
	 * 转让群的通知（转让给当前用户）trans
	 */
	public static final int MSG_TYPE_GROUP_TRANS_ME = 52;
	/**
	 * 群主收到转让同意通知
	 */
	public static final int MSG_TYPE_GROUP_TRANS_AGREE = 53;
	/**
	 * 群主收到转让拒绝通知
	 */
	public static final int MSG_TYPE_GROUP_TRANS_UNAGREE = 54;
	/**
	 * 设置和取消管理员
	 */
	public static final int MSG_TYPE_GROUP_SET_MANAGER = 55;
	/**
	 * 群组更新群介绍
	 */
	public static final int MSG_TYPE_GROUP_BRIFE = 56;

	/**
	 *  群成员取消管理员
	 */
	public static final int NOTICE_OF_GROUP_ADMIN_CANCEL=57;

	/**
	 * 群到期提醒
	 */
	public static final int NOTICE_OF_GROUP_EXPIRE=58;

	/**
	 * 加群申请
	 */
	public static final int MESSAGE_GROUP_ADD_APPLY = 59;
	/**
	 * 同意加群
	 */
	public static final int NOTICE_OF_GROUP_REQUEST_YES = 60;
	/**
	 * 拒绝加群
	 */
	public static final int NOTICE_OF_GROUP_REQUEST_NO = 61;
	/**
	 * 禁言成功
	 */
	public static final int NOTICE_OF_GROUP_SILENCE_YES = 62;
	/**
	 * 取消禁言
	 */
	public static final int NOTICE_OF_GROUP_SILENCE_NO = 63;
	/**
	 * 被踢出群组
	 */
	public static final int NOTICE_OF_GROUP_OUT = 64;
	/**
	 *  群到期时间更新
	 */
	public static final int NOTICE_OF_GROUP_UPDATE_EXPIRE=65;
	/**
	 * 消息被拒绝
	 */
	public static final int MESSAGE_TYPE_REFUSE = 66;
	/**
	 * 摇一摇 打招呼
	 */
	public static final int YAOYIYAO_SAY_HELLO = 67;
	/**
	 * 聊天消息设置提醒
	 */
	public static final int MESSAGE_TIP_NOTICE = 68;
	/**
	 * 图文消息
	 */
	public static final int MESSAGE_PUBLIC_ARTICLE = 70;
	/**
	 * 开启聊天机器人
	 */
	public static final int MESSAGE_ROBOT_OPEN = 71;
	/**
	 * 关闭群聊机器人
	 */
	public static final int MESSAGE_ROBOT_CLOSE = 72;

	/**
	 * 用户VIP相关通知
	 */
	public static final int MSG_OF_VIP=73;
	/**
	 * 群禁言
	 */
	public static final int MESSAGE_GROUP_FORBIDDEN = 74;

	/**
	 * 群取消禁言
	 */
	public static final int MESSAGE_GROUP_FORBIDDEN_CANCEL = 75;

	/**
	 * 群主震一震
	 */
	public static final int MESSAGE_GROUP_OWNER_ZHEN = 76;

	/**
	 * 群主消息置顶
	 */
	public static final int MESSAGE_GROUP_OWNER_MSG_TOP = 77;

	/**
	 * 群组广播
	 */
	public static final int MSG_OF_GROUP_BROADCAST=78;

	/**
	 * 群组查看权限更新
	 */
	public static final int MSG_OF_GROUP_VIEWSTATUS=79;

	/**
	 * 群组消息销毁
	 */
	public static final int MSG_OF_GROUP_CLEAN=80;

	/**
	 * 群组阅后即焚开关更新
	 */
	public static final int MSG_OF_GROUP_SNAPCHAT=81;

	/**
	 * 群组成员之间查看权限更新
	 */
	public static final int MSG_OF_GROUP_HASVIEW=82;

	/**
	 *  群组截屏通知开关更新
	 */
	public static final int MSG_OF_GROUP_SCREEN=83;

	/**
	 *  群组消息定时清理变更通知
	 */
	public static final int MSG_OF_GROUP_AUTOCLEAN=84;

	/**
	 * 群组禁用状态变更
	 */
	public static final int MSG_OF_GROUP_STATUS=85;

	/**
	 *  群组内消息删除
	 */
	public static final int MSG_OF_GROUP_REMOVE_MSG=86;

	/**
	 * 群组内黑名单变更
	 */
	public static final int MSG_OF_GROUP_BLACK_OPT=87;

	/**
	 *  截屏消息
	 */
	public static final int MSG_OF_GROUP_SCREEN_MSG=88;

	/**
	 * 群二维码连接邀请
	 */
	public static final int MESSAGE_GROUP_QRCODE_YAOQING = 89;

	/**
	 * 私聊戳一戳
	 */
	public static final int MSG_OF_P2P_ROCK=90;

	/**
	 * 私聊截屏开关变更通知
	 */
	public static final int MSG_OF_P2P_SCREEN=91;


	/**
	 * 直播聊天分享
	 */
	public static final int MSG_TYPE_LIVE_SHARE = 92;

	/**
	 * life分享
	 */
	public static final int MSG_TYPE_LIVE_LIFE = 93;

	/**
	 * 直播回放分享
	 */
	public static final int MSG_TYPE_LIVE_PLAY_BACK_LIFE = 94;

	/**
	 * 公告弹窗
	 */
	public final static int TO_MESSAGE_TYPE_ANNOUNCEMENT = 100;

	/**
	 * 历史公告（红点）
	 */
	public final static int TO_MESSAGE_TYPE_ANNOUNCEMENT_HISTORY = 101;


	/**
	 * 充值到账通知
	 */
	public static final int MSG_TYPE_RECHARGE_MONEY = 102;

	/**
	 * 实名认证通知
	 */
	public static final int MSG_TYPE_REAL_AUTH = 103;

	/**
	 * 银行卡通知
	 */
	public static final int MSG_TYPE_BANK_CARD = 104;

	/**
	 * 主播申请审核失败
	 */
	public static final int MSG_TYPE_LIVE_AUDIT_ERROR = 105;

	/**
	 * 主播解封/禁播
	 */
	public static final int UPDATE_LIVE_STATUS = 106;

	/**
	 * 踢出直播间
	 */
	public static final int MSG_TYPE_LIVE_MUTE = 107;

	/**
	 * 主播开播通知
	 */
	public static final int MSG_TYPE_LIVE_ANCHOR_OPEN = 108;

	/**
	 * 消费通知
	 */
	public static final int MSG_TYPE_CONSUME_NOTICE = 110;

	/**
	 * 抽奖
	 */
	public final static int TO_MESSAGE_TYPE_LOTTERY = 111;

	/**
	 * 退款通知
	 */
	public final static int TO_MESSAGE_TYPE_REFUND = 112;

	/**
	 * 声聊收款
	 */
	public final static int MSG_TYPE_VOICE_RECEIVE =  113;

	/**
	 * 声聊付款
	 */
	public final static int MSG_TYPE_VOICE_PAYMENT =  114;

	/**
	 * 成为、取消推荐主播
	 */
	public final static int MSG_TYPE_VOICE_RECOMMEND = 115;

	/**
	 * 解禁、禁播
	 */
	public final static int MSG_TYPE_VOICE_STATUS = 116;

	/**
	 * TalkMoney活动奖励
	 */
	public final static int MSG_TYPE_TALK_MONEY_AWARD = 117;

	/**
	 * 信用卡消费通知
	 */
	public final static int MSG_TYPE_CREDIT_CARD_CONSUMER = 118;

	/**
	 * 外送服務消费通知
	 */
	public final static int MSG_TYPE_DELIVERY_CONSUMER = 119;

	/**
	 * 外送服務狀態通知
	 */
	public final static int MSG_TYPE_DELIVERY_STATUS = 120;

	/**
	 * PgMovie消費服務通知
	 */
	public final static int MSG_TYPE_MOVIE_CONSUMER = 121;

	/**
	 * 叫車服務狀態通知
	 */
	public final static int MSG_TYPE_CALL_TAXI_STATUS = 122;


	/**
	 * 購買PGP贈送到账通知
	 */
	public static final int MSG_TYPE_PRESENTATION_MONEY = 123;

	/**
	 * 宗教祈福消費通知
	 */
	public static final int MSG_TYPE_RELIGIOUS_BLESSING_CONSUMER = 124;

	/**
	 * 宗教祈福點燈通知
	 */
	public static final int MSG_TYPE_RELIGIOUS_BLESSING_LIGHT_UP = 125;

	/**
	 * 演唱會消費通知
	 */
	public static final int MSG_TYPE_SCHOOL_CONCERT_CONSUMER = 126;

	/**
	 * 購買鑽石通知
	 */
	public static final int MSG_TYPE_BUY_DIAMOND = 127;

	/**
	 * 演唱會退款通知
	 */
	public static final int MSG_TYPE_CONCERT_REFUND = 128;
	/**
	 * 演唱會身心障礙優惠票審核通知
	 */
	public static final int MSG_TYPE_TICKET_REVIEW = 129;

	/**
	 * 消費滿額贈送到账通知
	 */
	public static final int MSG_TYPE_CONSUMER_PRESENTATION = 130;

	/**
	 * PG支付消費通知
	 */
	public static final int MSG_TYPE_PG_PAY_CONSUME_NOTICE = 131;

	/**
	 * 信用卡退款通知
	 */
	public static final int MSG_TYPE_CREDIT_CARD_REFUND_NOTICE = 132;

	/**
	 * 通知入群申请人成功进群
	 */
	public static final int MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE = 133;

	/**
	 * 刪除Life動態通知
	 */
	public static final int MSG_TYPE_DELETE_FEED_NOTICE = 134;

	/**
	 * 刪除Life評論通知
	 */
	public static final int MSG_TYPE_DELETE_COMMENT_NOTICE = 135;

	/**
	 * 好友申請通過通知
	 */
	public static final int MSG_TYPE_FRIEND_APPLY_PASS_NOTICE = 136;

	/**
	 * 註冊贈送通知
	 */
	public static final int MSG_TYPE_REGISTER_ACTIVITY = 137;

	/**
	 * 收到付款碼支付通知
	 */
	public static final int MSG_TYPE_PAYMENT_CODE_PAY_NOTICE = 138;

	/**
	 * 付款碼消費通知
	 */
	public static final int MSG_TYPE_PAYMENT_CODE_CONSUME_NOTICE = 139;

	/**
	 * 儲值碼儲值成功通知
	 */
	public static final int MSG_TYPE_RECHARGE_CODE_SUCCESS_NOTICE = 140;

	/**
	 * 刷新頁面通知
	 */
	public static final int MSG_TYPE_REFRESH_PAGE_NOTICE = 141;

	/**
	 * pg支付消費退款通知
	 */
	public static final int MSG_TYPE_PG_PAY_CONSUME_REFUND_NOTICE = 142;

	/**
	 * 有人向你发起音频通话
	 */
	public final static int TO_MESSAGE_TYPE_VOICE_REQUEST = 150;
	/**
	 * 有人向你发起视频通话
	 */
	public final static int TO_MESSAGE_TYPE_VIDEO_REQUEST = 151;
	/**
	 * 同意对方音频通话
	 */
	public final static int TO_MESSAGE_TYPE_AGREE_VOICE_REQUEST = 152;
	/**
	 * 同意对方音视频通话
	 */
	public final static int TO_MESSAGE_TYPE_AGREE_VIDEO_REQUEST = 153;
	/**
	 * 拒绝对方音频通话
	 */
	public final static int TO_MESSAGE_TYPE_REFUSE_VOICE_REQUEST = 154;
	/**
	 * 拒绝对方音视频通话
	 */
	public final static int TO_MESSAGE_TYPE_REFUSE_VIDEO_REQUEST = 155;
	/**
	 * 挂断对方音视频通话
	 */
	public final static int TO_MESSAGE_TYPE_CANCEL_VOICE_VIDEO = 156;
	/**
	 * 对方切换视频通话为音频
	 */
	public final static int TO_MESSAGE_TYPE_CHANGE_VIDEO_TO_VOICE_REQUEST = 157;
	/**
	 * 对方请求切换音频通话为视频
	 */
	public final static int TO_MESSAGE_TYPE_CHANGE_VOICE_TO_VIDEO_REQUEST = 158;
	/**
	 * 对方同意切换音频通话为视频
	 */
	public final static int TO_MESSAGE_TYPE_AGREE_CHANGE_VOICE_TO_VIDEO_REQUEST = 159;
	/**
	 * 对方拒绝切换音频通话为视频
	 */
	public final static int TO_MESSAGE_TYPE_REFUSE_CHANGE_VOICE_TO_VIDEO_REQUEST = 160;
	/**
	 * 异常退出通话
	 */
	public final static int TO_MESSAGE_TYPE_REFUSE_CHANGE_VOICE_TRY_TO_VIDEO_REQUEST = 161;

	/**
	 * 有人向你发起多人音频通话
	 */
	public static final int AUDIO_VIDEO_START = 163;
	/**
	 * 有人向你发起多人视频通话
	 */
	public static final int AUDIO_VIDEO_164 = 164;
	/**
	 * 提起人结束多人视频通话
	 */
	public static final int AUDIO_VIDEO_165 = 165;
	/**
	 * 最终结束多人视频通话 多人通话销毁
	 */
	public static final int AUDIO_VIDEO_166 = 166;
	/**
	 * 有人创建了多人视频通话
	 */
	public static final int AUDIO_VIDEO_167 = 167;
	/**
	 * 有人退出了多人视频通话
	 */
	public static final int AUDIO_VIDEO_168 = 168;
	/**
	 * ⾳视频 摄像头开启关闭    消息接收到后不做本地存储，发通知到多⼈⾳视频界⾯，处理数据流显示是否开启关闭对应消息者摄像头显示。
	 */
	public static final int AUDIO_VIDEO_169 = 169;
	/**
	 * 有⼈进⼊多⼈视频通话     消息接收到后不做本地存储，发通知到多⼈⾳视频界⾯，处理有⼈加⼊。
	 */
	public static final int AUDIO_VIDEO_171 = 171;

	/**
	 * 语音忙线
	 */
	public static final int VOICE_BUSY = 170;

	/**
	 * 拒绝好友申请请求
	 */
	public static final int MSG_TYPE_REJECT_FRIEND = 172;

	/**
	 * 未進入通話頻道掛斷
	 */
	public static final int MSG_TYPE_NOT_YET_JOIN_CHANNEL_HANG_UP = 173;

	/**
	 * 群組語音禁言
	 */
	public static final int MSG_TYPE_NOT_YET_GROUP_VOICE_MUTE = 174;

	/**
	 * 群組語音成員列表
	 */
	public static final int MSG_TYPE_NOT_YET_GROUP_VOICE_MEMBER_LIST = 175;

	/**
	 * 其他设备上线
	 */
	public static final int MSG_TYPE_OTHER_DEVICE_ONLINE = 200;
	/**
	 * 其他设备下线
	 */
	public static final int MSG_TYPE_OTHER_DEVICE_OFFLINE = 201;
	/**
	 *
	 */
	public static final int MSG_TYPE_SYSN_HANDLE = 202;

	/**
	 * 更新已读状态
	 */
	public static final int MSG_TYPE_UPDATE_READ_STATE = 203;

	/**
	 * 关注的主播开播通知
	 */
	public static final int MSG_TYPE_LIVE_OPEN_ROOM = 300;

	/**
	 * 有人向你发起音频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST = 400;
	/**
	 * 有人向你发起视频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_VIDEO_REQUEST = 401;
	/**
	 * 同意对方音频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_AGREE_VOICE_REQUEST = 402;
	/**
	 * 同意对方音视频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_AGREE_VIDEO_REQUEST = 403;
	/**
	 * 拒绝对方音频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_REFUSE_VOICE_REQUEST = 404;
	/**
	 * 拒绝对方音视频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_REFUSE_VIDEO_REQUEST = 405;
	/**
	 * 挂断对方音频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_CANCEL_VOICE_VOICE = 406;

	/**
	 * 挂断对方音视频通话(声聊)
	 */
	public final static int VOICE_TO_MESSAGE_TYPE_CANCEL_VOICE_VIDEO = 407;

	/**
	 * 个人介绍
	 */
	public final static int MSG_TYPE_VOICE_INTRODUCTION = 408;

	/**
	 * 视频
	 */
	public final static int MSG_TYPE_VOICE_VIDEO = 409;

	/**
	 * 音频
	 */
	public final static int MSG_TYPE_VOICE_AUDIO = 410;

	/**
	 * 项目介绍
	 */
	public final static int MSG_TYPE_VOICE_DESCRIPTION = 411;

	/**
	 * 欢迎语
	 */
	public final static int MSG_TYPE_VOICE_WELCOME = 412;

	/**
	 * 消费结算
	 */
	public final static int MSG_TYPE_VOICE_CONSUME = 413;

	/**
	 * 结束语
	 */
	public final static int MSG_TYPE_VOICE_FINISH  = 414;

	/**
	 * 消息总数量
	 */
	public final static int MSG_TYPE_VOICE_TOTAL_COUNT = 415;

	/**
	 * 声聊文本消息
	 */
	public final static int MSG_TYPE_VOICE_TEXT = 416;

	/**
	 * 声聊图片消息
	 */
	public final static int MSG_TYPE_VOICE_IMAGE = 417;

	/**
	 * 声聊语音消息
	 */
	public final static int MSG_TYPE_VOICE_VOICE  = 418;

	/**
	 * 貼文消息
	 */
	public final static int MSG_TYPE_VOICE_PASTE = 419;

	/**
	 * 离线消息的个数信息
	 */

	public static final int MESSAGE_OFFLINE_TOTAL = 1000;
	/**
	 * 获取离线消息的个数信息
	 */
	public static final int MESSAGE_OFFLINE_GET = 1001;
	/**
	 * 获取离线消息的个数信息
	 */
	public static final int MESSAGE_OFFLINE_GET_LIST = 1002;
	/**
	 * 离线消息已接收
	 */
	public static final int MESSAGE_OFFLINE_GET_YES = 1003;

	/**
	 * 新增公告
	 */
	public static final int MESSAGE_TYPE_NEW_ANNOUNCEMENT = 1004;

	/**
	 * 删除公告
	 */
	public static final int MESSAGE_TYPE_DELETE_ANNOUNCEMENT = 1005;

	/**
	 * 離線系統消息
	 */
	public static final int MESSAGE_TYPE_OFFLINE_SYSTEM_MESSAGE = 1006;

	/**
	 * 挂断通话
	 */
	public final static int HANG_UP_THE_CALL = 10000;

	/**
	 * 异常挂断通话
	 */
	public final static int ABNORMALLY_HANG_UP_THE_CALL = 10001;

	/**
	 * 在线确认消息已读（移动端和Web端同步）
	 */
	public final static int ONLINE_SYNC_MESSAGE_CONFIRM = 20000;

	/**
	 * 离线消息已读
	 */
	public final static int OFFLINE_SYNC_MESSAGE_CONFIRM = 20001;

	/**
	 * 声聊取消通话
	 */
	public final static int VOICE_HANG_UP_THE_CALL = 30000;

	public static final List<Integer> SPEC_MSG_TYPE = Arrays.asList
		(
			MSG_TYPE_TEXT,
			MSG_TYPE_IMG,
			MSG_TYPE_FILE,
			MSG_TYPE_VOICE,
			MSG_TYPE_RED_PACKET,
			MSG_TYPE_TRANSFER,
			MSG_TYPE_SEND_CARD,
			MSG_TYPE_SEND_LOCATION,
			MSG_TYPE_SEND_VIDEO,
			MSG_TYPE_HEARTBEAT,
			MSG_TYPE_REBACK,
			MSG_TYPE_READED,
			MSG_TYPE_EMOJI_YUN,
			MSG_TYPE_AT,
			MSG_TYPE_AA_RECEIVE
		);


	// -----------------------------谷歌推送--------------------------------
	/**
	 * 谷歌推送token
	 */
	public static final String FCM_TOKENS_ANDROID = "FCMAndroidTokens";

	/**
	 * 绑定的所有的账户  key=userId value=token
	 */
	public static final String FCM_TOKENS_ANDROID_DEVICE = "FCMAndroidTokensUser";

	/**
	 * AirShip推送token
	 */
	public static final String AIRSHIP_TOKENS_IOS = "AirShipIosTokens";

	/**
	 * 绑定的所有的账户  key=userId value=token
	 */
	public static final String AIRSHIP_TOKENS_IOS_DEVICE = "AirShipIosTokensUser";

	/**
	 * 绑定的所有的账户  key=userId value=token
	 */
	public static final String VOIP_TOKENS_IOS_DEVICE = "VOIPIosTokensUser";

	/**
	 * 极光推送token
	 */
	public static final String JPUSH_TOKENS_DEVICE = "JpushTokensUser";

	/**
	 * 自建推送token 安卓
	 */
	public static final String PUSH_SERVER_TOKENS_Android_DEVICE = "PushServerTokensAndroidUser";

	/**
	 * 自建推送token ios
	 */
	public static final String PUSH_SERVER_TOKENS_IOS_DEVICE = "PushServerTokensIosUser";

	/**
	 * 绑定的所有的账户  key=userId value=token
	 */
	public static final String ALI_YUN_TOKENS_DEVICE = "AliYunTokensUser";

	/**
	 * 推送所有用户订阅主题
	 */
	public static final String PUSH_ALL_USER_NOTICE_TOPIC = "PushAllUserNoticeTopic";

	public static final String PUSH_ALL_USER_NOTICE_TOPIC_TEST = "PushAllUserNoticeTopicTest";

	public static final String CHANNEL_ANNOUNCEMENT_MESSAGE = "Channel:AnnouncementMessage";

	public static final String ANNOUNCEMENT_NOTIFICATION = "Announcement_Notification";

	public static final String CHANNEL_ANNOUNCEMENT_NOTIFICATION = "Channel:AnnouncementNotification";

	/**
	 * 最新公告
	 */
	public static final String LAST_ANNOUNCEMENT_NOTIFICATION = "Last_Announcement_Notification";

	// 抽獎活動通知
	public static final String LOTTERY_ACTIVITY_NOTIFICATION = "Lottery_Activity_Notification";

	// -----------------------------消息类型--------------------------------
	/**
	 * 文本
	 */
	public static final int MSG_TEXT = 1;

	/**
	 * 图片
	 */
	public static final int MSG_MSG = 2;


	/**
	 * 机器人名字
	 */
	public static final String ROBOT_NAME = "PGTalk";


	/**
	 * 机器人Id
	 */
	public static final long ROBOT_ID = 21500L;

	/**
	 * 官方号
	 */
	public static final long OFFICIAL_ID  = 21501L;

	/**
	 * 系統公告
	 */
	public static final long SYSTEM_ANNOUNCEMENT_ID  = 21502L;

	/**
	 * 商家公告
	 */
	public static final long BUSINESS_ANNOUNCEMENT_ID  = 21503L;

	/**
	 * 新聞公告
	 */
	public static final long NEWS_ANNOUNCEMENT_ID  = 21504L;


	/**
	 * 熱門消息
	 */
	public static final long HOT_NEWS_ANNOUNCEMENT_ID  = 21505L;


	/**
	 * 影片公告
	 */
	public static final long MOVIE_ANNOUNCEMENT_ID  = 21506L;
}
