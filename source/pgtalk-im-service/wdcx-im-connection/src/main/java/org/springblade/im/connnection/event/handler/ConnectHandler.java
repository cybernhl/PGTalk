package org.springblade.im.connnection.event.handler;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import com.dtp.core.thread.DtpExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.service.activity.ActivityService;
import org.springblade.im.connnection.service.chat.ChatService;
import org.springblade.im.connnection.service.chat.ClientConnectService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.service.voice.VoiceService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2020/08/03 9:28
 */
@Component
@Slf4j
public class ConnectHandler {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ClientConnectService connectService;

    @Autowired
    private ClientMapService clientService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private VoiceService voiceService;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private ImSocketConfig socketConfig;

    @Autowired
    private RedisLockClient redisLockClient;

    /**
     * 客户端连接的时候触发
     *
     * @param client
     */
    public void onConnect(SocketIOClient client) {
        int device = Func.toInt(client.getHandshakeData().getSingleUrlParam("device"), 0);
        String deviceId = client.getHandshakeData().getSingleUrlParam("deviceId");
        int syncMsgStatus = Func.toInt(client.getHandshakeData().getSingleUrlParam("syncMsgStatus"), 0);
        long userId = Func.toLong(client.getHandshakeData().getSingleUrlParam("userId"), 0);
        String lockName = "ImServiceConnect:" + userId;
        long waitTime = RedisLockDefaultConstant.WAIT_TIME;
        long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
        TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
        LockType lockType = LockType.FAIR;
        try {
        	boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
        	if (tryLock) {
                //判断用户是否在线
                ImMessage msg = otherLoginNotice(userId, device);
                if (msg != null) {
                    checkAndSendLoginMsg(userId, device, msg);
                }
                String now = new DateTime().toString("yyyy-MM-dd HH:mm:ss");
                if (userId > 0) {
                    // 断开其他链接
                    StopWatch onlineWatch = new StopWatch(String.format("用戶%s建立Socket連接耗時", userId));

                    onlineWatch.start("建立Client緩存");
                    List<SocketIOClient> allClient = clientService.getClient(userId, device);
                    for (SocketIOClient socketIOClient : allClient) {
                        socketIOClient.disconnect();
                    }
                    clientService.addClient(userId, device, client);
                    onlineWatch.stop();

                    //	用户在线状态更新
                    onlineWatch.start("用户在线状态更新");
                    connectService.updateOnline(userId, device, client.getSessionId() + "");
                    onlineWatch.stop();

                    //  推送好友上线通知
                    onlineWatch.start("推送好友上線通知");
                    chatService.sendOnlineNotice(userId, device);
                    onlineWatch.stop();

                    log.info(onlineWatch.prettyPrint());
                    log.info("{} ：{}", onlineWatch.getId(), onlineWatch.getTotalTimeMillis());

                    log.info("{}------用户={},device={},sessionId={},客户端ip地址：{} 连接成功", now, userId, device, client.getSessionId(), client.getRemoteAddress());

                    // 判斷是否需要同步消息
                    boolean syncMsg;
                    if (IMConstants.DEV_WEB != device) {
                        syncMsg = isSyncDeviceMsg(userId, deviceId);
                    } else {
                        syncMsg = syncMsgStatus == 1;
                    }
                    asyncTaskExecutor.execute(() -> {
                        StopWatch pushWatch = new StopWatch(String.format("用戶%s連接成功後業務耗時統計", userId));

                        pushWatch.start("推送离线消息计数");
                        chatService.readOffline(client, userId, device, syncMsg);
                        pushWatch.stop();

                        pushWatch.start("推送离线系統消息");
                        chatService.pushOfflineNotice(client, userId, device);
                        pushWatch.stop();

                        pushWatch.start("推送离线语音视频消息");
                        chatService.readOfflineVoiceAndVideo(client, userId);
                        pushWatch.stop();

                        pushWatch.start("推送抽獎活動消息");
                        activityService.sendUnreadActivityNotice(client, userId);
                        pushWatch.stop();

                        pushWatch.start("声聊主播未讀計數消息");
                        voiceService.sendVoiceUnreadCount(client,userId);
                        pushWatch.stop();

                        pushWatch.start("推送已读离线消息");
                        chatService.pushOfflineReadMsg(client,userId);
                        pushWatch.stop();

                        pushWatch.start("推送离线撤回消息");
                        chatService.pushOfflineReBackMsg(client,userId);
                        pushWatch.stop();

                        log.info(pushWatch.prettyPrint());
                        log.info("{} ：{}", pushWatch.getId(), pushWatch.getTotalTimeMillis());
                    });
                }
        	}
        } catch (InterruptedException e) {
        	throw Exceptions.unchecked(e);
        } finally {
        	redisLockClient.unLock(lockName, lockType);
        }
    }

