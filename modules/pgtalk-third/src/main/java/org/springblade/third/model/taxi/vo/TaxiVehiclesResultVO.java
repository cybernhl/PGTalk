package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 訂單詳情
 *
 * @author Tyd
 * @date 2021/12/08 14:58
 */
@NoArgsConstructor
@Data
public class TaxiVehiclesResultVO extends TaxiResultVO implements Serializable {

	private List<Vehicles> Vehicles;

	@NoArgsConstructor
	@Data
	public static class Vehicles implements Serializable {
		/**
		 * SrvType : 1
		 * OrderId : 2fae4beb8ea04ba7b71075c9f48d98b5
		 * JobId : PGT21120800001
		 * CustPayType : 0
		 * BookTimeUTCT : 1638945490000
		 * JobSvc : null
		 * OrderSvc : 0
		 * ConfirmRuleId : 21
		 * BookTime : 2021-12-08T14:38:10
		 * SvcType : 0
		 * TraState : 2
		 * BookState : null
		 * CarNo : null
		 * DriverInfo : null
		 * ETA : null
		 * PushCust : null
		 * CustGetIn : null
		 * FleetId : null
		 * UnionNa :
		 * IsUnion : null
		 * Lat : null
		 * Lng : null
		 * Memo : 請在銀行門口等
		 * Address : {"City":"台北市","Distrcit":"南港區","Road":"八德路","Section":"四段","Lane":"768巷","Alley":"","No":"5號","LocType":0,"Lat":25.049966,"Lng":121.57842,"IsFuzzy":false,"FuzzyAddr":""}
		 * OffAddr : {"City":"","Distrcit":"","Road":"","Section":"","Lane":"","Alley":"","No":"","LocType":0,"Lat":0,"Lng":0,"IsFuzzy":false,"FuzzyAddr":null}
		 * GisFrom : null
		 * GisTo : null
		 * OnTime : null
		 * OffTime : null
		 * MeterOff_Lat : null
		 * MeterOff_Lng : null
		 * OrdExInfo : null
		 * AirportInfo : null
		 * AgentInfo : null
		 * HourlyDriverInfo : null
		 * PaymentStatus : {"PayType":0,"PayTypeString":"現金","Status":-5,"Amount":null,"AASCode":null,"AASTranNo":null,"Detail":[{"Type":101,"Title":"行駛距離","Value":0,"RefInfo":null,"TicketVendor":null}]}
		 * CouponToken : null
		 * NormalFee : null
		 * DropIn : 0
		 * HappyGoInfo : null
		 * UUPONInfo : null
		 * CtbcBpInfo : null
		 * CtbcBankInfo : null
		 * TPointInfo : null
		 * DynamicExt : {}
		 * ETATimeUTCT : null
		 * SrvTypeExt : null
		 * ExtInfo : null
		 * SpecOrder : {"Trunk":false,"Pet":false,"WheelChair":false,"VIP":false,"DeliverGoods":false,"MoveHouse":false,"DriveAgent":false,"WomenDriver":false,"ElectricalConn":false,"Coupon":false,"AirportDropOff":false,"BabyTeam":false,"PhoneCharging":false,"AirCleaner":false,"ResponseNoCar":false,"MemoNeedAssist":false,"MemoNoRouteSpecified":false,"MemoUseNavigation":false,"MemoNoChat":false,"MemoNoMusic":false,"NoRV":false}
		 * JobQuotation : null
		 * PreQuotaJob : null
		 * TikUseInfo : null
		 * AlertMessage : null
		 */

