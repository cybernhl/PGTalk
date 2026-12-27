package org.springblade.im.push.common;

import org.springblade.common.mq.entity.ImMessage;

import java.util.List;

/**
 * @author Tyd
 * @date 2021/07/09 11:27
 */
public interface BatchMsgCounter {

    void saveGroupOfflineMsgCounter(ImMessage message, List<Long> userIdList) throws InterruptedException;
}
