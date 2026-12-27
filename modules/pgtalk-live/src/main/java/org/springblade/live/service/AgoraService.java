package org.springblade.live.service;

import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;

public interface AgoraService {
    /**
     * 开始鉴黄
     *
     * @param anchorId
     */
    void startDetectYellow(String anchorId, Long recordId);

    /**
     * 开始鉴黄
     *
     * @param anchorId
     */
    void stopDetectYellow(String anchorId);

	void startRecording(String anchorId, Long recordId);

	void stopRecording(String anchorId,Long recordId);

	void stopShareScreen(String anchorId);

	Result identifyYellowCallback(String params);

    Result realTimeMessageCallback(String params, String signature);

	Result liveScreencastMessageCallback(String params, String signature);

	void startLiveRobotTask(Long anchorId, Long recordId);

	R screenRecording(String anchorId);
}
