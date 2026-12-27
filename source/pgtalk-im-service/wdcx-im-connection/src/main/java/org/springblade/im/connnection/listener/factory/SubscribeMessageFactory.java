package org.springblade.im.connnection.listener.factory;

import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.listener.SubscribeMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 订阅消息
 *
 * @author Tyd
 * @date 2021/02/03 9:46
 */
@Component
public class SubscribeMessageFactory {

    @Autowired
    private Map<String, SubscribeMessageService> map;


    public SubscribeMessageService getSubscribeMessageService(String channel) {
        switch (channel) {
            case IMConstants.ANNOUNCEMENT_NOTIFICATION:
                return map.get("announcementMessage");
            case IMConstants.CHANNEL_ANNOUNCEMENT_MESSAGE:
                return map.get("officialMessage");
			case IMConstants.LOTTERY_ACTIVITY_NOTIFICATION:
				return map.get("lotteryActivityNotice");
            default:
                return map.get("anchorOpenNotice");
        }
    }
}
