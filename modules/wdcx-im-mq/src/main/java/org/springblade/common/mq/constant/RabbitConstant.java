package org.springblade.common.mq.constant;

/**
 * @author Tyd
 * @date 2021/06/07 11:48
 */
public class RabbitConstant {

	/**
	 * 转发群组消息
	 */
	public static final String EXCHANGE_MSG_FROM_GROUP = "direct.msg.from_group";
	public static final String ROUTING_KEY_MSG_FROM_GROUP = "msg.from_group";
	public static final String QUEUE_MSG_FROM_GROUP = "msg.from_group";


	/**
	 * 转发个人消息
	 */
	public static final String EXCHANGE_MSG_FROM_P2P = "direct.msg.from_p2p";
	public static final String ROUTING_KEY_MSG_FROM_P2P = "msg.from_p2p";
	public static final String QUEUE_MSG_FROM_P2P = "msg.from_p2p";

	/**
	 * 转发系统消息
	 */
	public static final String EXCHANGE_MSG_FROM_SYS = "direct.msg.from_sys";
	public static final String ROUTING_KEY_MSG_FROM_SYS = "msg.from_sys";
	public static final String QUEUE_MSG_FROM_SYS = "msg.from_sys";

	/**
	 * 转发声聊消息
	 */
	public static final String EXCHANGE_MSG_FROM_VOICE_CHAT = "direct.msg.from_voice_chat";
	public static final String ROUTING_KEY_MSG_FROM_VOICE_CHAT = "msg.from_voice_chat";
	public static final String QUEUE_MSG_FROM_VOICE_CHAT = "msg.from_voice_chat";

	/**
	 * 转发直播消息
	 */
	public static final String EXCHANGE_MSG_FROM_LIVE = "direct.msg.from_live";
	public static final String ROUTING_KEY_MSG_FROM_LIVE = "msg:from_live";
	public static final String QUEUE_MSG_FROM_LIVE = "msg:from_live";

	/**
	 * 注册交换机
	 */
	public static final String EXCHANGE_REGISTER = "fanout.register";

	/**
	 * 登录交换机
	 */
	public static final String EXCHANGE_LOGIN = "fanout.login";

	/**
	 * 退出登录交换机
	 */
	public static final String EXCHANGE_LOGOUT = "fanout.logout";

	/**
	 * 充值交换件
	 */
	public static final String EXCHANGE_RECHARGE = "fanout.recharge";

	/**
	 * 朋友圈追踪交换机
	 */
	public static final String EXCHANGE_FEED_SUBSCRIBE = "fanout.feed_subscribe";

	/**
	 * 发布朋友圈交换机
	 */
	public static final String EXCHANGE_POST_FEED = "fanout.post_feed";

	/**
	 * 添加好友交换机
	 */
	public static final String EXCHANGE_ADD_FRIEND = "fanout.add_friend";

	/**
	 * 推荐人事件交换机
	 */
	public static final String EXCHANGE_RECOMMEND = "fanout.recommend";

	/**
	 * 更新推荐人事件交换机
	 */
	public static final String EXCHANGE_UPDATE_RECOMMEND_USER = "fanout.update.recommend.user";

	/**
	 * 创建声聊用户队列
	 */
	public static final String QUEUE_VOICE_CREATE_USER = "voice.create_user";

	/**
	 * 修改状态
	 */
	public static final String QUEUE_VOICE_UPDATE_ONLINE_STATUS = "voice.update_online_status";
	public static final String QUEUE_VOICE_UPDATE_OFFLINE_STATUS = "voice.update_offline_status";

	/**
	 * 注册活动
	 */
	public static final String QUEUE_ACTIVITY_REGISTER_NEW = "activity.register.new";
	public static final String QUEUE_ACTIVITY_REGISTER_RECOMMEND = "activity.register.recommend";
	public static final String QUEUE_ACTIVITY_REGISTER_RECHARGE = "activity.register.recharge";
	public static final String QUEUE_ACTIVITY_REGISTER_UPDATE_RECOMMEND_USER = "activity.register.update.recommend.user";

	/**
	 * 推荐活动
	 */
	public static final String QUEUE_ACTIVITY_RECOMMEND = "activity.recommend";

