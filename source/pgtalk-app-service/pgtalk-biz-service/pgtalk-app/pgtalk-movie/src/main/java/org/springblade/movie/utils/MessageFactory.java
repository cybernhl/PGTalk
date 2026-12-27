package org.springblade.movie.utils;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class MessageFactory {

	/**
	 * 影片消费通知
	 * @param user
	 * @param orderId 訂單號
	 * @param payType 0 PGP 1 信用卡
	 * @param amt 實際支付金額
	 * @param ptAmt pt抵扣
	 * @return
	 */
	public ImMessage movieConsumeNotice(ImUser user, String orderId, Integer payType, BigDecimal amt, BigDecimal ptAmt) {
		Kv content = Kv.create()
			.set("payType", payType)
			.set("orderId", orderId)
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("ptAmt", MoneyFormatUtils.toString(ptAmt));
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_MOVIE_CONSUMER);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
