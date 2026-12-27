package org.springblade.common.mq.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Tyd
 * @date 2020/09/01 18:14
 */
@Getter
@Setter
@ToString
public class ForwardMessage {
	private long clientUserId;
	private ImMessage imMessage;
}
