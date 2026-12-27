package org.springblade.common.mq.constant;

/**
 * @author Tyd
 * @date 2020/07/22 10:19
 */
public enum Action {
	/**
	 * 成功,确认消息
	 */
	ACCEPT,
	/**
	 * 拒绝，丢弃消息
	 */
	REJECT,
	/**
	 * 等待回调，不操作
	 */
	CALL_BACK,
	/**
	 * 重试，不确认消息，重新入队列
	 */
	RETRY,
}
