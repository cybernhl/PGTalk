package org.springblade.im.dispatcher.handler.base;


import org.springblade.common.mq.entity.ImMessage;

/**
 * 系统消息处理
 *
 * @author Tyd
 * @date 2020-11-19 14:47
 */
public interface SysMsgHandler {

    /**
     * 消息处理
     * @param toId
     * @param data
     */
    void messageProcessing(long toId, ImMessage data);

    boolean isMessageStrategy(Integer messageType);
}
