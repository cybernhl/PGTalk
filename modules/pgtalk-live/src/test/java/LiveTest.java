import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import org.junit.Test;
import org.springblade.common.utils.AESUtil;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.ThreadUtil;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.dto.AgoraRequestDTO;
import org.springblade.im.live.vo.AgoraMessagePayload;
import org.springblade.live.agora.token.RtcTokenBuilder;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@SuppressWarnings({ "unchecked", "unused" })
public class LiveTest {

	public static String 请求资源id测试(String cname, String uid) {
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
				.cname(AgoraConstant.LIVE + cname)
				.uid(uid)
				.clientRequest(AgoraRequestDTO.ClientRequest.builder()
						.resourceExpiredHour(24)
						.build())
				.build();
		System.out.println(new Gson().toJson(agoraRequestDTO));
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/acquire";
		HttpResponse<JsonNode> response = Unirest.post(url)
				.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
				.header("content-type", "application/json")
				.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
				.body(agoraRequestDTO)
				.asJson();
		if (response.isSuccess()) {
			kong.unirest.json.JSONObject jsonObject = response.getBody().getObject();
			return jsonObject.getString("resourceId");
		}
		return "";
	}

	public static String 声网鉴黄審核测试(String resourceId) {
		RtcTokenBuilder token = new RtcTokenBuilder();
		String result = token.buildTokenWithUserAccount("0531a2f66e92499e8ef6aa71fd934623", "2dfad8803c244859af9dc870e835f128",
				"10060110", "21500", RtcTokenBuilder.Role.Role_Subscriber, 0);
		ArrayList<String> fileNamePrefix = Lists.newArrayList();
		fileNamePrefix.add("agora");
		fileNamePrefix.add("review");
		fileNamePrefix.add(DateUtils.format(DateUtils.now(), "yyyyMMdd"));
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
				.cname("10060110")
				.uid("21500")
				.clientRequest(AgoraRequestDTO.ClientRequest.builder()
						.token(result)
						.appsCollection(AgoraRequestDTO.ClientRequest.AppsCollection.builder()
								.combinationPolicy("default")
//								.combinationPolicy("storage_and_moderation")
								.build())
						/*.storageConfig(AgoraRequestDTO.ClientRequest.StorageConfig.builder()
								.vendor(2)
								.region(10)
								.bucket("fubishi")
								.accessKey("LTAIptmCqOZzJZNW")
								.secretKey("utma9SPe8qjHqAMccYKNlQzjG3arSE")
								.fileNamePrefix(fileNamePrefix)
								.errorHandlePolicy("error_ignore")
								.build())*/
						.recordingConfig(AgoraRequestDTO.ClientRequest.RecordingConfig.builder()
								.channelType(1)
								.streamTypes(1)
								.captureInterval(10)
								.build())
						.moderationConfig(AgoraRequestDTO.ClientRequest.ModerationConfig.builder()
								.moderationStreamType(1)
								.vendor("agora")
								.callbackAddr("http://47.241.14.123/wmsMobilePro/common/callback")
								.errorHandlePolicy("error_abort")
								.agoraApiParams(AgoraRequestDTO.ClientRequest.ModerationConfig.AgoraApiParams.builder()
										.apiVersion("v1")
										.apiData(AgoraRequestDTO.ClientRequest.ModerationConfig.AgoraApiParams.ApiData.builder()
												.type("PORN")
												.callbackParam(AgoraRequestDTO.ClientRequest.ModerationConfig.AgoraApiParams.ApiData.CallbackParam.builder()
														.cname("10060110")
														.build())
												.build())
										.build())
								.build())
						.build())
				.build();
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/mode/{mode}/start";
		HttpResponse<JsonNode> response = Unirest.post(url)
				.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
				.header("content-type", "application/json;charset=utf-8")
				.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
				.routeParam("resourceid", resourceId)
				.routeParam("mode", "individual")
				.body(agoraRequestDTO)
				.asJson();
		if (response.isSuccess()) {
			return response.getBody().getObject().getString("sid");
		}
		return "";
	}

