package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 大車隊系統參數
 *
 * @author Tyd
 * @date 2021/12/07 10:42
 */
@NoArgsConstructor
@Data
public class TaxiParamResultVO extends TaxiResultVO implements Serializable {


	/**
	 * Param : {"DispatchQuery":5,"DispatchQueryState1":4,"MessageToIVECheck":20,"BookingJobETATitle":"司機按預約時間抵達","ElderlyCardOn":true,"NoticeApproachDistanceA":100,"NoticeApproachDistanceI":100,"MaxFavoriteAddr":30,"TMBeaconCheck":true,"OrderCompApiTimeout":180,"MyTabPublishMsg":"55688 App已推出全新版本，搭配全新會籍制度與更多會員好康！請記得至App商店更新，預祝您有愉快的叫車體驗！"}
	 */

	private Param Param;

	@NoArgsConstructor
	@Data
	public static class Param implements Serializable {
		/**
		 * DispatchQuery : 5
		 * DispatchQueryState1 : 4
		 * MessageToIVECheck : 20
		 * BookingJobETATitle : 司機按預約時間抵達
		 * ElderlyCardOn : true
		 * NoticeApproachDistanceA : 100
		 * NoticeApproachDistanceI : 100
		 * MaxFavoriteAddr : 30
		 * TMBeaconCheck : true
		 * OrderCompApiTimeout : 180
		 * MyTabPublishMsg : 55688 App已推出全新版本，搭配全新會籍制度與更多會員好康！請記得至App商店更新，預祝您有愉快的叫車體驗！
		 */

		private int DispatchQuery;
		private int DispatchQueryState1;
		private int MessageToIVECheck;
		private String BookingJobETATitle;
		private boolean ElderlyCardOn;
		private int NoticeApproachDistanceA;
		private int NoticeApproachDistanceI;
		private int MaxFavoriteAddr;
		private boolean TMBeaconCheck;
		private int OrderCompApiTimeout;
		private String MyTabPublishMsg;
	}
}
