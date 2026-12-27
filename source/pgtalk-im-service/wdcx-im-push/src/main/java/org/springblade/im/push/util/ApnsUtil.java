package org.springblade.im.push.util;

import com.alibaba.fastjson.JSON;
import com.eatthepath.pushy.apns.*;
import com.eatthepath.pushy.apns.util.ApnsPayloadBuilder;
import com.eatthepath.pushy.apns.util.SimpleApnsPayloadBuilder;
import com.eatthepath.pushy.apns.util.SimpleApnsPushNotification;
import com.eatthepath.pushy.apns.util.concurrent.PushNotificationFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import lombok.extern.slf4j.Slf4j;
import org.springblade.im.push.conf.ApnsConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static com.eatthepath.pushy.apns.PushType.VOIP;


/**
 * apns推送
 *
 * @author Tyd
 * @date 2020/12/14 15:21
 */
@Slf4j
@Component
public class ApnsUtil {

    private ApnsClient apnsClient;

    @Autowired
    private ApnsConfig config;

    public ApnsUtil(ApnsConfig config) {
        if (config != null) {
			this.config = config;
			try {
                EventLoopGroup eventLoopGroup = new NioEventLoopGroup(4);
                String apnsHost;
                if (Boolean.parseBoolean(config.getProduction())) {
                    apnsHost = ApnsClientBuilder.PRODUCTION_APNS_HOST;
                } else {
                    apnsHost = ApnsClientBuilder.DEVELOPMENT_APNS_HOST;
                }
                apnsClient = new ApnsClientBuilder().setApnsServer(apnsHost)
                        .setClientCredentials(new ClassPathResource(config.getCredential()).getInputStream(),config.getPassword())
                        .setConcurrentConnections(4).setEventLoopGroup(eventLoopGroup).build();
            } catch (Exception e) {
                log.error("ios get pushy apns client failed!");
                e.printStackTrace();
            }
        }
    }

    public void sendNotice(Map<String, String> params, String deviceToken) {
        String title = params.get("title");
        String body = params.get("body");
        ApnsPayloadBuilder payloadBuilder = new SimpleApnsPayloadBuilder();
        payloadBuilder.setAlertTitle(title);
        payloadBuilder.setAlertBody(body);
        payloadBuilder.setContentAvailable(true);
        payloadBuilder.addCustomProperty("_j_voip", JSON.toJSON(params));
        String payload = payloadBuilder.build();
        //有效时间
        Instant invalidationTime = Instant.ofEpochMilli(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(9));
        //发送策略 apns-priority 10为立即 5为省电
        DeliveryPriority priority= DeliveryPriority.IMMEDIATE;
        //推送方式，主要有alert，background，voip，complication，fileprovider，mdm
        PushType pushType = VOIP;
        //推送的合并ID，相同的 apns-collapse-id会在App中合并
        String collapseId= UUID.randomUUID().toString();
        //apnsId 唯一标示，如果不传，APNs会给我们生成一个
        UUID apnsId = UUID.randomUUID();
        //构造一个APNs的推送消息实体
        SimpleApnsPushNotification msg = new SimpleApnsPushNotification(deviceToken,config.getTopic(),payload,invalidationTime,priority,pushType,collapseId,apnsId);
        //开始推送
        PushNotificationResponse<SimpleApnsPushNotification> response = null;
        try {
            PushNotificationFuture<SimpleApnsPushNotification, PushNotificationResponse<SimpleApnsPushNotification>> future = apnsClient.sendNotification(msg);
            response = future.get();
            log.info("PushKit已推送==={}", response.getPushNotification().getPayload());
            if (!response.isAccepted()) {
                log.error("PushKit推送失败==={}", response.getRejectionReason());
            }
        } catch (InterruptedException e) {
            log.error("PushKit推送异常:" + e.getMessage(), e);
        } catch (ExecutionException e) {
            log.error("PushKit推送异常:" + e.getMessage(), e);
        }
    }
}
