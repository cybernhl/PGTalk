package org.springblade.live.config.agora;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.dto.AgoraRequestDTO;
import org.springblade.live.config.oss.AliYunOssConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 声网工具类
 *
 * @author Tyd
 * @date 2021/01/08 16:39
 */
@Slf4j
@Component
public class AgoraUtil {

	@Autowired
	private AgoraConfig agoraConfig;
	@Autowired
	private RestTemplate restTemplate;
	@Autowired
	private AliYunOssConfig ossConfig;


	/**
	 * 踢人
	 *
	 * @param userId
	 * @param cname
	 * @param time
	 * @return
	 */
	public String kicking(long userId, long cname, long time) {
		Map<String, Object> params = new HashMap<>();
		params.put("appid", agoraConfig.getAppId());
		params.put("cname", AgoraConstant.LIVE + cname);
		params.put("ip", "");
		params.put("time", time);
		params.put("privileges", new String[]{"join_channel", "publish_audio", "publish_video"});
		if (userId > 0) {
			params.put("uid", userId);
		}
		String url = agoraConfig.getRequestUrl() + "/dev/v1/kicking-rule";
		Optional<JsonNode> jsonNode = HttpRequest.post(url)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.bodyString(Func.toJson(params))
			.execute()
			.onFailed((request, e) -> {
				log.error("踢人異常：{}", e.getMessage(), e);
			})
			.onSuccessfulOpt(ResponseSpec::asJsonNode);
		if (jsonNode.isPresent()) {
			JsonNode node = jsonNode.get();
			String status = node.get("status").asText();
			if ("success".equals(status)) {
				return node.get("id").asText();
			}
		}
		return StringPool.EMPTY;
	}

	/**
	 * 取消踢人
	 *
	 * @param id
	 * @return
	 */
	public void cancelKicking(String id) {
		Map<String, Object> params = new HashMap<>();
		params.put("appid", agoraConfig.getAppId());
		params.put("id", id);
		String url = agoraConfig.getRequestUrl() + "/dev/v1/kicking-rule";
		HttpRequest.delete(url)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.bodyString(Func.toJson(params))
			.execute().onFailed((request, e) -> {
				log.error("取消踢人異常：{}", e.getMessage(), e);
			})
			.onSuccessful(ResponseSpec::asString);
	}

