package org.springblade.im.finance.enums;

/**
 * @author Tyd
 * @date 2021/06/24 17:31
 */
public enum PayModelEnums {

	PGTalk購買(1),
	蘋果內購(2),
	LINE_PAY(3),
	PI_PAY(4),
	信用卡(5),
	購點贈送(6),
	註冊贈送(7),
	遊戲贈送(8),
	獎金池回饋(9),
	鑽石活動紅包(10),
	虛擬賬號(11),
	;

	private final int value;

	PayModelEnums(int value) {
		this.value = value;
	}

	public int getValue() {
		return value;
	}

	public static void main(String[] args) {
		System.out.println(PayModelEnums.PGTalk購買.name());
	}
}
