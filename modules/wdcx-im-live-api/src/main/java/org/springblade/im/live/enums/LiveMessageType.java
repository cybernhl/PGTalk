package org.springblade.im.live.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 直播消息類型
 *
 * @author Tyd
 * @date 2021/11/22 15:08
 */
@Getter
@AllArgsConstructor
public enum LiveMessageType {

	System(0),Chat(1),Gift(2),Kick(3),Mute(4),CancelMute(5),Like(6),Follow(7),SetLimeAdmin(8),CancelLimeAdmin(9), RandomGiftWin(10), BonusPoolWin(11), BonusPoolMoneyChange(12);

	private final int messageType;

}