	public static void 直播鑒黃查詢(String resourceId, String sid) {
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/sid/{sid}/mode/{mode}/query";
		HttpResponse<String> response = Unirest.get(url)
				.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
				.header("content-type", "application/json;charset=utf-8")
				.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
				.routeParam("resourceid", resourceId)
				.routeParam("mode", "individual")
				.routeParam("sid", sid)
				.asString();
		if (response.isSuccess()) {
			System.out.println(response.getBody());
		}
	}

	@Test
	public void test11111() {
		String resourceId = 请求资源id测试("10000011", "21500");
		String sid = 声网鉴黄審核测试(resourceId);
		直播鑒黃查詢(resourceId, sid);
//		直播鑒黃查詢(resourceId, sid);
		System.out.println(resourceId + "\n" + sid);
	}

	@Test
	public void test2() {
		String resourceId = "Etkl6g-zSB7EpP-Da1zN63dq8zdhhwI1ia8deuCa71RI8gqx8y71fRsiLlEqNfRFwiFh5cSRG0BfxAdlNC_LfiwlQ3j5a4C1pP7RGJMWqTHsZpuhVl5VxjTh1n7pJbAgWjuuS1Uf9irSq8jome27yX4FqJVtvA4U6tJEuuI5vTQOO_xQp5A_iBlun4SRVDw77h1ijvcvHFTKd6sG2FxkeUi1YL9M2pNPBKqeorDbVOp1byt3KhleOimj8-wW71BraOwtexNkAiN1oW7JaFvRYOJ4otQGk_4V42lB5oh9kTJMnbsvy0w6nvqJ-3PTW43F";
		String sid = "e73ab018b94553fc2711268c8a1dbb4f";
		直播鑒黃查詢(resourceId, sid);
	}

	@Test
	public void 中信回调测试() {

		String body = "10711845580620980928001017799     00000000011980009809260831308222732564C+964100803010540000000000000000           81498000000000000000000000000000";
		String metaData = body.trim();
		System.out.println(metaData);


		String accountNo = metaData.substring(20, 34);
		System.out.println(accountNo);
		String money = metaData.substring(34, 49);
		System.out.println(money);
		String tradeDate = metaData.substring(49, 56);
		System.out.println(tradeDate);
		String tradeTime = metaData.substring(56, 62);
		System.out.println(tradeTime);
		String sign = metaData.substring(73, 74);
		System.out.println(sign);
		String fromAccount = metaData.substring(85, 104);
		System.out.println(fromAccount);


	}

	@Test
	public void 生成RTC() {

		RtcTokenBuilder token = new RtcTokenBuilder();
		String appId = "0531a2f66e92499e8ef6aa71fd934623";
		String appCertificate = "323b8a1c2f134eb5a52521484e3a1ec4";
		String channelName = "10000011";
		String account = "21500";
		String result = token.buildTokenWithUserAccount(appId, appCertificate,
				channelName, account, RtcTokenBuilder.Role.Role_Subscriber, 0);
		System.out.println(result);
	}

	@Test
	public void 理发店测试() throws Exception {

		String content = "{\"phone_number\":\"0918396979\"}";

		String key = "12345678901234567890123456789012";

		String iv = "1234567890123456";

		String encrypt = AESUtil.encryptHex(content, key, iv);

		Map<String, Object> map = Maps.newHashMap();
		map.put("TradeInfo", encrypt);
		map.put("Version", "1001");

		String body = new Gson().toJson(map);
		System.out.println(body);
		String url = "http://test.jmcut.com/frmGetPOSTPGtalk/pgIndex2Test.aspx";
		HttpResponse<String> response = Unirest.post(url)
//				.field("TradeInfo", encrypt)
//				.field("Version", "1001")
				.fields(map)
				.asString();
		System.out.println(response.getBody());
	}

