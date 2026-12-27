package org.springblade.im.util;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.config.AgoraConfig;
import org.springblade.im.config.AliYunOssConfig;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.dto.AgoraRequestDTO;
import org.springblade.im.model.dto.AgoraMessageHistoryDTO;
import org.springblade.im.model.dto.AgoraPlayerDTO;
import org.springblade.im.model.vo.AgoraMessageHistoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
	private AliYunOssConfig ossConfig;

	/**
	 * 踢人
	 *
	 * @param cname
	 * @param time
	 * @return
	 */
	public String kicking(long cname, long time) {
		Map<String, Object> params = new HashMap<>();
		params.put("appid", agoraConfig.getAppId());
		params.put("cname", AgoraConstant.LIVE + cname);
		params.put("ip", "");
		params.put("time", time);
		params.put("privileges", new String[]{"join_channel"});
		String url = agoraConfig.getRequestUrl() + "/dev/v1/kicking-rule";
		Optional<JsonNode> jsonNode = HttpRequest.post(url)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.bodyString(Func.toJson(params))
			.execute()
			.onFailed((request, e) -> {
				log.error("踢人異常：{}", e.getMessage(), e);
			})
			.onSuccessOpt(ResponseSpec::asJsonNode);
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
	 * 屏幕分享
	 * @param agoraPlayerDTO
	 * @return
	 */
	public String shareScreen(AgoraPlayerDTO agoraPlayerDTO) {
		String url = agoraConfig.getRequestUrl().concat(String.format("/ap/v1/projects/%s/cloud-player/players", agoraConfig.getAppId()));
		Optional<JsonNode> jsonNode = HttpRequest.post(url)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.bodyString(Func.toJson(agoraPlayerDTO))
			.execute()
			.onFailed((request, e) -> {
				log.error("屏幕分享異常：{}", e.getMessage(), e);
			})
			.onSuccessOpt(ResponseSpec::asJsonNode);
		if (jsonNode.isPresent()) {
			JsonNode node = jsonNode.get();
			log.info("屏幕分享請求結果==={}", node.toPrettyString());
			JsonNode player = node.get("player");
			if (Func.isEmpty(player)) {
				return StringPool.EMPTY;
			}
			return player.get("id").asText();
		}
		return StringPool.EMPTY;
	}

	/**
	 * 停止屏幕分享
	 * @param requestId
	 * @return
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

	/**
	 * 反馈鉴黄结果
	 * @param requestId
	 * @param checkSum
	 * @param scene
	 */
	public void feedback(String requestId, String checkSum, String scene) {
		Map<String, Object> params = new HashMap<>();
		params.put("checksum", checkSum);
		params.put("scene", scene);
		String url = agoraConfig.getRequestUrl().concat(String.format("/v1/moderator/img/feedback/%s", requestId));
		HttpRequest.patch(url)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.bodyString(Func.toJson(params))
			.async()
			.onFailed((request, e) -> {
				log.error("反馈鉴黄異常：{}", e.getMessage(), e);
			})
			.onSuccessful(responseSpec -> {
				log.info("反馈鉴黄结果：{}", responseSpec.asString());
			});
	}

	/**
	 * 停止審核
	 * @param channel
	 * @param userId
	 * @param resourceId
	 * @param sid
	 * @return
	 */
	public void stopReview(String channel, String userId, String resourceId, String sid) {
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.build())
			.build();
		String url = String.format(agoraConfig.getRequestUrl() + "/v1/apps/%s/cloud_recording/resourceid/%s/sid/%s/mode/%s/stop", agoraConfig.getAppId(), resourceId, sid, "individual");
		HttpRequest.post(url).baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret()).bodyString(Func.toJson(agoraRequestDTO))
			.async().onFailed((request, e) -> {
				log.error("直播停止鉴黄異常：{}", e.getMessage(), e);
			})
			.onSuccessful(responseSpec -> {
				log.info("直播停止鉴黄结果：{}", responseSpec.asString());
			});
	}

	/**
	 * 更新订阅名单
	 * @param channel
	 * @param userId
	 * @param subscribeUserId
	 * @param resourceId
	 * @param sid
	 */
	public void updateSubscribe(String channel, String userId, String subscribeUserId, String resourceId, String sid) {
		List<String> subscribe = Lists.newArrayList();
		subscribe.add(subscribeUserId);
		String url = String.format(agoraConfig.getRequestUrl() + "/v1/apps/%s/cloud_recording/resourceid/%s/sid/%s/mode/%s/update", agoraConfig.getAppId(), resourceId, sid, "mix");
		AgoraRequestDTO agoraRequestDTO = AgoraRequestDTO.builder()
			.cname(AgoraConstant.LIVE + channel)
			.uid(userId)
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
		HttpRequest.post(url).baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret()).bodyString(JSON.toJSONString(agoraRequestDTO)).execute()
			.onFailed((request, e) -> {
				log.error("更新录制订阅名单異常：{}", e.getMessage(), e);
			})
			.onSuccessful(ResponseSpec::isOk);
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
	 * 开始录屏
	 * @param channel
	 * @param userId
	 * @param resourceId
	 * @return
	 */
	public String startRecording(String channel, String subscribeUserId, String userId, String resourceId, Long recordId) {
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
		if (response.isSuccess()) {
			return response.getBody().getObject().getString("sid");
		}
		log.error("主播:{}录屏请求结果====={}", channel, response.getBody());
		return StringPool.EMPTY;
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
			.clientRequest(AgoraRequestDTO.ClientRequest.builder()
				.build())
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
	 * 獲取歷史消息憑證
	 * @param channel
	 * @param startTime
	 * @param endTime
	 * @param limit
	 * @param offset
	 * @return
	 */
	public String getMessageHistoryCertificate(String channel, LocalDateTime startTime, LocalDateTime endTime, Integer limit, Integer offset) {
		OffsetDateTime utcStartTime = startTime.atZone(ZoneId.systemDefault()).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);
		OffsetDateTime utcEndTime = endTime.atZone(ZoneId.systemDefault()).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);
		AgoraMessageHistoryDTO agoraMessageHistoryDTO = new AgoraMessageHistoryDTO()
			.setFilter(new AgoraMessageHistoryDTO.Filter()
				.setDestination(channel)
				.setStart_time(utcStartTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")))
				.setEnd_time(utcEndTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")))
			).setLimit(limit).setOffset(offset).setOrder("asc");

		String url = agoraConfig.getRequestUrl() + "/dev/v2/project/${appId}/rtm/message/history/query";
		String requestUrl = PlaceholderUtil.getDefaultResolver().resolve(url, agoraConfig.getAppId());
		JsonNode jsonNode = HttpRequest.post(requestUrl)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.bodyString(Func.toJson(agoraMessageHistoryDTO)).execute()
			.onFailed(((request, e) -> {
				log.error("獲取歷史消息憑證失敗：{}", e.getMessage());
			}))
			.onSuccess(ResponseSpec::asJsonNode);
		if (Func.isEmpty(jsonNode)) {
			return StringPool.EMPTY;
		}
		String location = jsonNode.get("location").asText();
		int length = location.length();
		return location.substring(location.lastIndexOf("/"), length);
	}

	/**
	 * 獲取歷史消息
	 * @return
	 */
	public AgoraMessageHistoryVO getMessageHistory(String location) {
		String url = agoraConfig.getRequestUrl() + "/dev/v2/project/${appId}/rtm/message/history/query" + location;
		String requestUrl = PlaceholderUtil.getDefaultResolver().resolve(url, agoraConfig.getAppId());
		return HttpRequest.get(requestUrl)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.execute()
			.onFailed(((request, e) -> {
				log.error("拉取歷史消息失敗：{}", e.getMessage());
			}))
			.asValue(AgoraMessageHistoryVO.class);
	}

	/**
	 * 獲取歷史消息條數
	 * @return
	 */
	public JsonNode getMessageHistoryCount(Long anchorId, LocalDateTime startTime, LocalDateTime endTime) {
		String url = agoraConfig.getRequestUrl() + "/dev/v2/project/${appId}/rtm/message/history/count?&destination=${channel}&start_time=${startTime}&end_time=${endTime}";
		OffsetDateTime utcStartTime = startTime.atZone(ZoneId.systemDefault()).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);
		OffsetDateTime utcEndTime = endTime.atZone(ZoneId.systemDefault()).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);
		String requestUrl = PlaceholderUtil.getDefaultResolver()
			.resolve(url, agoraConfig.getAppId(), AgoraConstant.LIVE + anchorId, utcStartTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")), utcEndTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")));
		return HttpRequest.get(requestUrl)
			.baseAuth(agoraConfig.getCustomerId(), agoraConfig.getCustomerSecret())
			.execute().onFailed(((request, e) -> {
				log.error("{}獲取歷史消息條數：{}", anchorId, e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asJsonNode);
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
}
