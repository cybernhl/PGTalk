package org.springblade.im.store.service.message;



import org.springblade.common.mq.entity.ImMessage;

import java.util.List;

/**
 * 消息处理
 *
 * @author Tyd
 * @date 2020/07/02 14:35
 */
public interface IMessageService {

    /**
     * 存储消息
     *
     * @param msg 消息
     * @return 是否成功
     */
    boolean saveCloudMessage(List<ImMessage> msg);

	/**
	 * 存储消息
	 *
	 * @param msg 消息
	 * @return 是否成功
	 */
	boolean saveCloudMessage(ImMessage msg);

    /**
     * 更新已读消息
     *
     * @param msg    消息
     * @param userId 消息读取用户
     * @return 是否成功
     */
    boolean updateCloudMessage(ImMessage msg, long userId);

    /**
     * 撤回
     *
     * @param msg 消息
     * @return 是否成功
     */
    boolean withdrawCloudMessage(List<ImMessage> msg);

	/**
	 * 撤回
	 *
	 * @param msg 消息
	 * @return 是否成功
	 */
	boolean withdrawCloudMessage(ImMessage msg);

    /**
     * 存储个人历史记录
     *
     * @param msg    消息
     * @param userId 用户Id
     * @return 是否成功
     */
    boolean saveCloudSingleMessage(ImMessage msg, long userId);

	/**
	 * 保存声聊聊天消息
	 * @param message 消息
	 * @return 是否成功
	 */
	boolean saveVoiceMessage(ImMessage message);

}
