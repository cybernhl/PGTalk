package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 大車隊叫車服務請求結果
 *
 * @author Tyd
 * @date 2021/12/07 10:39
 */
@NoArgsConstructor
@Data
public class TaxiResultVO {

	private Result Result;

	@NoArgsConstructor
	@Data
	public static class Result implements Serializable {
		/**
		 * State : 0
		 * Msg : 成功
		 */

		private int State;
		private String Msg;
	}

	public boolean isSuccess() {
		return 0 == Result.getState();
	}

	public String getMsg() {
		return Result.getMsg();
	}

}
