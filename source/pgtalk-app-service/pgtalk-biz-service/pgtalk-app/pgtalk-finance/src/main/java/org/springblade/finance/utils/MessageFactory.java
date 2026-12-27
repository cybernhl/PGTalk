package org.springblade.finance.utils;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.Redpacket;
import org.springblade.im.finance.entity.Transform;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class MessageFactory {


    public ImMessage transferBackNotice(Transform trans) {
		Kv content = Kv.create()
			.set("transId", trans.getId())
			.set("msg", trans.getMsg())
			.set("amount", trans.getAmount());
        ImMessage msg = new ImMessage();
        msg.setDestId(trans.getGroupId() > 0 ? trans.getGroupId() : trans.getUserId());
        msg.setFromId(trans.getGroupId() > 0 ? trans.getUserId() : trans.getDestId());
        msg.setContent(Func.toJson(content));
        msg.setFromType(trans.getGroupId() > 0 ? IMConstants.MSG_FROM_GROUP : IMConstants.MSG_FROM_P2P);
        msg.setMessageType(IMConstants.MSG_TYPE_TRANSFER_BACK);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 到账通知
     *
     * @param
     * @param fromId
     */
    public ImMessage receiveMoneyNotice(long fromId, long destId, BigDecimal amt, ImUser user, String name, String businessId) {
		Kv content = Kv.create()
			.set("amt", amt)
			.set("businessId", businessId);
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromName(name);
        msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_REC_MONEY);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 充值到账通知
     *
     * @param
     * @param fromId
     */
    public ImMessage rechargeNotice(long fromId, String type, BigDecimal amt, ImUser user) {
		Kv content = Kv.create()
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("type", type);
        ImMessage msg = new ImMessage();
        msg.setDestId(fromId);
        msg.setFromId(fromId);
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_RECHARGE_MONEY);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 转账已收钱通知
     *
     * @param trans 转账实体
     */
    public ImMessage transferRecNoticeBySingle(Transform trans, ImUser user) {
		Kv content = Kv.create()
			.set("transId", trans.getId())
			.set("msg", trans.getMsg())
			.set("amount", trans.getAmount());
        ImMessage msg = new ImMessage();
        msg.setDestId(trans.getUserId());
        msg.setFromId(trans.getDestId());
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_P2P);
        msg.setMessageType(IMConstants.MSG_TYPE_TRANSFER_REC);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 转账通知
     *
     * @param transId 转账id
     * @param fromId  发起人
     * @param destId  接收人
     * @param message 转账留言
     */
    public ImMessage transferNotice(long transId, long fromId, long destId, String message, BigDecimal amount, ImUser user) {
		Kv content = Kv.create()
			.set("transId", transId)
			.set("msg", message)
			.set("amount", amount);
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_P2P);
        msg.setMessageType(IMConstants.MSG_TYPE_TRANSFER);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 群组转账通知
     *
     * @param transId 转账id
     * @param fromId  发起人
     * @param destId  接收人
     * @param message 转账留言
     */
    public ImMessage transferNotice(long transId, long fromId, long destId, String message, BigDecimal amount, long groupId, ImUser user) {
		Kv content = Kv.create()
			.set("transId", transId)
			.set("destId", destId)
			.set("msg", message)
			.set("amount", amount);
        ImMessage msg = new ImMessage();
        msg.setDestId(groupId);
        msg.setFromId(fromId);
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_GROUP);
        msg.setMessageType(IMConstants.MSG_TYPE_TRANSFER);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 群组转账已收钱通知
     *
     * @param trans 转账实体
     */
    public ImMessage transferRecNoticeByGroup(Transform trans, ImUser user) {
		Kv content = Kv.create()
			.set("transId", trans.getId())
			.set("msg", trans.getMsg())
			.set("amount", trans.getAmount());
        ImMessage msg = new ImMessage();
        msg.setDestId(trans.getGroupId());
        msg.setFromId(trans.getDestId());
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_GROUP);
        msg.setMessageType(IMConstants.MSG_TYPE_TRANSFER_REC);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }


    /**
     * 红包退回通知
     *
     * @param redpacket  红包实体
     * @param lastAmount 退回金额
     */
    public ImMessage redPacketBackNotice(Redpacket redpacket, BigDecimal lastAmount, String fromName, String imageHeadUrl) {
		Kv content = Kv.create()
			.set("redPacketId", redpacket.getId())
			.set("msg", redpacket.getRedPacketContent())
			.set("amount", lastAmount);
        ImMessage msg = new ImMessage();
        msg.setDestId(redpacket.getUserId());
        msg.setFromId(redpacket.getDestId());
        if (redpacket.getDestType() == IMConstants.MSG_FROM_GROUP) {
            msg.setDestId(redpacket.getDestId());
            msg.setFromId(redpacket.getUserId());
        }
        msg.setContent(Func.toJson(content));
        msg.setFromType(redpacket.getDestType());
        msg.setMessageType(IMConstants.MSG_TYPE_REDPACKET_BACK);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        msg.setFromName(fromName);
        msg.setImageIconUrl(imageHeadUrl);
        return msg;
    }

    /**
     * 红包被人接收时，通知发红包人
     *
     * @param redPacketId      红包id
     * @param user           抢到红包的人
     * @param destId           群或者人id
     * @param fromType         1是2是群
     * @param redPacketContent 红包留言
     */
    public ImMessage receiveRedPacketNotice(ImUser user, long redPacketId, long destId, int fromType, String redPacketContent, ImUser createRedPacketUser, String amt) {
		Kv content = Kv.create()
			.set("redPacketId", redPacketId)
			.set("userId", createRedPacketUser.getId())
			.set("nickName", createRedPacketUser.getNickName())
			.set("amount", amt)
			.set("msg", redPacketContent);
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setFromId(user.getId());
        msg.setContent(Func.toJson(content));
        msg.setFromType(fromType);
        msg.setMessageType(IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 红包被人抢光时，通知发红包人
     *
     * @param redPacketId      红包id
     * @param fromId           最后一个抢到红包的人
     * @param destId           群或者人id
     * @param fromType         1是2是群
     * @param redPacketContent 红包留言
     */
    public ImMessage receiveRedFinishedNotice(long redPacketId, long fromId, long destId, int fromType, String redPacketContent, ImUser user) {
		Kv content = Kv.create()
			.set("redPacketId", redPacketId)
			.set("msg", redPacketContent);
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setContent(Func.toJson(content));
        msg.setFromType(fromType);
        msg.setMessageType(IMConstants.MSG_TYPE_RED_FINISHED);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 口令红包已经开完
     *
     * @param redPacketId      红包id
     * @param fromId           抢到红包的人
     * @param destId           群或者人id
     * @param fromType         1是2是群
     * @param redPacketContent 红包留言
     */
    public ImMessage commandRedPacketNotice(long redPacketId, long fromId, long destId, int fromType, String redPacketContent, ImUser user) {
		Kv content = Kv.create()
			.set("redPacketId", redPacketId)
			.set("msg", redPacketContent);
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setFromId(fromId);
        msg.setContent(Func.toJson(content));
        msg.setFromType(fromType);
        msg.setMessageType(IMConstants.MSG_TYPE_COMMAND_RED_NOTICE);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 带口令的红包消息体
     *
     * @param redPacketId
     * @param userId
     * @param destId
     * @param fromType
     * @param redPacketContent
     * @param command
     * @param redPacketType
     */
    public ImMessage redPacketNotice(long redPacketId, long userId, long destId, int fromType, String redPacketContent,
                                     String command, int redPacketType, ImUser user) {
		Kv content = Kv.create()
			.set("redPacketId", redPacketId)
			.set("command", command)
			.set("redPacketType", redPacketType)
			.set("msg", redPacketContent);
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(user.getId());
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(fromType);
        msg.setMessageType(IMConstants.MSG_TYPE_RED_PACKET);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

	/**
	 * 退款通知
	 */
	public ImMessage refundNotice(Long fromId, String fromName,String avatar, Long destId, Long businessId, Integer type, BigDecimal amt) {
		ImMessage msg = new ImMessage();
		msg.setFromId(fromId);
		msg.setFromName(fromName);
		msg.setImageIconUrl(avatar);
		msg.setDestId(destId);
		JSONObject content = new JSONObject();
		content.put("amt", MoneyFormatUtils.toString(amt));
		content.put("type", type);
		content.put("businessId", businessId);
		msg.setContent(content.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.TO_MESSAGE_TYPE_REFUND);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 消费通知
	 * @param user
	 * @param type 0 大車隊 1 CQ理髮充值 2 外送服務
	 * @param amt 實際支付金額
	 * @return
	 */
	public ImMessage consumeNotice(ImUser user, Integer type, BigDecimal amt ,Integer payType,BigDecimal ptAmt) {
		Kv content = Kv.create()
			.set("payType", payType)
			.set("type", type)
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("ptAmt", MoneyFormatUtils.toString(ptAmt));
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CONSUME_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 信用卡消费通知
	 * @param userId 商家ID
	 * @param destId 用户id
	 * @param type 0 扫码支付 1 綁定信用卡
	 * @param businessId
	 * @param amt
	 * @return
	 */
	public ImMessage creditCardConsumerNotice(Long userId, Long destId, String businessName, String avatar, Integer type, String businessId, BigDecimal amt, BigDecimal disPtPrice) {
		JSONObject content = new JSONObject();
		content.put("amt", MoneyFormatUtils.toString(amt));
		content.put("type", type);
		content.put("businessId", businessId);
		content.put("disPtPrice",disPtPrice);
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(userId);
		msg.setFromName(businessName);
		msg.setImageIconUrl(avatar);
		msg.setContent(content.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CREDIT_CARD_CONSUMER);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}


	/**
	 * 購買鑽石通知
	 * @param user
	 * @param amt 實際支付金額
	 * @return
	 */
	public ImMessage bugDiamondNotice(ImUser user, Integer amt, Integer payModel, Integer giveAmt, LocalDateTime payTime) {
		Kv content = Kv.create()
			.set("payModel", payModel)
			.set("payTime", DateUtils.formatDateTime(payTime))
			.set("amt", amt)
			.set("giveAmt", giveAmt);
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_BUY_DIAMOND);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

}
