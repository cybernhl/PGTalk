package org.springblade.third.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 大車隊叫車服務狀態
 *
 * @author Tyd
 * @date 2021/12/14 9:59
 */
@Getter
@AllArgsConstructor
public enum TraState {

	搜車中(1), 查無車輛(2), 等車中(3), 任務進行中(4), 任務完成(5), 任務已取消(6), 司機取消任務(7), 司機等候逾時取消(8), 乘客回報未上車(9);

	private int traState;

	public static boolean isFinish(int traState) {
		return !(搜車中.traState == traState || 等車中.traState == traState || 任務進行中.traState == traState);
	}

}
