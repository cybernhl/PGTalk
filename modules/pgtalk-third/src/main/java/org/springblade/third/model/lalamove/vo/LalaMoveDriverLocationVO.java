package org.springblade.third.model.lalamove.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * LalaMove司机定位
 *
 * @author Tyd
 * @date 2021/09/16 16:05
 */
@Data
@NoArgsConstructor
public class LalaMoveDriverLocationVO implements Serializable {


	/**
	 * location : {"lat":"0","lng":"0"}
	 * updatedAt : 1970-01-01T00:00:00Z
	 */

	private Location location;
	private String updatedAt;

	@NoArgsConstructor
	@Data
	public static class Location implements Serializable {
		/**
		 * lat : 0
		 * lng : 0
		 */

		private String lat;
		private String lng;
	}
}
