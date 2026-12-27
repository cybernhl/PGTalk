package org.springblade.im.third.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易状态
 *
 * @author Tyd
 * @date 2021/06/09 18:24
 */
@Getter
@AllArgsConstructor
public enum RechargeState {

	PENDING("待確認"),
	SUCCESS("儲值成功"),
	ERROR("儲值失敗"),
	CANCEL("儲值取消"),
	;

	private String message;



}
