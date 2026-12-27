package org.springblade.friend.sender;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.JsonMsgProducer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.friend.entity.Friend;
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

	public void sendFriendMsg(Friend friend) {
		jsonMsgProducer.send(JSONObject.toJSONString(friend), RabbitConstant.EXCHANGE_ADD_FRIEND);
	}
}
