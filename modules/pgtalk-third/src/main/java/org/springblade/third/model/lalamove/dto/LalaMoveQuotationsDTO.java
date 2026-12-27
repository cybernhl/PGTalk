package org.springblade.third.model.lalamove.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 下单
 *
 * @author Tyd
 * @date 2021/09/16 14:59
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class LalaMoveQuotationsDTO implements Serializable {


	/**
	 * serviceType : MOTORCYCLE
	 * specialRequests : ["LALABAG"]
	 * stops : [{"location":{"lat":"24.811431378311553","lng":"120.96845332722279"},"addresses":{"zh_TW":{"displayString":"324桃園市平鎮區廣泰路77號","market":"TW_TPE"}}},{"location":{"lat":"24.787060075274685","lng":"120.99673259607049"},"addresses":{"zh_TW":{"displayString":"30010新竹市東區大學路1001號","market":"TW_TPE"}}}]
	 * requesterContact : {"name":"Homing Tam","phone":"+88635712121"}
	 * deliveries : [{"toStop":1,"toContact":{"name":"Mia Ching","phone":"+88635712121"},"remarks":"Remarks for drop-off point (#1)."}]
	 */
	private String scheduleAt;
	private String serviceType;
	private RequesterContact requesterContact;
	private List<String> specialRequests;
	private List<Stops> stops;
	private List<Deliveries> deliveries;

	@Accessors(chain = true)
	@NoArgsConstructor
	@Data
	public static class RequesterContact implements Serializable {
		/**
		 * name : Homing Tam
		 * phone : +88635712121
		 */

		private String name;
		private String phone;
	}

	@Accessors(chain = true)
	@NoArgsConstructor
	@Data
	public static class Stops implements Serializable {
		/**
		 * location : {"lat":"24.811431378311553","lng":"120.96845332722279"}
		 * addresses : {"zh_TW":{"displayString":"324桃園市平鎮區廣泰路77號","market":"TW_TPE"}}
		 */

		private Location location;
		private Addresses addresses;

		@Accessors(chain = true)
		@NoArgsConstructor
		@Data
		public static class Location implements Serializable {
			/**
			 * lat : 24.811431378311553
			 * lng : 120.96845332722279
			 */

			private String lat;
			private String lng;
		}

		@Accessors(chain = true)
		@NoArgsConstructor
		@Data
		public static class Addresses implements Serializable {
			/**
			 * zh_TW : {"displayString":"324桃園市平鎮區廣泰路77號","market":"TW_TPE"}
			 */

			private ZhTW zh_TW;

			@NoArgsConstructor
			@Data
			public static class ZhTW implements Serializable {
				/**
				 * displayString : 324桃園市平鎮區廣泰路77號
				 * market : TW_TPE
				 */

				private String displayString;
				private String market;
			}
		}
	}

	@Accessors(chain = true)
	@NoArgsConstructor
	@Data
	public static class Deliveries implements Serializable {
		/**
		 * toStop : 1
		 * toContact : {"name":"Mia Ching","phone":"+88635712121"}
		 * remarks : Remarks for drop-off point (#1).
		 */

		private int toStop;
		private ToContact toContact;
		private String remarks;

		@Accessors(chain = true)
		@NoArgsConstructor
		@Data
		public static class ToContact implements Serializable {
			/**
			 * name : Mia Ching
			 * phone : +88635712121
			 */

			private String name;
			private String phone;
		}
	}
}