	public String 云端录制API(String cname, String uid, String resourceId) {

		RtcTokenBuilder token = new RtcTokenBuilder();
		String result = token.buildTokenWithUserAccount("0531a2f66e92499e8ef6aa71fd934623", "a97d89d53cc14ef08611c95950e109d7",
			cname, uid, RtcTokenBuilder.Role.Role_Subscriber, 0);
		ArrayList<String> fileNamePrefix = Lists.newArrayList();
		fileNamePrefix.add("agora");
		fileNamePrefix.add("recording");
		fileNamePrefix.add(cname);
		fileNamePrefix.add(DateUtils.format(DateUtils.now(), "yyyyMMdd"));
		ArrayList<String> avFileType = Lists.newArrayList();
		avFileType.add("hls");
		avFileType.add("mp4");
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + cname)
			.uid(uid)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
//				.token(result)
				.storageConfig(AgoraRequestDTO.ClientRequest.StorageConfig.builder()
					.vendor(2)
					.region(10)
					.bucket("fubishi")
					.accessKey("LTAIptmCqOZzJZNW")
					.secretKey("utma9SPe8qjHqAMccYKNlQzjG3arSE")
					.fileNamePrefix(fileNamePrefix)
					.build())
				.recordingConfig(AgoraRequestDTO.ClientRequest.RecordingConfig.builder()
					.channelType(1)
					.streamTypes(2)
					.maxIdleTime(Func.toInt(TimeUnit.MINUTES.toSeconds(10)))
					.privateParams(Func.toJson(AgoraRequestDTO.ClientRequest.RecordingConfig.PrivateParams.builder()
						.correctEXTINF(true).build()))
					.transcodingConfig(AgoraRequestDTO.ClientRequest.RecordingConfig.TranscodingConfig.builder()
						.width(1920)
						.height(1080)
						.fps(60)
						.bitrate(6500)
						.build())
					.build())
				.recordingFileConfig(AgoraRequestDTO.ClientRequest.RecordingFileConfig.builder()
					.avFileType(avFileType)
					.build())
				.build())
			.build();
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/mode/{mode}/start";
		HttpResponse<JsonNode> response = Unirest.post(url)
			.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
			.header("content-type", "application/json;charset=utf-8")
			.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "mix")
			.body(agoraRequestDTO)
			.asJson();

		if (response.isSuccess()) {
			return response.getBody().getObject().getString("sid");
		}
		return "";
	}

	public String 云端頁面录制API(String cname, String uid, String resourceId) {
		List<AgoraRequestDTO.ExtensionServiceConfig.ExtensionServices> extensionServices = new ArrayList<>();
		extensionServices.add(AgoraRequestDTO.ExtensionServiceConfig.ExtensionServices.builder()
				.serviceName("web_recorder_service")
			.serviceParam(AgoraRequestDTO.ExtensionServiceConfig.ExtensionServices.ServiceParam.builder()
				.url("https://cs.pgtalk.com/webPurchase/pc/home?token=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxMDMxMjIyOSIsImlhdCI6MTY2NTk3MjI4NywiZXhwIjoxNjY4NTY0Mjg3fQ.XSKxaHZfQcYGC2l0HpIw5c0q_pGoeNnSL6Vtb8wC7vYcWIHELPKg8Y96tySXo1B5gnpKJwDo1ZgA95VQJQ6d3A")
				.audioProfile(0).maxRecordingHour(1).videoHeight(1080).videoWidth(1920).build()).build());
		RtcTokenBuilder token = new RtcTokenBuilder();
		String result = token.buildTokenWithUserAccount("0531a2f66e92499e8ef6aa71fd934623", "a97d89d53cc14ef08611c95950e109d7",
			cname, uid, RtcTokenBuilder.Role.Role_Subscriber, 0);
		ArrayList<String> fileNamePrefix = Lists.newArrayList();
		fileNamePrefix.add("agora");
		fileNamePrefix.add("recording");
		fileNamePrefix.add(cname);
		fileNamePrefix.add("1");
		ArrayList<String> avFileType = Lists.newArrayList();
		avFileType.add("hls");
		avFileType.add("mp4");
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + cname)
			.uid(uid)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.token(result)
				.storageConfig(AgoraRequestDTO.ClientRequest.StorageConfig.builder()
					.vendor(2)
					.region(10)
					.bucket("fubishi")
					.accessKey("LTAIptmCqOZzJZNW")
					.secretKey("utma9SPe8qjHqAMccYKNlQzjG3arSE")
					.fileNamePrefix(fileNamePrefix)
					.build())
				.extensionServiceConfig(AgoraRequestDTO.ExtensionServiceConfig.builder()
					.errorHandlePolicy("error_abort")
					.extensionServices(extensionServices)
					.build())
				.recordingFileConfig(AgoraRequestDTO.ClientRequest.RecordingFileConfig.builder()
					.avFileType(avFileType)
					.build())
				.build())
			.build();
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/mode/{mode}/start";
		HttpResponse<JsonNode> response = Unirest.post(url)
			.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
			.header("content-type", "application/json;charset=utf-8")
			.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "web")
			.body(agoraRequestDTO)
			.asJson();

		if (response.isSuccess()) {
			return response.getBody().getObject().getString("sid");
		}
		return "";
	}

	@Test
	public void 云端录制() {

		String cname = "10302223";
		String uid = AgoraConstant.CLOUD_RECORDING;
		String resourceId = "SvIqRL1rY_GPlEOtN4CPHzqeUSeDnvbLS79qxiLX7a5ZntWOoNSrwhQHCmnmZlV7KwCApjdXdmGCzRbkxOEJHnzUhpDvBLewMlB_n3wU1De74LND3anLvEvhQ_2nrs4B0uLrUufmEMIAEJwbFMaqgbfNvLQ-NuKrLQpRkPLBNAxRI1A78osz0fIxXXLmIoVZg0ipO3CsDYMR5e8rRXbqjUQAAxpLmw7Kno7-jVstTbQ";
		System.out.println(resourceId);

		System.out.println(云端录制API(cname, uid, resourceId));

	}

	@Test
	public void 錄屏查詢() {
		String resourceId= "VXQaArewxZr8GygOJyN0Cp9bSQjRDxL5ecmRv653s-1oU6jDQkaEzCkjUrK2rH0zFee_-ABqTBgAD3FHYYmOWFS0JxhOiwPjLzTwRR0f2uWf5rlnz9ACIt42jW-mhid9Tt8tI0OgKT9m5KGA3CsTh7hU4U8HScHVfd8YL3I6db8ZA8yINzAycRrIEG4bd40yTPogdcNqqJkTGxNusEForg8cxY0hRVG58g9B0l5Ehfk";
		String sid = "82bfeae9dd47c130c82156b3dedf8162";
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/sid/{sid}/mode/{mode}/query";
		HttpResponse<String> response = Unirest.get(url)
			.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
			.header("content-type", "application/json;charset=utf-8")
			.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "mix")
			.routeParam("sid", sid)
			.asString();
		if (response.isSuccess()) {
			System.out.println(response.getBody());
		}
	}

	@Test
	public void 停止錄屏() {
		String cname = "10302223";
		String uid = AgoraConstant.CLOUD_RECORDING;
		String resourceId= "Etkl6g-zSB7EpP-Da1zN66dQeF2tcTLZ_Wb8KZ0blJKlBPgB3UmpaoxS-dTgReDsLsxqfpyHgNAZBYO7G-JPAtWfgWbk3hJywgk85QgUIYyoa-YbuddjehOfKnR93wUgGjFMeuFDOj_z2-4flaTI2a0d4F1IJ99B5c6SVt_ulDV-fQpZsMHdHSId3budfroY_wht-i6K6FmS_XSTQgAOZKRZH0ArsmI3GaKzEqvwqw2wFZ1ChCFlM1oLqpvZR5v_OZiM-6GuFZ9InRmMUtnpqajLXazLBvDiRReKF7gC9Wwb_V4VRhGVMjRmoWK5UycJyBvbWFVy811WyxTvg62Vxuo93G75z_JKRYc7WIrcnt8";
		String sid = "4bdce4a4e646e17277dc9a9fd06e4f2d";
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/sid/{sid}/mode/{mode}/stop";
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + cname)
			.uid(uid)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.build())
			.build();
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
			.header("content-type", "application/json;charset=utf-8")
			.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "mix")
			.routeParam("sid", sid)
			.body(agoraRequestDTO)
			.asJson();
		System.out.println(response.isSuccess());
	}

	@Test
	public void 更新订阅名单() {
		String cname = "10000011";
		String uid = AgoraConstant.CLOUD_RECORDING;
		List<String> subscribe = Lists.newArrayList();
		subscribe.add(AgoraConstant.LIVE_SCREEN);
		String resourceId= "IqCWKgW2CD0KqnZm0lcCzQisVFotYiClVu2jIxWs5Rpidc9y5HhK1HEHAd77Fy1-E7EnHiW1m67KCLEuDPLef9Sjwi8uJ4KNDz1GwtU2zi-tzMmulcedY7kNbZJrW5EtSqv-XgrSVjiU7v-B5dB5wNaG5_wBZn3tD6PZkyMO6DWQj86py1mRO_4aM9lJVstetn-dIz2aFfllzI61qYto6BXe0GVYP7RWntnXd8zAOJm98QlZDHm_D0UWrObBw8ACXI2O22rFoB5dHnoCK3NUknri8iUUTHh8HRYLjinbKUi6NIczDqKN8Qz1ky4XSyi60nPhhc0eXAyLkB6z-MJbxDea_etf-KPiDKA6wDJEm0IC986PFdONAyUpX0nA0P62lLY-ewfBV2QXeEkf7pUMPoGgWXIlShz0kVFe-XtTovsusfvzxB-IXgyZc1AOqCXg";
		String sid = "044172386f4d3f37c323f9acfe5ff1f8";
		String url = "https://api.agora.io/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/sid/{sid}/mode/{mode}/update";
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + cname)
			.uid(uid)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.streamSubscribe(AgoraRequestDTO.ClientRequest.StreamSubscribe.builder()
					.audioUidList(AgoraRequestDTO.ClientRequest.StreamSubscribe.AudioUidList.builder()
						.subscribeAudioUids(subscribe)
						.build())
					.videoUidList(AgoraRequestDTO.ClientRequest.StreamSubscribe.VideoUidList.builder()
						.subscribeVideoUids(subscribe)
						.build())
					.build())
				.build())
			.build();
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
			.header("content-type", "application/json;charset=utf-8")
			.routeParam("appId", "0531a2f66e92499e8ef6aa71fd934623")
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "mix")
			.routeParam("sid", sid)
			.body(agoraRequestDTO)
			.asJson();
		System.out.println(response.isSuccess());
	}

	@Test
	public void 踢人() {
		Map<String, Object> params = new HashMap<>();
		params.put("appid", "97697848b6d64e9e96b31b851ec0f856");
		params.put("cname", "Live_374241");
		params.put("ip", "");
		params.put("time", 0);
		params.put("privileges", new String[]{"join_channel"});
		String url = "https://api.agora.io/dev/v1/kicking-rule";
		com.fasterxml.jackson.databind.JsonNode result = HttpRequest.post(url)
			.baseAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
			.bodyString(Func.toJson(params))
			.execute()
			.asJsonNode();
		String status = result.get("status").asText();
		System.out.println(status);
	}

	@Test
	public void 生成token() {
		String appId = "14234df5e48a4dfeac0762251fa73dd9";
		String appCertificate = "4b8f407c6fba4d30a7e6d847a741b56e";
		String channel = "90164041";
		String uid = "21503";
		RtcTokenBuilder token = new RtcTokenBuilder();
		String result = token.buildTokenWithUserAccount(appId, appCertificate,
			AgoraConstant.LIVE + channel, uid, RtcTokenBuilder.Role.Role_Subscriber, 0);
		System.out.println(result);
	}


	@Test
	public void 生成資源() {
		String appId = "0531a2f66e92499e8ef6aa71fd934623";
		String appCertificate = "a97d89d53cc14ef08611c95950e109d7";
		String customerId = "6c0e945585854be9992cf097f4268738";
		String customerSecret = "REDACTED-SEE-ORIGINAL-ARCHIVE";
		String url = "https://api.agora.io/dev/v2/project/0531a2f66e92499e8ef6aa71fd934623/rtm/message/history/query";

		String body = "{\n" +
			"  \"filter\": {\n" +
			"    \"destination\": \"Live_10000011\",\n" +
			"    \"start_time\": \"2022-06-27T00:00:00Z\",\n" +
			"    \"end_time\": \"2022-06-27T23:59:59Z\"\n" +
			"  },\n" +
			"  \"offset\": 6,\n" +
			"  \"limit\": 100,\n" +
			"  \"order\": \"asc\"\n" +
			"}";
		com.fasterxml.jackson.databind.JsonNode jsonNode = HttpRequest.post(url)
			.baseAuth(customerId,customerSecret)
			.bodyString(body).execute().asJsonNode();
		System.out.println(jsonNode.toString());

	}

	@Test
	public void 获取历史消息() {
		String appId = "0531a2f66e92499e8ef6aa71fd934623";
		String appCertificate = "a97d89d53cc14ef08611c95950e109d7";
		String customerId = "6c0e945585854be9992cf097f4268738";
		String customerSecret = "REDACTED-SEE-ORIGINAL-ARCHIVE";
		String url = "https://api.agora.io/dev/v2/project/0531a2f66e92499e8ef6aa71fd934623/rtm/message/history/query/MjcyNjM0OjE0Njk0MDA2";
		System.out.println(HttpRequest.get(url).baseAuth(customerId,customerSecret).execute().asJsonNode().toPrettyString());
	}

	@Test
	public void 获取历史消息数量() {
		String customerId = "0531a2f66e92499e8ef6aa71fd934623";
		String customerSecret = "REDACTED-SEE-ORIGINAL-ARCHIVE";
		String url = "https://api.agora.io/dev/v2/project/0531a2f66e92499e8ef6aa71fd934623/rtm/message/history/count?&destination=Live_360563&start_time=2021-12-30T00:00:00Z&end_time=2021-12-31T00:00:00Z";
		System.out.println(HttpRequest.get(url).baseAuth(customerId,customerSecret).execute().asJsonNode().toPrettyString());
	}

	@Test
	public void 時區轉換() {
		OffsetDateTime utcTime = LocalDateTime.now()
			.atZone(ZoneId.systemDefault())
			.toOffsetDateTime()
			.withOffsetSameInstant(ZoneOffset.UTC);
		System.out.println(utcTime);
	}

	@Test
	public void 測試() {
		String content = "eyJ0aXRsZSI6IuiPsuWHoeS4u-aSreWQjeato-WcqFBHVGFsa-eGseeDiOebtOaSreS4rSIsImxpdmVJZCI6IjM4MTMiLCJkZXNjcmlwdGlvbiI6Iua6nemAmuaWsOmrlOmplyDkuqvlj5flhY3osrvpgJroqIog6Kqe6Z-z6YCa6KmxIOimluioiumAmuipsSDnm7Tmkq3kupLli5Ug5raI6LK7562J5qiC6Laj77yMUEdUYWxr6K6T5rqd6YCa5pu05pyJ5YO55YC8IiwiYXZhdGFyIjoiaHR0cDovL2Nkbi5wZ3RhbGsuY29tL3BndGFsay91cGxvYWQvMjAyMTA3MTIvRTI2OTJGMDAtNEZCRC00Q0ZELTk0NEEtM0EwNDVEODBDNTdELmpwZyJ9";
		System.out.println(Base64Util.decodeUrlSafe(content));
	}

	@Test
	public void 測試頻道消息() {
		AgoraMessageDTO agoraMessageDTO = new AgoraMessageDTO();
		agoraMessageDTO.setChannel_name("Live_10000011");
		agoraMessageDTO.setEnable_historical_messaging(true);
		agoraMessageDTO.setPayload(Func.toJson(new AgoraMessagePayload()
			.setType(0)
			.setUserId(10000056)
			.setState(1)
			.setUserName("大大")
			.setHeadUrl("https://cdn.pgtalk.com/upload/20210203/c0ece1a6872327ce5a3900b550de0298.jpg")
			.setMessage("進入直播間")
			)
		);
		System.out.println(Func.toJson(agoraMessageDTO));
		String customerId = "6c0e945585854be9992cf097f4268738";
		String customerSecret = "REDACTED-SEE-ORIGINAL-ARCHIVE";
		String url = "https://api.agora.io/dev/v2/project/0531a2f66e92499e8ef6aa71fd934623/rtm/users/10000056/channel_messages";
		HttpRequest.post(url)
			.baseAuth(customerId, customerSecret)
			.bodyString(Func.toJson(agoraMessageDTO))
			.async()
			.onFailed((request, e) -> {
				System.out.println("發送頻道消息異常：" + e.getMessage());
			})
			.onSuccessful(responseSpec -> {
				System.out.println("發送頻道消息：" + responseSpec.asString());
			});
		ThreadUtil.sleep(2000);
	}
}
