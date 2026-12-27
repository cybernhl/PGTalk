package org.springblade.common.mq.constant;

/**
 * MQ 常量
 *
 * @author Tyd
 * @date 2020/06/30 17:46
 */
public class MqConstant {

	/**
	 * 通知/公告
	 */
	public static final String EXCHANGE_NOTICE = "im_exchange_notice";
	public static final String ROUTING_KEY_NOTICE = "im_routing_key_notice";
	public static final String QUEUE_NOTICE = "im_queue_notice";

	/**
	 * 消息记录存储
	 */
	public static final String EXCHANGE_MSG_STORE = "im_exchange_smg_store";
	public static final String ROUTING_KEY_MSG_STORE = "im_routing_key_msg_store";
	public static final String QUEUE_MSG_STORE = "im_queue_msg_store";

	/**
	 * 已读消息更新
	 */
	public static final String EXCHANGE_MSG_READ = "im_exchange_msg_read";
	public static final String ROUTING_KEY_MSG_READ = "im_routing_key_msg_read";
	public static final String QUEUE_MSG_READ = "im_queue_msg_read";

	/**
	 * 转发客户端消息
	 */
	public static final String PREFIX_EXCHANGE_MSG_FROM_CLIENT = "im_exchange_msg_from_client_";
	public static final String PREFIX_ROUTING_KEY_MSG_FROM_CLIENT = "im_routing_key_msg_from_client_";
	public static final String PREFIX_QUEUE_MSG_FROM_CLIENT = "im_queue_msg_from_client_";

	/**
	 * 转发业务服消息
	 */
	public static final String PREFIX_EXCHANGE_MSG_TO_CLIENT = "im_exchange_msg_to_client_";
	public static final String PREFIX_ROUTING_KEY_MSG_TO_CLIENT = "im_routing_key_msg_to_client_";
	public static final String PREFIX_QUEUE_MSG_TO_CLIENT = "im_queue_msg_to_client_";

	public static final String PREFIX_EXCHANGE_MSG_TO_WEB = "im_exchange_msg_to_web_";
	public static final String PREFIX_ROUTING_KEY_MSG_TO_WEB = "im_routing_key_msg_to_web_";
	public static final String PREFIX_QUEUE_MSG_TO_WEB = "im_queue_msg_to_web_";

	/**
	 *  设备消息同步确认
	 */
	public static final String EXCHANGE_SYNC_MSG_CONFIRM_FROM_CLIENT = "im_exchange_sync_msg_confirm_from_client";
	public static final String QUEUE_SYNC_MSG_CONFIRM_FROM_CLIENT = "im_queue_sync_msg_confirm_from_client";
	public static final String ROUTING_KEY_SYNC_MSG_CONFIRM_FROM_CLIENT = "im_routing_key_sync_msg_confirm_from_client";

	public static final String PREFIX_EXCHANGE_SYNC_MSG_NOTIFY_MOBILE = "im_exchange_sync_msg_notify_mobile_";
	public static final String PREFIX_QUEUE_SYNC_MSG_NOTIFY_MOBILE = "im_queue_sync_msg_notify_mobile_";
	public static final String PREFIX_ROUTING_KEY_SYNC_MSG_NOTIFY_MOBILE = "im_routing_key_sync_msg_notify_mobile_";

	public static final String PREFIX_EXCHANGE_SYNC_MSG_NOTIFY_WEB = "im_exchange_sync_msg_notify_web_";
	public static final String PREFIX_QUEUE_SYNC_MSG_NOTIFY_WEB = "im_queue_sync_msg_notify_web_";
	public static final String PREFIX_ROUTING_KEY_SYNC_MSG_NOTIFY_WEB = "im_routing_key_sync_msg_notify_web_";

	/**
	 * 上线通知
	 */
	public static final String EXCHANGE_ONLINE_MSG = "im_exchange_online_msg";
	public static final String ROUTING_KEY_ONLINE_MSG = "im_routing_key_online_msg";
	public static final String QUEUE_ONLINE_MSG = "im_queue_online_msg";

	/**
	 * 离线通知
	 */
	public static final String EXCHANGE_OFFLINE_MSG = "im_exchange_offline_msg";
	public static final String ROUTING_KEY_OFFLINE_MSG = "im_routing_key_offline_msg";
	public static final String QUEUE_OFFLINE_MSG = "im_queue_offline_msg";

	/**
	 * 个人消息
	 */
	public static final String EXCHANGE_MSG_SINGLE = "im_exchange_msg_single";
	public static final String ROUTING_KEY_MSG_SINGLE = "im_routing_key_msg_single";
	public static final String QUEUE_MSG_SINGLE = "im_queue_msg_single";

	/**
	 * 客户端消息转发
	 */
	public static final String EXCHANGE_FROM_API = PREFIX_EXCHANGE_MSG_FROM_CLIENT + "api";
	public static final String ROUTING_KEY_FROM_API = PREFIX_ROUTING_KEY_MSG_FROM_CLIENT + "api";
	public static final String QUEUE_MSG_FROM_API = PREFIX_QUEUE_MSG_FROM_CLIENT + "api";

	/**
	 * 重试队列
	 */
	public static final String EXCHANGE_MSG_RETRY = "im_exchange_msg_retry_";
	public static final String ROUTING_KEY_MSG_RETRY = "im_routing_key_msg_retry_";
	public static final String QUEUE_MSG_RETRY = "im_queue_msg_retry_";

	public static final String EXCHANGE_MSG_RETRY_WEB = "im_exchange_msg_retry_web_";
	public static final String ROUTING_KEY_MSG_RETRY_WEB = "im_routing_key_msg_retry_web_";
	public static final String QUEUE_MSG_RETRY_WEB = "im_queue_msg_retry_web_";

	public static final String DEFAULT_DEAD_LETTER_EXCHANGE = "default_dead_letter_exchange";
	public static final String DEFAULT_DEAD_LETTER_ROUTING_KEY = "default_dead_letter_routing_key";
	public static final String DEFAULT_DEAD_LETTER_QUEUE = "default_dead_letter_queue";

	public static final String X_DEAD_LETTER_EXCHANGE = "x-dead-letter-exchange";
	public static final String X_DEAD_LETTER_ROUTING_KEY = "x-dead-letter-routing-key";

}
