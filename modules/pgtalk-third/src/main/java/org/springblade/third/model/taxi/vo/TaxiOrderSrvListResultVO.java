package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 服務地區
 *
 * @author Tyd
 * @date 2021/12/08 11:21
 */
@NoArgsConstructor
@Data
public class TaxiOrderSrvListResultVO extends TaxiResultVO implements Serializable {

	private List<Data> Data;

	@NoArgsConstructor
	@lombok.Data
	public static class Data implements Serializable {
		/**
		 * SrvType : 2
		 * Value : 台北市
		 */

		private int SrvType;
		private String Value;
	}
}
