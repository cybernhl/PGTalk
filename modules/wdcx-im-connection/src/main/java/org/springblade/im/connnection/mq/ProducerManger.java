package org.springblade.im.connnection.mq;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;

import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.mq.producer.AsyncSendMsgProducer;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.mq.entity.NoticeMessage;
import org.springblade.common.mq.entity.OnOffLineMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * 发送者管理类
 *
 * @author Tyd
 * @date 2020/06/30 19:40
 */
@Slf4j
@Component
public class ProducerManger {

	@Autowired
	private AsyncSendMsgProducer asyncSendMsgProducer;

	@Autowired
	private ImSocketConfig socketConfig;

	@Autowired
	private UserRedisMap userRedisMap;

	/**
	 * 存储队列
	 *
	 * @param message 消息
	 */
	public void sendStoreMsgToCloud(ImMessage message) {
		asyncSendMsgProducer.send(
			message,
			MqConstant.EXCHANGE_MSG_STORE,
			MqConstant.ROUTING_KEY_MSG_STORE,
			new CorrelationData(message.getMsgId()));
	}

	/**
	 * 已读消息更新
	 */
	public void sendReadMsgToCloud(final long clientUserId, ImMessage message) {
		ForwardMessage forwardMessage = new ForwardMessage();
		forwardMessage.setClientUserId(clientUserId);
		forwardMessage.setImMessage(message);
		asyncSendMsgProducer.send
			(
				forwardMessage,
				MqConstant.EXCHANGE_MSG_READ,
				MqConstant.ROUTING_KEY_MSG_READ,
				new CorrelationData(message.getMsgId())
			);
	}


	/**
	 * 发送消息到分发队列
	 *
	 * @param clientUserId 接受的用户Id
	 * @param message      消息
	 */
	public void sendForwardMsg(final Long clientUserId,final ImMessage message) {
		String exchange = "";
		String routingKey = "";
		switch (message.getFromType()) {
			case IMConstants.MSG_FROM_P2P:
				exchange = RabbitConstant.EXCHANGE_MSG_FROM_P2P;
				routingKey = RabbitConstant.ROUTING_KEY_MSG_FROM_P2P;
				break;
			case IMConstants.MSG_FROM_GROUP:
				exchange = RabbitConstant.EXCHANGE_MSG_FROM_GROUP;
				routingKey = RabbitConstant.ROUTING_KEY_MSG_FROM_GROUP;
				break;
			case IMConstants.MSG_FROM_SYS:
				exchange = RabbitConstant.EXCHANGE_MSG_FROM_SYS;
				routingKey = RabbitConstant.ROUTING_KEY_MSG_FROM_SYS;
				break;
			case IMConstants.MSG_FROM_LIVE:
				exchange = RabbitConstant.EXCHANGE_MSG_FROM_LIVE;
				routingKey = RabbitConstant.ROUTING_KEY_MSG_FROM_LIVE;
				break;
			case IMConstants.MSG_FROM_VOICE:
				exchange = RabbitConstant.EXCHANGE_MSG_FROM_VOICE_CHAT;
				routingKey = RabbitConstant.ROUTING_KEY_MSG_FROM_VOICE_CHAT;
				break;
			default:
				break;
		}
		ForwardMessage forwardMessage = new ForwardMessage();
		forwardMessage.setClientUserId(clientUserId);
		forwardMessage.setImMessage(message);
		asyncSendMsgProducer.send(
				forwardMessage,
				exchange,
				routingKey,
				new CorrelationData(message.getMsgId())
		);

	}

	/**
	 * 发送同步确认消息
	 *
	 * @param message 消息
	 */
	public void sendSyncConfirmMsg(ImMessage message) {
		asyncSendMsgProducer.send
			(
				message,
				MqConstant.EXCHANGE_SYNC_MSG_CONFIRM_FROM_CLIENT,
				MqConstant.ROUTING_KEY_SYNC_MSG_CONFIRM_FROM_CLIENT,
				new CorrelationData(message.getMsgId())
			);
	}

	/**
	 * 上线消息
	 *
	 * @param clientUserId 上线用户
	 * @param deviceId     设备
	 */
	public void sendOnlineMsg(final long clientUserId, final int deviceId) {
		OnOffLineMessage message = new OnOffLineMessage();
		message.setUserId(clientUserId);
		message.setDevice(deviceId);
		message.setMessageType(IMConstants.MSG_TYPE_ONLINE);
		message.setSendTime(System.currentTimeMillis());
		asyncSendMsgProducer.send
			(
				message,
				MqConstant.EXCHANGE_ONLINE_MSG,
				MqConstant.ROUTING_KEY_ONLINE_MSG,
				new CorrelationData(StringUtil.randomUUID())
			);
	}

