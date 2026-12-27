package org.springblade.im.dispatcher.handler;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.friend.FriendCacheManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.dispatcher.handler.base.SysMsgHandler;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springblade.im.push.producer.ProducerManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 好友系统消息处理
 *
 * @author Tyd
 */
@Slf4j
@Service("friendSysMsgHandler")
public class FriendSysMsgHandler implements SysMsgHandler {

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private FriendCacheManger friendManager;

    @Autowired
    private BladeStringRedis bladeStringRedis;

    @Autowired
    private MsgCounterService msgCounterService;

    @Override
    public void messageProcessing(long toId, ImMessage data) {
        List<Long> friendList = new ArrayList<>(friendManager.getFriendList(toId));
        // 是否需要通知自己
        if (IMConstants.MSG_TYPE_MODIFY_PROFILE == data.getMessageType()) {
            friendList.add(toId);
        }
        List<String> set = new ArrayList<>();
        for (Long userId : friendList) {
            set.add(RedisConstant.getUserIpStringKey(userId, DeviceType.MOBILE.getValue()));
        }
        List<String> result = bladeStringRedis.mGet(set);
        for (int i = 0; i < friendList.size(); i++) {
            long userId = friendList.get(i);
            String mobile = result.get(i);
            boolean online = StringUtils.isNotBlank(mobile);
            if (online) {
                data.setDestId(userId);
                producerManger.sendForwardMsgToClient(userId, data, mobile);
                msgCounterService.saveMsgCounter(data, userId, true);
            }
        }
    }

    @Override
    public boolean isMessageStrategy(Integer messageType) {
        return IMConstants.MSG_TYPE_MODIFY_PROFILE == messageType;
    }
}
