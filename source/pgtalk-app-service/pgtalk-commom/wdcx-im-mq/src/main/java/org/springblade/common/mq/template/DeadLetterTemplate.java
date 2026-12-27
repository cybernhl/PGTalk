package org.springblade.common.mq.template;

import org.springblade.common.mq.constant.MqConstant;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Tyd
 * @date 2020/07/27 11:19
 */
public class DeadLetterTemplate {

	public static Map<String, Object> defaultDeadLetterQueue() {
		Map<String, Object> map = new HashMap<>(2);
		map.put(MqConstant.X_DEAD_LETTER_ROUTING_KEY, MqConstant.DEFAULT_DEAD_LETTER_ROUTING_KEY);
		map.put(MqConstant.X_DEAD_LETTER_EXCHANGE, MqConstant.DEFAULT_DEAD_LETTER_EXCHANGE);
		return map;
	}
}
