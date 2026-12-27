package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 計程車費用預估
 *
 * @author Tyd
 * @date 2021/12/07 10:55
 */
@NoArgsConstructor
@Data
public class TaxiExEstimatedResultVO extends TaxiResultVO implements Serializable {

	/**
	 * Data : {"GoogleJson":"{\"geocoded_waypoints\":[{\"geocoder_status\":\"OK\",\"place_id\":\"zS2mCuHGTI9ir+YEaRsYrPM6cQ==\",\"types\":[\"street_address\"]},{\"geocoder_status\":\"OK\",\"place_id\":\"zS2mCuHGTI9ir5QgaRsYrPM9WA==\",\"types\":[\"street_address\"]}],\"routes\":[{\"copyrights\":\"地圖資料©2021 KingwayTek\",\"bounds\":{\"northeast\":{\"lat\":25.039842209759311,\"lng\":121.56368904110643},\"southwest\":{\"lat\":25.037751217490484,\"lng\":121.51287284639757}},\"legs\":[{\"distance\":{\"text\":\"5.6 公里\",\"value\":5567},\"duration\":{\"text\":\"12 分鐘\",\"value\":728},\"start_address\":\"台北市信義區市府路1號\",\"start_location\":{\"lat\":25.037594376223119,\"lng\":121.56364903849565},\"end_address\":\"台北市中正區重慶南路一段122號\",\"end_location\":{\"lat\":25.039836679082018,\"lng\":121.5128815189815},\"steps\":[{\"html_instructions\":\"向北走市府路\",\"polyline\":{\"points\":\"}cywCy{}dVqHG\"},\"distance\":{\"text\":\"169 公尺\",\"value\":169},\"duration\":{\"text\":\"1 分鐘\",\"value\":55},\"start_location\":{\"lat\":25.037594376223119,\"lng\":121.56364903849565},\"end_location\":{\"lat\":25.039119978090181,\"lng\":121.56368573996721},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"turn-left\",\"html_instructions\":\"左轉松高路\",\"polyline\":{\"points\":\"omywCa|}dVM??^?`@?|@ChBCdE\"},\"distance\":{\"text\":\"225 公尺\",\"value\":225},\"duration\":{\"text\":\"1 分鐘\",\"value\":57},\"start_location\":{\"lat\":25.039119978090181,\"lng\":121.56368573996721},\"end_location\":{\"lat\":25.039227464402931,\"lng\":121.56152591320344},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"turn-left\",\"html_instructions\":\"左轉逸仙路\",\"polyline\":{\"points\":\"enywCqn}dVL?vHF\"},\"distance\":{\"text\":\"179 公尺\",\"value\":179},\"duration\":{\"text\":\"1 分鐘\",\"value\":36},\"start_location\":{\"lat\":25.039227464402931,\"lng\":121.56152591320344},\"end_location\":{\"lat\":25.037602554642458,\"lng\":121.56148878628005},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"turn-right\",\"html_instructions\":\"右轉仁愛路四段\",\"polyline\":{\"points\":\"_dywCin}dVBr@KrTA^?F?D@n@EpJIvNEvHAT@V@TAxE?LY\\\\Mt@?X\"},\"distance\":{\"text\":\"1.2 公里\",\"value\":1234},\"duration\":{\"text\":\"2 分鐘\",\"value\":121},\"start_location\":{\"lat\":25.037602554642458,\"lng\":121.56148878628005},\"end_location\":{\"lat\":25.037954986538839,\"lng\":121.54932137566995},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"roundabout-right\",\"html_instructions\":\"進入圓環朝十二點鐘方向出去，行駛仁愛路四段\",\"polyline\":{\"points\":\"efywCgb{dVSDKFOPKPGPCN@\\\\D\\\\HNLLLHJBFpABn@AnHA`@GhL?\\\\\"},\"distance\":{\"text\":\"596 公尺\",\"value\":596},\"duration\":{\"text\":\"1 分鐘\",\"value\":73},\"start_location\":{\"lat\":25.037954986538839,\"lng\":121.54932137566995},\"end_location\":{\"lat\":25.038020573183868,\"lng\":121.54376236187569},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"straight\",\"html_instructions\":\"直行仁愛路三段\",\"polyline\":{\"points\":\"sfywCo_zdVAZIfOEjFAhE?|B@d@E`AAt@GhP?bCCzCBVFN?P\"},\"distance\":{\"text\":\"1.1 公里\",\"value\":1096},\"duration\":{\"text\":\"2 分鐘\",\"value\":113},\"start_location\":{\"lat\":25.038020573183868,\"lng\":121.54376236187569},\"end_location\":{\"lat\":25.038150163540838,\"lng\":121.532911860673},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"straight\",\"html_instructions\":\"直行仁愛路二段\",\"polyline\":{\"points\":\"mgywCu{wdVALAH?N?PIjR?\\\\ApD?T?XKzPA`@\"},\"distance\":{\"text\":\"779 公尺\",\"value\":779},\"duration\":{\"text\":\"1 分鐘\",\"value\":86},\"start_location\":{\"lat\":25.038150163540838,\"lng\":121.532911860673},\"end_location\":{\"lat\":25.038303969058227,\"lng\":121.52521270597911},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"straight\",\"html_instructions\":\"直行仁愛路一段\",\"polyline\":{\"points\":\"khywCqkvdVo@tIAPk@jICTARCr@iA~PCfA@h@\"},\"distance\":{\"text\":\"753 公尺\",\"value\":753},\"duration\":{\"text\":\"1 分鐘\",\"value\":76},\"start_location\":{\"lat\":25.038303969058227,\"lng\":121.52521270597911},\"end_location\":{\"lat\":25.039196564361649,\"lng\":121.51783373841066},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"roundabout-right\",\"html_instructions\":\"進入圓環朝一點鐘方向出去，行駛凱達格蘭大道\",\"polyline\":{\"points\":\"_nywCm}tdVIP?H?RJPFFI`@G\\\\kAnHCJIz@i@rGWlD\"},\"distance\":{\"text\":\"504 公尺\",\"value\":504},\"duration\":{\"text\":\"2 分鐘\",\"value\":95},\"start_location\":{\"lat\":25.039196564361649,\"lng\":121.51783373841066},\"end_location\":{\"lat\":25.040016793773017,\"lng\":121.51301109585818},\"travel_mode\":\"DRIVING\"},{\"maneuver\":\"turn-left\",\"html_instructions\":\"左轉重慶南路一段，目的地位於右側\",\"polyline\":{\"points\":\"csywCi_tdVARb@B@@\"},\"distance\":{\"text\":\"32 公尺\",\"value\":32},\"duration\":{\"text\":\"1 分鐘\",\"value\":16},\"start_location\":{\"lat\":25.040016793773017,\"lng\":121.51301109585818},\"end_location\":{\"lat\":25.039836679082018,\"lng\":121.5128815189815},\"travel_mode\":\"DRIVING\"}],\"traffic_speed_entry\":[],\"via_waypoint\":[]}],\"overview_polyline\":{\"points\":\"}cywCy{}dV_IGGnLdIFBr@MrU@|@OhZGlIBl@AfFY\\\\Mt@?X_@LOPKPK`@Fz@V\\\\LHJBJ`CAnH[xf@?lJGvBKhYJf@?PCVKl[KzPA`@cB|UCr@iA~PCfA@h@IP?\\\\RXaBzJkA|NARd@D\"},\"summary\":\"仁愛路四段\",\"warnings\":[],\"waypoint_order\":[]}],\"status\":\"OK\"}","SourceJson":null,"IsAdditional":false,"StartAddr":"台北市信義區市府路1號","EndAddr":"台北市中正區重慶南路一段122號","StartY":25.0375943762231,"StartX":121.563649038496,"EndY":25.039836679082,"EndX":121.512881518982,"Distance":5567,"Duration":728,"FareA":180,"FareB":235,"Rate":1,"CarType":null,"HD006A":350,"HD006B":351,"IsBabyTeam":false,"Quotation":null,"CustLV":null,"beforeDiscountRate":null,"Routes":null}
	 */