		private int SrvType;
		private String OrderId;
		private String JobId;
		private int CustPayType;
		private long BookTimeUTCT;
		private Object JobSvc;
		private int OrderSvc;
		private int ConfirmRuleId;
		private String BookTime;
		private String SvcType;
		private int TraState;
		private Object BookState;
		private String CarNo;
		private Object DriverInfo;
		private Object ETA;
		private Object PushCust;
		private Object CustGetIn;
		private Object FleetId;
		private String UnionNa;
		private Object IsUnion;
		private Object Lat;
		private Object Lng;
		private String Memo;
		private Address Address;
		private OffAddr OffAddr;
		private Object GisFrom;
		private Object GisTo;
		private Object OnTime;
		private Object OffTime;
		private Object MeterOff_Lat;
		private Object MeterOff_Lng;
		private Object OrdExInfo;
		private Object AirportInfo;
		private Object AgentInfo;
		private Object HourlyDriverInfo;
		private PaymentStatus PaymentStatus;
		private Object CouponToken;
		private Object NormalFee;
		private int DropIn;
		private Object HappyGoInfo;
		private Object UUPONInfo;
		private Object CtbcBpInfo;
		private Object CtbcBankInfo;
		private Object TPointInfo;
		private DynamicExt DynamicExt;
		private Long ETATimeUTCT;
		private Object SrvTypeExt;
		private Object ExtInfo;
		private SpecOrder SpecOrder;
		private Object JobQuotation;
		private Object PreQuotaJob;
		private Object TikUseInfo;
		private Object AlertMessage;

		@NoArgsConstructor
		@Data
		public static class Address implements Serializable {
			/**
			 * City : 台北市
			 * Distrcit : 南港區
			 * Road : 八德路
			 * Section : 四段
			 * Lane : 768巷
			 * Alley :
			 * No : 5號
			 * LocType : 0
			 * Lat : 25.049966
			 * Lng : 121.57842
			 * IsFuzzy : false
			 * FuzzyAddr :
			 */

			private String City;
			private String Distrcit;
			private String Road;
			private String Section;
			private String Lane;
			private String Alley;
			private String No;
			private int LocType;
			private double Lat;
			private double Lng;
			private boolean IsFuzzy;
			private String FuzzyAddr;
		}

		@NoArgsConstructor
		@Data
		public static class OffAddr implements Serializable {
			/**
			 * City :
			 * Distrcit :
			 * Road :
			 * Section :
			 * Lane :
			 * Alley :
			 * No :
			 * LocType : 0
			 * Lat : 0
			 * Lng : 0
			 * IsFuzzy : false
			 * FuzzyAddr : null
			 */

			private String City;
			private String Distrcit;
			private String Road;
			private String Section;
			private String Lane;
			private String Alley;
			private String No;
			private int LocType;
			private int Lat;
			private int Lng;
			private boolean IsFuzzy;
			private Object FuzzyAddr;
		}

		@NoArgsConstructor
		@Data
		public static class PaymentStatus implements Serializable {
			@NoArgsConstructor
			@Data
			public static class Detail implements Serializable {
			}
		}

		@NoArgsConstructor
		@Data
		public static class DynamicExt implements Serializable {
		}

		@NoArgsConstructor
		@Data
		public static class SpecOrder implements Serializable {
			/**
			 * Trunk : false
			 * Pet : false
			 * WheelChair : false
			 * VIP : false
			 * DeliverGoods : false
			 * MoveHouse : false
			 * DriveAgent : false
			 * WomenDriver : false
			 * ElectricalConn : false
			 * Coupon : false
			 * AirportDropOff : false
			 * BabyTeam : false
			 * PhoneCharging : false
			 * AirCleaner : false
			 * ResponseNoCar : false
			 * MemoNeedAssist : false
			 * MemoNoRouteSpecified : false
			 * MemoUseNavigation : false
			 * MemoNoChat : false
			 * MemoNoMusic : false
			 * NoRV : false
			 */

			private boolean Trunk;
			private boolean Pet;
			private boolean WheelChair;
			private boolean VIP;
			private boolean DeliverGoods;
			private boolean MoveHouse;
			private boolean DriveAgent;
			private boolean WomenDriver;
			private boolean ElectricalConn;
			private boolean Coupon;
			private boolean AirportDropOff;
			private boolean BabyTeam;
			private boolean PhoneCharging;
			private boolean AirCleaner;
			private boolean ResponseNoCar;
			private boolean MemoNeedAssist;
			private boolean MemoNoRouteSpecified;
			private boolean MemoUseNavigation;
			private boolean MemoNoChat;
			private boolean MemoNoMusic;
			private boolean NoRV;
		}
	}
}
