package org.springblade.common.protocol;

import lombok.Data;

/**
 * 消息队列协议
 *
 * @author azx
 */
@Data
public class MQProtocol<T> {

	private Long userId;

	private Long sendTime;

	private T data;

}
