package org.springblade.im.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 演唱會門票類型
 *
 * @author Tyd
 * @date 2022/02/10 10:55
 */
@Getter
@AllArgsConstructor
public enum ConcertTicketType {

	會員票(0),
	學生票(1),
	校外票(2),
	大型演唱會全票(3),
	身心障礙優惠票(4),
	身心障礙陪同票(5),
	;

	final int code;

	public static boolean isMemberTicket(int code) {
		return 會員票.getCode() == code;
	}
}
