package org.springblade.group.service;

import org.springblade.common.utils.Result;

import java.io.IOException;

public interface RobotService {
    /**
     * @param @param  groupId
     * @param @param  userId
     * @param @return 参数
     * @return Result    返回类型
     * @throws IOException *
     * @throws
     * @Title: openRobot
     * @Description: 开通群聊机器人
     */
    Result openRobot(Long groupId, Long userId) throws IOException;

    /**
     * @param @param  groupId
     * @param @param  userId
     * @param @return 参数
     * @return Result    返回类型
     * @throws IOException *
     * @throws
     * @Title: closeRobot
     * @Description: 关闭群聊机器人
     */
    Result closeRobot(Long groupId, Long userId) throws IOException;

    /***
     *
     * @Title: setWelcome
     * @Description: 设置欢迎语
     * @param @param groupId
     * @param @param userId
     * @param @param welcome
     * @param @return    参数
     * @return Result    返回类型
     * @throws
     */
    Result setWelcome(Long groupId, Long userId, String welcome);

    /***
     *
     * @Title: cancelWelcome
     * @Description: 取消欢迎语
     * @param @param groupId
     * @param @param userId
     * @param @param welcome
     * @param @return    参数
     * @return Result    返回类型
     * @throws
     */
    Result cancelWelcome(Long groupId, Long userId);
}
