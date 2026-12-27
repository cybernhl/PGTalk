package org.springblade.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 抽獎活動
 *
 * @author Tyd
 * @date 2022/01/12 11:02
 */
@Getter
@AllArgsConstructor
public enum LotteryActivity {

	轉盤活動(0),
	過年活動2021(1),
	過年活動2022(2),
	;

	private int code;
}
