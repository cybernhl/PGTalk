package org.springblade.im.push.util;

import com.alibaba.fastjson.JSONObject;
import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.*;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.launch.constant.AppConstant;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.model.vo.PushResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * FMC推送
 *
 * @author Tyd
 * @date 2020/4/27 9:47
 */
@Slf4j
@Component
public class FireBaseUtil {

    @Autowired
    private BladeLogger bladeLogger;

    public FirebaseApp firebaseApp;

    private static final String FIREBASE_DB_URL = "https://pgtalk-ccc78.firebaseio.com";

    static String googleFirebaseCredentials(String profile) {
        switch (profile) {
            case (AppConstant.PROD_CODE):
                return "firebase-adminsdk-prod.json";
            default:
                return "firebase-adminsdk-test.json";
        }
    }

	public FireBaseUtil(String profile) {
		try {
            //设置环境
			InputStream serviceAccount = new ClassPathResource(googleFirebaseCredentials(profile)).getInputStream();
            FirebaseOptions options;
            if (AppConstant.PROD_CODE.equals(profile)) {
                options = new FirebaseOptions.Builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .setDatabaseUrl(FIREBASE_DB_URL)
                        .build();
            } else  {
                options = new FirebaseOptions.Builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();
            }
			firebaseApp = FirebaseApp.initializeApp(options);
		} catch (Exception e) {
			log.error("谷歌推送初始化失败:" + e.getMessage(), e);
		}
	}

