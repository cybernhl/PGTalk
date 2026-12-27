package org.springblade.feed.sender;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.JsonMsgProducer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.entity.FeedFans;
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

	public void sendFeedSubscribeMsg(FeedFans fans) {
		jsonMsgProducer.send(JSONObject.toJSONString(fans), RabbitConstant.EXCHANGE_FEED_SUBSCRIBE);
	}

	public void sendPostFeedMsg (Feed feed) {
		jsonMsgProducer.send(JSONObject.toJSONString(feed),RabbitConstant.EXCHANGE_POST_FEED);
	}

}
