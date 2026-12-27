package org.springblade.im.push.producer;

import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.mq.entity.NoticeMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.utils.MessageUtils;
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
@Component
public class ProducerManger {

	@Autowired
	private AsyncSendMsgProducer sendMsgProducer;

	public void sendNotice(long userId, ImMessage message) {
		NoticeMessage noticeMessage = new NoticeMessage();
		noticeMessage.setUserId(userId);
		noticeMessage.setImMessage(message);
		sendMsgProducer.send(
			noticeMessage,
			MqConstant.EXCHANGE_NOTICE,
			MqConstant.ROUTING_KEY_NOTICE,
			new CorrelationData(message.getMsgId())
		);
	}

	public void sendNotice(long userId, ImMessage imMessage, Map<String, String> custom) {
		if (!MessageUtils.offlineNoticeType(imMessage.getMessageType())) {
			System.out.println("消息不推送：" + imMessage.getMessageType());
			return;
		}
		NoticeMessage message = new NoticeMessage();
		message.setId(UUID.randomUUID().toString());
		message.setUserId(userId);
		message.setImMessage(imMessage);
		message.setCustom(custom);
		sendMsgProducer.send(
			message,
			MqConstant.EXCHANGE_NOTICE,
			MqConstant.ROUTING_KEY_NOTICE,
			new CorrelationData(imMessage.getMsgId())
		);
	}

	/**
	 * 转发消息到客户端
	 *
	 * @param clientUserId 接收者用户Id
	 * @param message      消息
	 * @param serverName   服务器名称： ip_port
	 */
	public void sendForwardMsgToClient(long clientUserId, ImMessage message, String serverName) {
		ForwardMessage forwardMessage = new ForwardMessage();
		forwardMessage.setClientUserId(clientUserId);
		forwardMessage.setImMessage(message);
		sendMsgProducer.send(
			forwardMessage,
			MqConstant.PREFIX_EXCHANGE_MSG_TO_CLIENT + serverName,
			MqConstant.PREFIX_ROUTING_KEY_MSG_TO_CLIENT + serverName,
			new CorrelationData(message.getMsgId())
		);
	}

	/**
	 * 转发消息到Web
	 *
	 * @param clientUserId 接收者用户Id
	 * @param message      消息
	 * @param serverName   服务器名称： ip_port
	 */
	public void sendForwardMsgToWeb(long clientUserId, ImMessage message, String serverName) {
		ForwardMessage forwardMessage = new ForwardMessage();
		forwardMessage.setClientUserId(clientUserId);
		forwardMessage.setImMessage(message);
		sendMsgProducer.send(
			forwardMessage,
			MqConstant.PREFIX_EXCHANGE_MSG_TO_WEB + serverName,
			MqConstant.PREFIX_ROUTING_KEY_MSG_TO_WEB + serverName,
			new CorrelationData(message.getMsgId())
		);
	}

	public void sendForwardMsgToAllClient(long clientUserId, ImMessage message, Map<DeviceType,String> serverIp) {
		for (Map.Entry<DeviceType,String> entry: serverIp.entrySet()) {
			DeviceType deviceType = entry.getKey();
			String serverName = entry.getValue();
			if (deviceType == DeviceType.MOBILE) {
				sendForwardMsgToClient(clientUserId, message, serverName);
			} else if (deviceType == DeviceType.WEB) {
				sendForwardMsgToWeb(clientUserId, message, serverName);
			}
		}
	}

	/**
	 * 通知另外一端已读
	 *
	 * @param message      消息
	 * @param serverName   服务器名称： ip_port
	 */
	public void sendMsgSyncNotifyMobile(ImMessage message, String serverName) {
		sendMsgProducer.send(
			message,
			MqConstant.PREFIX_EXCHANGE_SYNC_MSG_NOTIFY_MOBILE + serverName,
			MqConstant.PREFIX_ROUTING_KEY_SYNC_MSG_NOTIFY_MOBILE + serverName,
			new CorrelationData(message.getMsgId())
		);
	}

	/**
	 * 通知另外一端已读
	 *
	 * @param message      消息
	 * @param serverName   服务器名称： ip_port
	 */
	public void sendMsgSyncNotifyWeb(ImMessage message, String serverName) {
		sendMsgProducer.send(
			message,
			MqConstant.PREFIX_EXCHANGE_SYNC_MSG_NOTIFY_WEB + serverName,
			MqConstant.PREFIX_ROUTING_KEY_SYNC_MSG_NOTIFY_WEB + serverName,
			new CorrelationData(message.getMsgId())
		);
	}

	/**
	 * 存储队列
	 *
	 * @param message 消息
	 */
	public void sendStoreMsgToCloud(ImMessage message) {
		sendMsgProducer.send(
			message,
			MqConstant.EXCHANGE_MSG_STORE,
			MqConstant.ROUTING_KEY_MSG_STORE,
			new CorrelationData(message.getMsgId()));
	}
}
