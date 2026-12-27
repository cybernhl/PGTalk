import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.codec.digest.DigestUtils;
import org.junit.Test;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.third.model.taxi.TaxiAddress;
import org.springblade.third.model.taxi.TaxiSpecOrder;
import org.springblade.third.model.taxi.dto.ExTaxiCallOrder;
import org.springblade.third.model.taxi.dto.TaxiCallOrder;
import org.springblade.third.model.taxi.vo.TaxiExEstimatedResultVO;
import org.springblade.third.model.taxi.vo.TaxiOrderSrvListResultVO;
import org.springblade.third.model.taxi.vo.TaxiParamResultVO;
import org.springblade.third.model.taxi.vo.TaxiYellowEstimatedResultVO;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/12/06 11:52
 */
public class TaxiTest {

	public static final String ServiceToken = "74ZUcIg7DdOwc9mgJ3jns05z1k0=";
	public static final String UserId = "21912";
	public static final String CompanyId = "59";
	public static final String CompanySecret = "REDACTED-SEE-ORIGINAL-ARCHIVE";
	public static final String ServiceId = "1";
	public static final String OCSType = "PGT";
	public static final String AccessToken = "60130ccd004a4511bf40b959bbf36b7d";

	// {"AccessToken":"9e3a19e287a2459f98e260f7738ac6a7","Expired":"2021-12-06T20:13:54.937","ExpiredUTCT":1638792834937,"ServerUTCT":1638786834943,"Result":{"State":0,"Msg":"成功"}}

	@Test
	public void 獲取授權() {
		String url = "https://app-apitest.taiwantaxi.com.tw/DispatchAuth";
		String encrypt = CompanySecret + ServiceToken + UserId;
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("CompanyId", CompanyId);
		params.put("ServiceToken", ServiceToken);
		params.put("Signature", Signature);
		params.put("UserId", UserId);
		// {"ServiceToken":"74ZUcIg7DdOwc9mgJ3jns05z1k0","CompanyId":"59","UserId":"21912","Signature":"f9338TV09JBqnrgUsZUf7idCcCY="}
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().asString();
		System.out.println(result);
	}

	@Test
	public void 獲取服務地區() {
		String url = "https://app-apitest.taiwantaxi.com.tw/Settings/OrderSrvList";
		String encrypt = CompanySecret + ServiceToken + AccessToken + "Settings";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("SrvType", 2);
		params.put("AccessToken", AccessToken);
		params.put("Signature", Signature);
		params.put("UserId", UserId);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().asString();
		TaxiOrderSrvListResultVO taxiOrderSrvListResultVO = JSON.parseObject(result, TaxiOrderSrvListResultVO.class);
		System.out.println(Func.toJson(taxiOrderSrvListResultVO));
	}

	@Test
	public void 獲取系統參數() {
		String url = "https://app-apitest.taiwantaxi.com.tw/Settings/Common";
		String encrypt = CompanySecret + ServiceToken + AccessToken + "Settings";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("SrvType", 2);
		params.put("AccessToken", AccessToken);
		params.put("Signature", Signature);
		params.put("UserId", UserId);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.bodyString(body).execute()
			.onFailed(((request, e) -> {
				e.printStackTrace();
			}))
			.onSuccess(ResponseSpec::asString);
		TaxiParamResultVO taxiParamResultVO = JSON.parseObject(result, TaxiParamResultVO.class);
		System.out.println(Func.toJson(taxiParamResultVO));
	}

	@Test
	public void 小黃車資預估() {
		String url = "https://app-apitest.taiwantaxi.com.tw/EstimatedFare/Taxi";
		String encrypt = CompanySecret + ServiceToken + AccessToken + "EstimatedFare";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", UserId);
		params.put("Time", DateUtils.formatDateTime(LocalDateTime.now()));
		params.put("GoogleResult", true);
		params.put("Mode", 0);
		params.put("CityID", 1);
		params.put("OnAddr", "台北市市府路 1 號");
		params.put("OffAddr", "台北市中正區重慶南路一段 122 號");
		params.put("AccessToken", AccessToken);
		params.put("Signature", Signature);
		String body = JSON.toJSONString(params);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().asString();
		TaxiYellowEstimatedResultVO taxiParamResultVO = JSON.parseObject(result, TaxiYellowEstimatedResultVO.class);
		System.out.println(Func.toJson(taxiParamResultVO));
	}

