package org.springblade.common.mq.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * @author Tyd
 * @date 2020/09/01 19:50
 */
@Getter
@Setter
public class OnOffLineMessage {

	private long userId;
	private int device;
	private int messageType;
	private long sendTime;
}
