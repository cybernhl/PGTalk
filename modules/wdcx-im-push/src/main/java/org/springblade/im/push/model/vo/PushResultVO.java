package org.springblade.im.push.model.vo;

import lombok.Data;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;

import java.util.Date;
import java.util.Map;

/**
 * 推送日志
 *
 * @author Tyd
 * @date 2021/06/21 19:55
 */
@Data
public class PushResultVO {

    private String result;

    private String messageSendTime;

    private String pushSendTime;

    private String pushReceiveTime;

    private Long userId;

    private Long destId;

    private String msgId;

    public static PushResultVO build(Map<String, String> params, Date pushSendTime, String result) {
        PushResultVO pushResultVO = new PushResultVO();
        pushResultVO.setResult(result);
        pushResultVO.setMessageSendTime(DateUtil.format(new Date(Func.toLong(params.get("sendTime"))), "yyyy-MM-dd HH:mm:ss.SSS"));
        pushResultVO.setPushSendTime(DateUtil.format(pushSendTime, "yyyy-MM-dd HH:mm:ss.SSS"));
        pushResultVO.setPushReceiveTime(DateUtil.format(DateUtil.now(), "yyyy-MM-dd HH:mm:ss.SSS"));
        pushResultVO.setUserId(Func.toLong(params.get("userId")));
        pushResultVO.setDestId(Func.toLong(params.get("destId")));
        pushResultVO.setMsgId(Func.toStr(params.get("msgId")));
        return pushResultVO;
    }

}
