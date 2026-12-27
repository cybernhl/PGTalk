package org.springblade.im.dispatcher.handler;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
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
 * @author Tyd
 */
@Service("feedSysMsgHandler")
public class FeedSysMsgHandler implements SysMsgHandler {

    @Autowired
    private BladeStringRedis bladeStringRedis;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private MsgCounterService msgCounterService;

    @Override
    public void messageProcessing(long toId, ImMessage data) {
        String extra = data.getExtra();
        List<Long> list = JSON.parseArray(extra, Long.class);

        List<String> set = new ArrayList<>();
        for (Long userId : list) {
            set.add(RedisConstant.getUserIpStringKey(userId, DeviceType.MOBILE.getValue()));
        }
        List<String> result = bladeStringRedis.mGet(set);
        for (int i = 0; i < list.size(); i++) {
            long userId = list.get(i);
            String mobile = result.get(i);
            boolean online = StringUtils.isNotBlank(mobile);
            data.setDestId(userId);
            data.setExtra("");
            if (online) {
                producerManger.sendForwardMsgToClient(userId, data, mobile);
            }
            msgCounterService.saveMsgCounter(data, userId, online);
        }
    }

    @Override
    public boolean isMessageStrategy(Integer messageType) {
        return IMConstants.MSG_TYPE_NEW_FEED == messageType || IMConstants.MSG_TYPE_DELETE_FEED_NOTICE == messageType;
    }
}
