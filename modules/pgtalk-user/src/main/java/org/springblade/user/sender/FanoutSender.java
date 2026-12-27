package org.springblade.user.sender;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.JsonMsgProducer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2021/06/15 14:29
 */
@Component
public class FanoutSender {

	@Autowired
	private JsonMsgProducer jsonMsgProducer;

	/**
	 * 发送注册消息
	 */
	public void sendRegisterMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_REGISTER);
	}

	/**
	 * 发送推荐消息
	 */
	public void sendRecommendMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_RECOMMEND);
	}

	/**
	 * 发送修改推荐人消息
	 */
	public void sendUpdateRecommendUserMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_UPDATE_RECOMMEND_USER);
	}

	/**
	 *	发送登录消息
	 */
	public void sendLoginMsg(ImUser user) {
		jsonMsgProducer.send(JSONObject.toJSONString(user), RabbitConstant.EXCHANGE_LOGIN);
	}

	public void sendLogoutMsg (Long userId) {
		jsonMsgProducer.send(String.valueOf(userId), RabbitConstant.EXCHANGE_LOGOUT);
	}
}
