package org.springblade.common.mq.entity;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@ToString
public class ImMessage implements Serializable {
	private Long id;
	private Integer version;
	private int devType;
	private Integer geoId;
	private String msgId;
	private Long fromId;
	private Integer fromType;
	private String imageIconUrl;
	private Long destId;
	private String fromName;
	private String content;
	private Integer messageType;
	private Long sendTime;
	private Long receiveTime;
	private Integer status;
	private String extra;
	private String orderNo;
	private Integer payType;
}
