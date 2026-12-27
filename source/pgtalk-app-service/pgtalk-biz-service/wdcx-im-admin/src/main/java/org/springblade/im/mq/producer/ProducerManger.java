package org.springblade.im.mq.producer;

import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 发送者管理类
 *
 * @author Tyd
 * @date 2020/06/30 19:40
 */
@Service
public class ProducerManger {

    @Autowired
    private ProtobufMsgProducer msgProducer;


    /**
     * 转发消息/存储消息
     *
     * @param message 消息
     */
    public void sendForwardAndStoreMsg(final ImMessage message, final long clientUserId) {
        sendForwardAndStoreMsg(message, clientUserId, IMConstants.MSG_FROM_P2P);
    }

    /**
     * 转发消息/存储消息
     *
     * @param message 消息
     */
    public void sendForwardAndStoreMsg(final ImMessage message, final long clientUserId, final int fromType) {
        sendForwardMsg(message, clientUserId);
        if (MessageUtils.messageSaveType(message.getMessageType())) {
            if (IMConstants.MSG_FROM_P2P == fromType) {
                sendStoreMsgBySingle(message, clientUserId);
            } else {
                sendStoreMsgByGroup(message);
            }
        }
    }

	/**
	 * 发送消息到分发队列
	 *
	 * @param clientUserId 接受的用户Id
	 * @param message      消息
	 */
	public void sendForwardMsg(final ImMessage message, final Long clientUserId) {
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
		msgProducer.send(
			getForwardMessage(clientUserId, message),
			exchange,
			routingKey,
			new CorrelationData(message.getMsgId())
		);

	}

    public void sendStoreMsgByGroup(final ImMessage message) {
        if (IMConstants.MSG_FROM_SYS == message.getFromType()) {
            return;
        }
        msgProducer.send
                (
                        message,
                        MqConstant.EXCHANGE_MSG_STORE,
                        MqConstant.ROUTING_KEY_MSG_STORE,
                        new CorrelationData(message.getMsgId())
                );
    }

    public void sendStoreMsgBySingle(final ImMessage message, final long clientUserId) {
        msgProducer.send
                (
                        getForwardMessage(clientUserId,message),
                        MqConstant.EXCHANGE_MSG_SINGLE,
                        MqConstant.ROUTING_KEY_MSG_SINGLE,
                        new CorrelationData(message.getMsgId())
                );
    }

	/**
	 * 消息体
	 *
	 * @param clientUserId 接受的用户Id
	 * @param message      消息
	 */
	private ForwardMessage getForwardMessage(final long clientUserId, final ImMessage message) {
		ForwardMessage forwardMessage = new ForwardMessage();
		forwardMessage.setClientUserId(clientUserId);
		forwardMessage.setImMessage(message);
		return forwardMessage;
	}
}
