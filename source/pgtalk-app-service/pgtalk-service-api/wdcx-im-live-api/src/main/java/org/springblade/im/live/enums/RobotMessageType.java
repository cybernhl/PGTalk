package org.springblade.im.live.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

/**
 * 直播消息類型
 *
 * @author Tyd
 * @date 2021/11/22 15:08
 */
@Getter
@AllArgsConstructor
public enum RobotMessageType {

	Join(0),Like(1),Chat(2),Quit(3);

	private final int messageType;

	static final Map<Integer, RobotMessageType> cached = Maps.newLinkedHashMap();

	static {
		for (RobotMessageType code : RobotMessageType.values()) {
			cached.put(code.messageType, code);
		}
	}

	public static RobotMessageType getValue(int code) {
		return cached.get(code);
	}
}