	@Test
	public void 多元的士資預估() {
		String url = "https://app-apitest.taiwantaxi.com.tw/EstimatedFare/Ex";
		String encrypt = CompanySecret + ServiceToken + AccessToken + "EstimatedFare";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", UserId);
		params.put("Time", DateUtils.formatDateTime(LocalDateTime.now()));
		params.put("CarType", 0);
		params.put("SpecOrder", new TaxiSpecOrder().setBabyTeam(true));
		params.put("GoogleResult", true);
		params.put("IsQuotation", false);
		params.put("Fee", 0);
		params.put("CityID", 2);
		params.put("OnAddr", new TaxiAddress()
			.setIsFuzzy(true).setFuzzyAddr("台北市南港區八德路四段768巷5號").setLat(25.045949).setLng(121.467037)
		);
		params.put("OffAddr", new TaxiAddress()
			.setIsFuzzy(true).setFuzzyAddr("台北市信義區忠孝東路五段510號").setLat(25.06442).setLng(121.503654));
		params.put("AccessToken", AccessToken);
		params.put("Signature", Signature);
		String body = JSON.toJSONString(params);
		System.out.println(body);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().asString();
		TaxiExEstimatedResultVO taxiParamResultVO = JSON.parseObject(result, TaxiExEstimatedResultVO.class);
		System.out.println(Func.toJson(taxiParamResultVO));
	}

	@Test
	public void 呼叫小黃車() {
		String url = "https://app-apitest.taiwantaxi.com.tw/DispatchOrder";
		String encrypt = CompanySecret + ServiceToken + AccessToken + "Order";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", UserId);
		params.put("ExtInfo", false);
		params.put("AutoDispatch", false);
		params.put("AccessToken", AccessToken);
		params.put("Signature", Signature);
		params.put("Order", new TaxiCallOrder()
			.setCustPhone("0900666444").setCustName("Xiao Ming Wang").setCustTitle("Mr.")
			.setSvcType(0).setAmount(1).setBookTime(DateUtils.formatDateTime(LocalDateTime.now()))
			.setAddress(new TaxiAddress()
				.setIsFuzzy(true).setFuzzyAddr("115台北市南港區八德路四段768巷5號").setLat(25.0499662).setLng(121.5784197))
			.setMemo("請在銀行門口等").setPaidType(0).setSpecOrder(new TaxiSpecOrder().setBabyTeam(false))
		);
		String body = JSON.toJSONString(params);
		System.out.println(body);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().asString();
		System.out.println(result);
	}

	@Test
	public void 呼叫多元() {
		String url = "https://app-apitest.taiwantaxi.com.tw/DispatchOrder/Ex";
		String encrypt = CompanySecret + ServiceToken + AccessToken + "Order";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", UserId);
		params.put("ExtInfo", false);
		params.put("AutoDispatch", false);
		params.put("AccessToken", AccessToken);
		params.put("Signature", Signature);
		params.put("Order", new ExTaxiCallOrder().setCarType(1).setRate(1)
			.setCustPhone("0900666444").setCustName("Xiao Ming Wang").setCustTitle("Mr.")
			.setSvcType(0).setAmount(1).setBookTime(DateUtils.formatDateTime(LocalDateTime.now()))
			.setAddress(new TaxiAddress()
				.setIsFuzzy(true).setFuzzyAddr("105台北市松山區松山路11號").setLat(25.0492888).setLng(121.5760947))
			.setMemo("請在銀行門口等").setPaidType(0).setSpecOrder(new TaxiSpecOrder()));
		String body = JSON.toJSONString(params);
		System.out.println(body);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().asString();
		System.out.println(result);
	}

	@Test
	public void 訂單查詢() {
		String url = "https://app-apitest.taiwantaxi.com.tw/DispatchQuery";
		String encrypt = CompanySecret + ServiceToken + AccessToken + "Query";
		String Signature = Base64Util.encodeToString(DigestUtils.sha1(encrypt));
		Map<String, Object> params = Maps.newHashMap();
		params.put("UserId", UserId);
		params.put("AccessToken", AccessToken);
		params.put("Signature", Signature);
		params.put("NotConvTraState9", true);
		params.put("Lng", 121.5784197);
		params.put("Lat", 25.0499662);
		String body = JSON.toJSONString(params);
		System.out.println(body);
		String result = HttpRequest.post(url)
			.disableSslValidation().bodyString(body).execute().asString();
		System.out.println(result);
	}
}
