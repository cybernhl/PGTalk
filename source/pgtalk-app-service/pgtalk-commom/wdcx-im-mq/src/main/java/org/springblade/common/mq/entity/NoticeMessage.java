package org.springblade.common.mq.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author Tyd
 * @date 2020/09/01 18:49
 */
@Getter
@Setter
public class NoticeMessage {

	private String id;
	private long userId;
	private int device;
	private ImMessage imMessage;
	private Map<String, String> custom;
}
