package org.springblade.mongo.model.document;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * 聲網聊天消息實體
 * @author Tyd
 * @date 2021/03/17 17:26
 */
@Getter
@Setter
@ToString
public class LiveMessageVO extends LiveMessage {

	/**
	 * 手機號
	 */
	private String phone;

}