	/**
	 * TalkMoney
	 */
	public static final String QUEUE_ACTIVITY_TALK_MONEY_ADD_FRIEND = "activity.talk_money.add_friend";
	public static final String QUEUE_ACTIVITY_TALK_MONEY_POST_FEED = "activity.talk_money.post_feed";
	public static final String QUEUE_ACTIVITY_TALK_MONEY_FEED_SUBSCRIBE = "activity.talk_money.feed_subscribe";

	/**
	 * 铁粉计划
	 */
	public static final String QUEUE_ACTIVITY_POPULAR_JOIN = "activity.popular.join";

	/**
	 * 大車隊叫車服務
	 */
	public static final String EXCHANGE_CALL_TAXI = "direct.taxi.call_taxi";
	public static final String ROUTING_KEY_CALL_TAXI = "taxi.call_taxi";
	public static final String QUEUE_CALL_TAXI = "taxi.call_taxi";

	/**
	 * 直播結束監聽服務
	 */
	public static final String EXCHANGE_LIVE_FINISH_MONITOR = "direct.live.finish_monitor";
	public static final String ROUTING_KEY_LIVE_FINISH_MONITOR = "live.finish_monitor";
	public static final String QUEUE_LIVE_FINISH_MONITOR = "live.finish_monitor";

	/**
	 * 直播機器人任務服務
	 */
	public static final String EXCHANGE_LIVE_ROBOT_TASKS = "direct.live.robot_tasks";
	public static final String ROUTING_KEY_LIVE_ROBOT_TASKS = "live.robot_tasks";
	public static final String QUEUE_LIVE_ROBOT_TASKS = "live.robot_tasks";

	/**
	 * 停止直播機器人任務服務
	 */
	public static final String QUEUE_LIVE_ROBOT_STOP_TASKS = "topic.live.robot_stop_tasks";
	public static final String EXCHANGE_LIVE_ROBOT_STOP_TASKS = "live.robot_stop_tasks";

	/**
	 * 直播機器人服務
	 */
	public static final String EXCHANGE_LIVE_ROBOT_MESSAGE = "direct.live.robot_message_";
	public static final String ROUTING_KEY_LIVE_ROBOT_MESSAGE = "live.robot_message_";
	public static final String QUEUE_LIVE_ROBOT_MESSAGE = "live.robot_message_";

	/**
	 * 直播機器人劇本服務
	 */
	public static final String EXCHANGE_LIVE_ROBOT_DRAMA_MESSAGE = "direct.live.robot_drama_message_";
	public static final String ROUTING_KEY_LIVE_ROBOT_DRAMA_MESSAGE = "live.robot_drama_message_";
	public static final String QUEUE_LIVE_ROBOT_DRAMA_MESSAGE = "live.robot_drama_message_";

	/**
	 * 取消過期演唱會訂單服務
	 */
	public static final String EXCHANGE_CANCEL_EXPIRED_CONCERT_ORDER = "direct.concert.cancel_expired_order";
	public static final String ROUTING_KEY_CANCEL_EXPIRED_CONCERT_ORDER = "concert.cancel_expired_order";
	public static final String QUEUE_CANCEL_EXPIRED_CONCERT_ORDER = "concert.cancel_expired_order";

	/**
	 * 線上購點活動
	 */
	public static final String EXCHANGE_BUY_PRESENTATION = "activity.buy.presentation";

	/**
	 * 線上首次購點贈送
	 */
	public static final String QUEUE_FIRST_BUY_PRESENTATION = "activity.first.buy.presentation";
	/**
	 * 線上購點滿贈活動
	 */
	public static final String QUEUE_BUY_PRESENTATION = "activity.buy.presentation";

	/**
	 * 線下購點活動
	 */
	public static final String EXCHANGE_LINE_BUY_PRESENTATION = "activity.line.buy.presentation";
	/**
	 * 線下首次購點贈送
	 */
	public static final String QUEUE_LINE_FIRST_BUY_PRESENTATION = "activity.line.first.buy.presentation";
	/**
	 * 線下首次購點贈送
	 */
	public static final String QUEUE_LINE_BUY_PRESENTATION = "activity.line.buy.presentation";

	/**
	 * 消費滿贈活動
	 */
	public static final String EXCHANGE_CONSUMER_PRESENTATION = "activity.consumer.presentation";

	/**
	 * 消費滿贈活動
	 */
	public static final String QUEUE_CONSUMER_PRESENTATION = "activity.consumer.presentation";
}
