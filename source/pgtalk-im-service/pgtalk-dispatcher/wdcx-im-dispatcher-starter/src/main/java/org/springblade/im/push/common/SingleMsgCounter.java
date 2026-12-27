package org.springblade.im.push.common;

import org.springblade.common.mq.entity.ImMessage;

public interface SingleMsgCounter {

    void saveMsgCounter(ImMessage message, long userId, boolean isOnline);
}