	private Data Data;

	private List<Data> DataList;

	@NoArgsConstructor
	@lombok.Data
	public static class Data implements Serializable {
		/**
		 * GoogleJson : {"geocoded_waypoints":[{"geocoder_status":"OK","place_id":"zS2mCuHGTI9ir+YEaRsYrPM6cQ==","types":["street_address"]},{"geocoder_status":"OK","place_id":"zS2mCuHGTI9ir5QgaRsYrPM9WA==","types":["street_address"]}],"routes":[{"copyrights":"地圖資料©2021 KingwayTek","bounds":{"northeast":{"lat":25.039842209759311,"lng":121.56368904110643},"southwest":{"lat":25.037751217490484,"lng":121.51287284639757}},"legs":[{"distance":{"text":"5.6 公里","value":5567},"duration":{"text":"12 分鐘","value":728},"start_address":"台北市信義區市府路1號","start_location":{"lat":25.037594376223119,"lng":121.56364903849565},"end_address":"台北市中正區重慶南路一段122號","end_location":{"lat":25.039836679082018,"lng":121.5128815189815},"steps":[{"html_instructions":"向北走市府路","polyline":{"points":"}cywCy{}dVqHG"},"distance":{"text":"169 公尺","value":169},"duration":{"text":"1 分鐘","value":55},"start_location":{"lat":25.037594376223119,"lng":121.56364903849565},"end_location":{"lat":25.039119978090181,"lng":121.56368573996721},"travel_mode":"DRIVING"},{"maneuver":"turn-left","html_instructions":"左轉松高路","polyline":{"points":"omywCa|}dVM??^?`@?|@ChBCdE"},"distance":{"text":"225 公尺","value":225},"duration":{"text":"1 分鐘","value":57},"start_location":{"lat":25.039119978090181,"lng":121.56368573996721},"end_location":{"lat":25.039227464402931,"lng":121.56152591320344},"travel_mode":"DRIVING"},{"maneuver":"turn-left","html_instructions":"左轉逸仙路","polyline":{"points":"enywCqn}dVL?vHF"},"distance":{"text":"179 公尺","value":179},"duration":{"text":"1 分鐘","value":36},"start_location":{"lat":25.039227464402931,"lng":121.56152591320344},"end_location":{"lat":25.037602554642458,"lng":121.56148878628005},"travel_mode":"DRIVING"},{"maneuver":"turn-right","html_instructions":"右轉仁愛路四段","polyline":{"points":"_dywCin}dVBr@KrTA^?F?D@n@EpJIvNEvHAT@V@TAxE?LY\\Mt@?X"},"distance":{"text":"1.2 公里","value":1234},"duration":{"text":"2 分鐘","value":121},"start_location":{"lat":25.037602554642458,"lng":121.56148878628005},"end_location":{"lat":25.037954986538839,"lng":121.54932137566995},"travel_mode":"DRIVING"},{"maneuver":"roundabout-right","html_instructions":"進入圓環朝十二點鐘方向出去，行駛仁愛路四段","polyline":{"points":"efywCgb{dVSDKFOPKPGPCN@\\D\\HNLLLHJBFpABn@AnHA`@GhL?\\"},"distance":{"text":"596 公尺","value":596},"duration":{"text":"1 分鐘","value":73},"start_location":{"lat":25.037954986538839,"lng":121.54932137566995},"end_location":{"lat":25.038020573183868,"lng":121.54376236187569},"travel_mode":"DRIVING"},{"maneuver":"straight","html_instructions":"直行仁愛路三段","polyline":{"points":"sfywCo_zdVAZIfOEjFAhE?|B@d@E`AAt@GhP?bCCzCBVFN?P"},"distance":{"text":"1.1 公里","value":1096},"duration":{"text":"2 分鐘","value":113},"start_location":{"lat":25.038020573183868,"lng":121.54376236187569},"end_location":{"lat":25.038150163540838,"lng":121.532911860673},"travel_mode":"DRIVING"},{"maneuver":"straight","html_instructions":"直行仁愛路二段","polyline":{"points":"mgywCu{wdVALAH?N?PIjR?\\ApD?T?XKzPA`@"},"distance":{"text":"779 公尺","value":779},"duration":{"text":"1 分鐘","value":86},"start_location":{"lat":25.038150163540838,"lng":121.532911860673},"end_location":{"lat":25.038303969058227,"lng":121.52521270597911},"travel_mode":"DRIVING"},{"maneuver":"straight","html_instructions":"直行仁愛路一段","polyline":{"points":"khywCqkvdVo@tIAPk@jICTARCr@iA~PCfA@h@"},"distance":{"text":"753 公尺","value":753},"duration":{"text":"1 分鐘","value":76},"start_location":{"lat":25.038303969058227,"lng":121.52521270597911},"end_location":{"lat":25.039196564361649,"lng":121.51783373841066},"travel_mode":"DRIVING"},{"maneuver":"roundabout-right","html_instructions":"進入圓環朝一點鐘方向出去，行駛凱達格蘭大道","polyline":{"points":"_nywCm}tdVIP?H?RJPFFI`@G\\kAnHCJIz@i@rGWlD"},"distance":{"text":"504 公尺","value":504},"duration":{"text":"2 分鐘","value":95},"start_location":{"lat":25.039196564361649,"lng":121.51783373841066},"end_location":{"lat":25.040016793773017,"lng":121.51301109585818},"travel_mode":"DRIVING"},{"maneuver":"turn-left","html_instructions":"左轉重慶南路一段，目的地位於右側","polyline":{"points":"csywCi_tdVARb@B@@"},"distance":{"text":"32 公尺","value":32},"duration":{"text":"1 分鐘","value":16},"start_location":{"lat":25.040016793773017,"lng":121.51301109585818},"end_location":{"lat":25.039836679082018,"lng":121.5128815189815},"travel_mode":"DRIVING"}],"traffic_speed_entry":[],"via_waypoint":[]}],"overview_polyline":{"points":"}cywCy{}dV_IGGnLdIFBr@MrU@|@OhZGlIBl@AfFY\\Mt@?X_@LOPKPK`@Fz@V\\LHJBJ`CAnH[xf@?lJGvBKhYJf@?PCVKl[KzPA`@cB|UCr@iA~PCfA@h@IP?\\RXaBzJkA|NARd@D"},"summary":"仁愛路四段","warnings":[],"waypoint_order":[]}],"status":"OK"}
		 * SourceJson : null
		 * IsAdditional : false
		 * StartAddr : 台北市信義區市府路1號
		 * EndAddr : 台北市中正區重慶南路一段122號
		 * StartY : 25.0375943762231
		 * StartX : 121.563649038496
		 * EndY : 25.039836679082
		 * EndX : 121.512881518982
		 * Distance : 5567
		 * Duration : 728
		 * FareA : 180
		 * FareB : 235
		 * Rate : 1
		 * CarType : null
		 * HD006A : 350
		 * HD006B : 351
		 * IsBabyTeam : false
		 * Quotation : null
		 * CustLV : null
		 * beforeDiscountRate : null
		 * Routes : null
		 */

		private String GoogleJson;
		private Object SourceJson;
		private boolean IsAdditional;
		private String StartAddr;
		private String EndAddr;
		private double StartY;
		private double StartX;
		private double EndY;
		private double EndX;
		private int Distance;
		private int Duration;
		private int FareA;
		private int FareB;
		private int Rate;
		private Object CarType;
		private int HD006A;
		private int HD006B;
		private boolean IsBabyTeam;
		private Object Quotation;
		private Object CustLV;
		private Object beforeDiscountRate;
		private Object Routes;
	}
}