    /**
     * 其它地方登陆，强制下线通知
     *
     * @param fromId
     * @return
     */
    public ImMessage otherLoginNotice(long fromId, int device) {
        String cacheKey = "";
        String UUID = bladeStringRedis.hGet(RedisConstant.LOGIN_INFO, getOtherDevice(fromId,device));
        if (StringUtils.isBlank(UUID)) {
            cacheKey = fromId + "_" + device;
            UUID = bladeStringRedis.hGet(RedisConstant.LOGIN_INFO, cacheKey);
            if (StringUtils.isBlank(UUID)) {
                return null;
            }
        }
        if (StringUtils.isBlank(UUID)) {
            return null;
        }
        HashMap<String, Object> content = new HashMap<>();
        content.put("UUID", UUID);
        content.put("device", device);
        content.put("lastLoginTime", DateUtils.now());
        ImMessage msg = new ImMessage();
        msg.setDestId(fromId);
        msg.setFromId(fromId);
        msg.setDevType(device);
        msg.setContent(JSONObject.toJSONString(content));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_OTHER_LOGIN);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    private String getOtherDevice (long fromId,int device) {
        if (device == IMConstants.DEV_ANDROID) {
            return fromId + "_" + IMConstants.DEV_IOS;
        } else if (device == IMConstants.DEV_IOS) {
            return fromId + "_" +IMConstants.DEV_ANDROID;
        } else if (device == IMConstants.DEV_PC) {
            return fromId + "_" +IMConstants.DEV_WEB;
        } else if (device == IMConstants.DEV_WEB) {
            return fromId + "_" +IMConstants.DEV_PC;
        }
        return "";
    }

    /**
     * 查询登录设备并发送帐号互顶信息
     *
     * @param userId
     * @param device
     * @param msg
     */
    private void checkAndSendLoginMsg(Long userId, int device, ImMessage msg) {

        DeviceType deviceType = clientService.getDeviceType(device);

        SocketIOClient mobileClient = ClientMapService.clientMap.get(userId, deviceType);

        if (Objects.nonNull(mobileClient)) {
            mobileClient.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                @Override
                public void onSuccess(String result) {
                    log.info("{}顶号成功==={}", userId, device);
                    sendOnlineToPC(userId, device);
                }

            }, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
        }


    }

    private void sendOnlineToPC(long userId, int device) {
        SocketIOClient webClient = ClientMapService.clientMap.get(userId, DeviceType.WEB);
        if (Objects.nonNull(webClient)) {
            ImMessage msg = otherOnlineNotice(userId, device);
            webClient.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                @Override
                public void onSuccess(String result) {
                    log.debug("{}通知桌面端上线成功==={}", userId, device);
                }

            }, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
        }
    }

    /**
     * 通知设备有其他设备上线
     *
     * @param fromId
     * @return
     */
    private ImMessage otherOnlineNotice(long fromId, int device) {
        ImMessage msg = new ImMessage();
        msg.setDestId(fromId);
        msg.setFromId(fromId);
        msg.setDevType(device);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_OTHER_DEVICE_ONLINE);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 是否同步設備信息
     * @param userId
     * @param deviceId
     * @return
     */
    public boolean isSyncDeviceMsg(Long userId, String deviceId) {
        if (Func.isBlank(deviceId)) {
            return false;
        }
        String uuid = bladeStringRedis.hGet(GlobalData.SYNC_DEVICE_ID, userId.toString());
        if (Func.isBlank(uuid)) {
            // 更新同步設備
            saveSyncDevice(userId, deviceId);
            return false;
        }
        // 更新同步設備
        saveSyncDevice(userId, deviceId);
        return !deviceId.equals(uuid);
    }

    public void saveSyncDevice(Long userId, String deviceId) {
        bladeStringRedis.hSet(GlobalData.SYNC_DEVICE_ID, userId.toString(), deviceId);
    }
}