	/**
	 * 获取踢人规则
	 *
	 * @return
	 */
	public String getKicking() {
		Map<String, Object> params = new HashMap<>();
		params.put("appid", agoraConfig.getAppId());
		String url = agoraConfig.getRequestUrl() + "/dev/v1/kicking-rule?appid=" + agoraConfig.getAppId();
		ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(getRestHeaders()), String.class, agoraConfig.getAppId());
		if (responseEntity.getStatusCode() != HttpStatus.OK) {
			return "";
		}
		String result = responseEntity.getBody();
		JSONObject jsonObject = JSONObject.parseObject(result);
		String status = jsonObject.getString("status");
		if ("success".equals(status)) {
			return jsonObject.toJSONString();
		}
		return StringPool.EMPTY;
	}



	private HttpHeaders getRestHeaders() {
		String plainCredentials = agoraConfig.getCustomerId() + ":" + agoraConfig.getCustomerSecret();
		String base64Credentials = new String(Base64.encodeBase64(plainCredentials.getBytes()));
		HttpHeaders headers = new HttpHeaders();
		headers.add("Authorization", "Basic " + base64Credentials);
		return headers;
	}

	/**
	 * 请求资源ID
	 * @param channel
	 * @param userId
	 * @return
	 */
	public String acquireResourceId(String channel, String userId) {
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.resourceExpiredHour(24)
				.build())
			.build();
		String url = agoraConfig.getRequestUrl() + "/v1/apps/{appId}/cloud_recording/acquire";
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.routeParam("appId", agoraConfig.getAppId())
			.body(agoraRequestDTO)
			.asJson();
		if (response.isSuccess()) {
			kong.unirest.json.JSONObject jsonObject = response.getBody().getObject();
			return jsonObject.getString("resourceId");
		}
		return StringPool.EMPTY;
	}

	/**
	 * 开始审核
	 * @param channel
	 * @param userId
	 * @return
	 */
	public String startReview(String channel, String userId, String resourceId, Long recordId) {
		ArrayList<String> fileNamePrefix = Lists.newArrayList();
		fileNamePrefix.add(ossConfig.getPrefix());
		fileNamePrefix.add("agora");
		fileNamePrefix.add("review");
		fileNamePrefix.add(channel);
		fileNamePrefix.add(DateUtils.format(DateUtils.now(), "yyyyMMdd"));
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.appsCollection(AgoraRequestDTO.ClientRequest.AppsCollection.builder()
//					.combinationPolicy("default")
                    .combinationPolicy("storage_and_moderation")
					.build())
				.storageConfig(AgoraRequestDTO.ClientRequest.StorageConfig.builder()
						.vendor(2)
						.region(10)
						.bucket(ossConfig.getBucketName())
						.accessKey(ossConfig.getAccessKeyId())
						.secretKey(ossConfig.getAccessKeySecret())
						.fileNamePrefix(fileNamePrefix)
						.errorHandlePolicy("error_ignore")
						.build())
				.recordingConfig(AgoraRequestDTO.ClientRequest.RecordingConfig.builder()
					.channelType(1)
					.streamTypes(1)
					.subscribeUidGroup(0)
					.captureInterval(5)
					.build())
				.moderationConfig(AgoraRequestDTO.ClientRequest.ModerationConfig.builder()
					.moderationStreamType(1)
					.vendor("agora")
					.callbackAddr(agoraConfig.getCallbackUrl())
					.errorHandlePolicy("error_abort")
					.agoraApiParams(AgoraRequestDTO.ClientRequest.ModerationConfig.AgoraApiParams.builder()
						.apiVersion("v1")
						.apiData(AgoraRequestDTO.ClientRequest.ModerationConfig.AgoraApiParams.ApiData.builder()
							.type("PORN")
							.callbackParam(AgoraRequestDTO.ClientRequest.ModerationConfig.AgoraApiParams.ApiData.CallbackParam.builder()
								.cname(AgoraConstant.LIVE + channel)
								.recordId(recordId)
								.build())
							.build())
						.build())
					.build())
				.build())
			.build();
		String url = agoraConfig.getRequestUrl() + "/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/mode/{mode}/start";
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.routeParam("appId", agoraConfig.getAppId())
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "individual")
			.body(agoraRequestDTO)
			.asJson();
		if (response.isSuccess()) {
			kong.unirest.json.JSONObject jsonObject = response.getBody().getObject();
			return jsonObject.getString("sid");
		}
		log.error("主播:{}直播鉴黄请求结果====={}", channel, response.getBody());
		return StringPool.EMPTY;
	}

	/**
	 * 停止審核
	 *
	 * @param channel
	 * @param userId
	 * @param resourceId
	 * @param sid
	 */
	public void stopReview(String channel, String userId, String resourceId, String sid) {
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.build())
			.build();
		String url = agoraConfig.getRequestUrl() + "/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/sid/{sid}/mode/{mode}/stop";
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.routeParam("appId", agoraConfig.getAppId())
			.routeParam("resourceid", resourceId)
			.routeParam("sid", sid)
			.routeParam("mode", "individual")
			.body(agoraRequestDTO)
			.asJson();
		log.info("主播:{}停止直播鉴黄请求结果====={}", channel, response.getBody());
	}

	/**
	 * 开始录屏
	 * @param channel
	 * @param userId
	 * @param resourceId
	 * @return
	 */
	public kong.unirest.json.JSONObject startRecording(String channel, String userId, String resourceId, Long recordId) {
		List<String> fileNamePrefix = Lists.newArrayList();
		fileNamePrefix.add(ossConfig.getPrefix());
		fileNamePrefix.add("agora");
		fileNamePrefix.add("recording");
		fileNamePrefix.add(channel);
		fileNamePrefix.add(recordId.toString());
		List<String> avFileType = Lists.newArrayList();
		avFileType.add("hls");
		avFileType.add("mp4");
		List<String> subscribe = Lists.newArrayList();
		subscribe.add(channel);
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.storageConfig(AgoraRequestDTO.ClientRequest.StorageConfig.builder()
					.vendor(2)
					.region(10)
					.bucket(ossConfig.getBucketName())
					.accessKey(ossConfig.getAccessKeyId())
					.secretKey(ossConfig.getAccessKeySecret())
					.fileNamePrefix(fileNamePrefix)
					.build())
				.recordingConfig(AgoraRequestDTO.ClientRequest.RecordingConfig.builder()
					.channelType(1)
					.streamTypes(2)
					.maxIdleTime(Func.toInt(TimeUnit.MINUTES.toSeconds(10)))
					.subscribeAudioUids(subscribe)
					.subscribeVideoUids(subscribe)
					.privateParams(Func.toJson(AgoraRequestDTO.ClientRequest.RecordingConfig.PrivateParams.builder()
						.correctEXTINF(true).build()))
					.transcodingConfig(AgoraRequestDTO.ClientRequest.RecordingConfig.TranscodingConfig.builder()
						.width(1080)
						.height(1920)
						.fps(60)
						.bitrate(6500)
						.build())
					.build())
				.recordingFileConfig(AgoraRequestDTO.ClientRequest.RecordingFileConfig.builder()
					.avFileType(avFileType)
					.build())
				.build())
			.build();
		String url = agoraConfig.getRequestUrl() + "/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/mode/{mode}/start";
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.routeParam("appId", agoraConfig.getAppId())
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "mix")
			.body(agoraRequestDTO)
			.asJson();
		if (response.isSuccess()) {
			log.info("主播:{}录屏请求结果====={}", channel, response.getBody().getObject().toString());
			return response.getBody().getObject();
		}
		log.error("主播:{}录屏请求異常====={}", channel, response.getBody());
		return null;
	}

	/**
	 * 停止录屏
	 * @param channel
	 * @param userId
	 * @param resourceId
	 * @param sid
	 * @return
	 */
	public boolean stopRecording(String channel, String userId, String resourceId, String sid) {
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder().build())
			.build();
		String url = this.agoraConfig.getRequestUrl() + "/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/sid/{sid}/mode/{mode}/stop";
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth(this.agoraConfig.getCustomerId(), this.agoraConfig.getCustomerSecret())
			.routeParam("appId", this.agoraConfig.getAppId())
			.routeParam("resourceid", resourceId)
			.routeParam("sid", sid)
			.routeParam("mode", "mix")
			.body(agoraRequestDTO)
			.asJson();
		boolean success = response.isSuccess();
		if (!success) {
			log.error("主播:{}停止录屏请求结果====={}", channel, response.getBody());
		}
		return success;
	}

	/**
	 * 停止屏幕分享
	 *
	 * @param requestId
	 */
	public Boolean stopShareScreen(String requestId) {
		String url = agoraConfig.getRequestUrl().concat(String.format("/ap/v1/projects/%s/cloud-player/players/%s", agoraConfig.getAppId(), requestId));
		return HttpRequest.delete(url)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.execute()
			.onFailed((request, e) -> {
				log.error("停止屏幕分享異常：{}", e.getMessage(), e);
			})
			.onSuccessful(ResponseSpec::isOk);
	}

	public void sendMessage(Long userId, AgoraMessageDTO agoraMessageDTO) {
		String url = agoraConfig.getRequestUrl().concat(String.format("/dev/v2/project/%s/rtm/users/%s/channel_messages", agoraConfig.getAppId(), userId.toString()));
		HttpRequest.post(url)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.bodyString(Func.toJson(agoraMessageDTO))
			.async()
			.onFailed((request, e) -> {
				log.error("發送頻道消息異常：{}", e.getMessage(), e);
			})
			.onSuccessful(responseSpec -> {
				log.info("發送頻道消息結果：{}", responseSpec.asString());
			});
	}

	/**
	 * 开始录屏
	 * @param channel
	 * @param userId
	 * @param resourceId
	 * @return
	 */
	public kong.unirest.json.JSONObject startRecording(String channel, String subscribeUserId, String userId, String resourceId, Long recordId) {
		List<String> fileNamePrefix = Lists.newArrayList();
		fileNamePrefix.add(ossConfig.getPrefix());
		fileNamePrefix.add("agora");
		fileNamePrefix.add("recording");
		fileNamePrefix.add(channel);
		fileNamePrefix.add(recordId.toString());
		List<String> avFileType = Lists.newArrayList();
		avFileType.add("hls");
		avFileType.add("mp4");
		List<String> subscribe = Lists.newArrayList();
		subscribe.add(subscribeUserId);
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.storageConfig(AgoraRequestDTO.ClientRequest.StorageConfig.builder()
					.vendor(2)
					.region(10)
					.bucket(ossConfig.getBucketName())
					.accessKey(ossConfig.getAccessKeyId())
					.secretKey(ossConfig.getAccessKeySecret())
					.fileNamePrefix(fileNamePrefix)
					.build())
				.recordingConfig(AgoraRequestDTO.ClientRequest.RecordingConfig.builder()
					.channelType(1)
					.streamTypes(2)
					.maxIdleTime(Func.toInt(TimeUnit.MINUTES.toSeconds(10)))
					.subscribeAudioUids(subscribe)
					.subscribeVideoUids(subscribe)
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
		String url = agoraConfig.getRequestUrl() + "/v1/apps/{appId}/cloud_recording/resourceid/{resourceid}/mode/{mode}/start";
		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(url)
			.header("content-type", "application/json")
			.basicAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.routeParam("appId", agoraConfig.getAppId())
			.routeParam("resourceid", resourceId)
			.routeParam("mode", "mix")
			.body(agoraRequestDTO)
			.asJson();
		log.info("主播:{}录屏请求结果====={}", channel, response.getBody());
		return response.getBody().getObject();
	}
}