	/**
	 * 上线消息
	 *
	 * @param clientUserId 上线用户
	 * @param deviceId     设备
	 */
	public void sendOfflineMsg(final long clientUserId, final int deviceId) {
		OnOffLineMessage message = new OnOffLineMessage();
		message.setUserId(clientUserId);
		message.setDevice(deviceId);
		message.setMessageType(IMConstants.MSG_TYPE_OFFLINE);
		message.setSendTime(System.currentTimeMillis());
		asyncSendMsgProducer.send
			(
				message,
				MqConstant.EXCHANGE_OFFLINE_MSG,
				MqConstant.ROUTING_KEY_OFFLINE_MSG,
				new CorrelationData(StringUtil.randomUUID())
			);
	}

	/**
	 * 消息重试
	 *
	 * @param message 消息
	 */
	public void sendMsgRetry(long clientUserId, ImMessage message, int delayTime, DeviceType deviceType) {
		String nodeData = socketConfig.getNodeData();
		ForwardMessage mqMessage = new ForwardMessage();
		mqMessage.setClientUserId(clientUserId);
		mqMessage.setImMessage(message);

		if (deviceType == DeviceType.MOBILE) {
			String userIp = userRedisMap.getUserIp(clientUserId, deviceType);
			log.info("用户:{},当前ip:{},服务器ip:{}", clientUserId, userIp, nodeData);
			// 用户已离线
			if (StringUtils.isBlank(userIp)) {
				log.error("用户已离线：{},设备类型 ：{}", clientUserId,deviceType.getDesc());
				return;
			}
			if (!StringUtils.equals(nodeData, userIp)) {
				asyncSendMsgProducer.send(
					mqMessage,
					MqConstant.EXCHANGE_MSG_RETRY + userIp,
					MqConstant.ROUTING_KEY_MSG_RETRY + userIp,
					delayTime,
					new CorrelationData(message.getMsgId()));
				return;
			}
			log.info("用户:{},转回当前重试队列:{}", clientUserId, nodeData);
			asyncSendMsgProducer.send(
				mqMessage,
				MqConstant.EXCHANGE_MSG_RETRY + nodeData,
				MqConstant.ROUTING_KEY_MSG_RETRY + nodeData,
				delayTime,
				new CorrelationData(message.getMsgId()));

		} else if (deviceType == DeviceType.WEB) {
			String userIp = userRedisMap.getUserIp(clientUserId, deviceType);
			if (StringUtil.isBlank(userIp)) {
				log.error("用户已离线：{},设备类型 ：{}", clientUserId,deviceType.getDesc());
				return;
			}
			log.info("用户:{},当前ip:{},服务器ip:{}", clientUserId, userIp, nodeData);
			if (!StringUtils.equals(nodeData, userIp)) {
				asyncSendMsgProducer.send(
					mqMessage,
					MqConstant.EXCHANGE_MSG_RETRY_WEB + userIp,
					MqConstant.ROUTING_KEY_MSG_RETRY_WEB + userIp,
					delayTime,
					new CorrelationData(message.getMsgId()));
				return;
			}
			log.info("用户:{},转回当前重试队列:{}", clientUserId, nodeData);
			asyncSendMsgProducer.send(
				mqMessage,
				MqConstant.EXCHANGE_MSG_RETRY_WEB + nodeData,
				MqConstant.ROUTING_KEY_MSG_RETRY_WEB + nodeData,
				delayTime,
				new CorrelationData(message.getMsgId()));

		}
	}

	public void sendNotice(long userId, ImMessage imMessage, Map<String, String> custom) {
		if (!MessageUtils.offlineNoticeType(imMessage.getMessageType())) {
			return;
		}
		NoticeMessage message = new NoticeMessage();
		message.setId(UUID.randomUUID().toString());
		message.setUserId(userId);
		message.setImMessage(imMessage);
		message.setCustom(custom);
		asyncSendMsgProducer.send(
			message,
			MqConstant.EXCHANGE_NOTICE,
			MqConstant.ROUTING_KEY_NOTICE,
			new CorrelationData(imMessage.getMsgId())
		);
	}
}