    /**
     * 构建消息
     * @param title
     * @param body
     * @param token
     * @param params
     * @return
     */
    private Message message(String title, String body, String token, Integer badge, Map<String, String> params) {
        return Message.builder()
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build())
                .setApnsConfig(ApnsConfig.builder()
                        .setAps(Aps.builder().setMutableContent(true)
                                .setAlert(ApsAlert.builder()
                                        .setTitle(title)
                                        .setBody(body)
                                        .build())
                                .setBadge(badge)
                                .setSound("default")
                                .build())
                        .build())
                .putAllData(params)
                .setToken(token)
                .build();
    }

    /**
     * 通用消息推送  向多个用户推送
     *
     * @param title
     * @param body
     * @param registrationTokens 用户设备令牌
     * @param datas              额外参数 k-v
     */
    public void sendMsgToTokens(String title, String body, List<String> registrationTokens, Map<String, String> datas) {
        try {
            MulticastMessage message = getMulticastBuilder(title, body, datas)
                    .addAllTokens(registrationTokens)
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder().setMutableContent(true)
                                    .setAlert(ApsAlert.builder()
                                            .setTitle(title)
                                            .setBody(body)
                                            .build())
                                    .setBadge(1)
                                    .build())
                            .build())
                    .build();
            BatchResponse response = FirebaseMessaging.getInstance(firebaseApp).sendMulticast(message);
            if (response.getFailureCount() > 0) {
                List<SendResponse> responses = response.getResponses();
                List<String> failedTokens = new ArrayList<>();
                for (int i = 0; i < responses.size(); i++) {
                    if (!responses.get(i).isSuccessful()) {
                        failedTokens.add(registrationTokens.get(i));
                    }
                }
                log.debug("List of tokens that caused failures: " + failedTokens);
            }
            log.info("谷歌推送成功數量：{}, 失敗數量：{}", response.getSuccessCount(), response.getFailureCount());
        } catch (FirebaseMessagingException e) {
            log.error("谷歌多用户推送推送失败 : " + e.getMessage(), e);
        }
    }

    private MulticastMessage.Builder getMulticastBuilder(String title, String body, Map<String, String> params) {
        return MulticastMessage.builder().putAllData(params);
    }

    /**
     * 单设备推送
     *
     * @param token 注册token
     * @param title 推送题目
     * @param body  推送内容
     * @param map   额外的参数
     * @return
     * @throws IOException
     * @throws FirebaseMessagingException
     */
    public void pushSingle(String token, String title, String body, Integer badge, Map<String, String> map)  {
        Date now = DateUtil.now();
        int fromType = Integer.parseInt(map.get("fromType"));
        try {
            //构建消息内容
            Message message = message(title, body, token, badge, map);
            //发送后，返回messageID
            String response = FirebaseMessaging.getInstance(firebaseApp).send(message);
            if (IMConstants.MSG_FROM_P2P == fromType) {
                bladeLogger.info(Func.toStr(map.get("destId")) + "-Google", JSONObject.toJSONString(PushResultVO.build(map, now, response)));
            }
            log.info("谷歌单个设备推送成功 : " + response);
        } catch (FirebaseMessagingException e) {
            log.error("单个设备推送失败 : " + e.getMessage(), e);
            if (IMConstants.MSG_FROM_P2P == fromType) {
                bladeLogger.error(Func.toStr(map.get("destId")) + "-Google", JSONObject.toJSONString(PushResultVO.build(map, now, e.getMessage())));
            }
        }
    }

    /**
     * 發送批量消息
     * @param title
     * @param body
     * @param userIds
     * @param registrationTokens
     * @param badges
     * @param params
     */
    public void sendMulticastMessage(String title, String body, List<String> userIds, Map<String, String> registrationTokens, Map<String, Integer> badges, Map<String, String> params) {
        try {
            List<Message> messageList = userIds.stream().filter(registrationTokens::containsKey).map(userId -> message(title, body, registrationTokens.get(userId), badges.getOrDefault(userId, 1), params)).collect(Collectors.toList());
            ApiFuture<BatchResponse> batchResponseApiFuture = FirebaseMessaging.getInstance(firebaseApp).sendAllAsync(messageList);
            BatchResponse response = batchResponseApiFuture.get();
            if (response.getFailureCount() > 0) {
                List<SendResponse> responses = response.getResponses();
                List<String> failedTokens = new ArrayList<>();
                for (int i = 0; i < responses.size(); i++) {
                    if (!responses.get(i).isSuccessful()) {
                        failedTokens.add(registrationTokens.get(i));
                    }
                }
                log.debug("List of tokens that caused failures: " + failedTokens);
            }
            log.info("谷歌推送成功數量：{}, 失敗數量：{}", response.getSuccessCount(), response.getFailureCount());
        } catch (InterruptedException | ExecutionException e) {
            log.error("谷歌批量推送失敗 : " + e.getMessage(), e);
        }
    }


    /**
     * 构建消息
     * @param title
     * @param body
     * @param topic
     * @param params
     * @return
     */
    private Message topicMessage(String title, String body, String topic, Map<String, String> params) {
        return Message.builder()
                .setAndroidConfig(AndroidConfig.builder()
                        .setDirectBootOk(true)
                        .setNotification(AndroidNotification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .build())
                .setApnsConfig(ApnsConfig.builder()
                        .setAps(Aps.builder()
                        .setBadge(1)
                        .setSound("default")
                        .setAlert(ApsAlert.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                        .build())
                        .build())
                .putAllData(params)
                .setTopic(topic)
                .build();
    }

    /**
     * 按主题推送
     *
     * @param topic   主题的名字
     * @return
     */
    public void sendTopicMessage(String topic, Map<String, String> params) {
        try {
            String title = params.get("title");
            String body = params.get("body");
            // 构建消息
            Message message = topicMessage(title, body, topic, params);
            // 发送后，返回messageID
            String response = FirebaseMessaging.getInstance(firebaseApp).send(message);
            log.info("谷歌主题推送成功: " + response);
        } catch (FirebaseMessagingException e) {
            log.error("谷歌主题推送推送失败 : " + e.getMessage(), e);
        }
    }

	/**
	 * 给设备订阅主题
	 *
	 * @param tokens  设备的token,最大1000个
	 * @param topic   要添加的主题
	 * @return
	 */
	public void registrationTopic(List<String> tokens, String topic) {
		TopicManagementResponse response = null;
		try {
			response = FirebaseMessaging.getInstance(firebaseApp).subscribeToTopic(tokens, topic);
			log.info("添加设备主题，成功：" + response.getSuccessCount() + ",失败：" + response.getFailureCount());
		} catch (FirebaseMessagingException e) {
			log.error("设备订阅失败：" + e.getMessage(), e);
		}
	}

	/**
	 * 取消设备的订阅主题
	 *
	 * @param tokens  设备的token,最大1000个
	 * @param topic   取消的主题
	 * @return
	 */
	public void cancelTopic(List<String> tokens, String topic) {
		try {
			TopicManagementResponse response = FirebaseMessaging.getInstance(firebaseApp).unsubscribeFromTopic(tokens, topic);
			log.info("取消设备主题，成功：" + response.getSuccessCount() + ",失败：" + response.getFailureCount());
		} catch (FirebaseMessagingException e) {
			log.error("取消设备订阅失败：" + e.getMessage(), e);
		}
	}
}
