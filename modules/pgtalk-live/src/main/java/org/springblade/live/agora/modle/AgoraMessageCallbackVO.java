package org.springblade.live.agora.modle;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 声网实时消息回调
 *
 * @author Tyd
 * @date 2021/03/26 14:54
 */
@NoArgsConstructor
@Data
public class AgoraMessageCallbackVO {


    /**
     * noticeId : 2004568089:44756:107
     * notifyMs : 1616741563863
     * eventType : 107
     * sid : A83BACFA05B047B39CD137B01BA83DC8
     * payload : {"platform":1,"account":"","channelName":"161674155569121907","ts":1616741563,"uid":21907}
     * productId : 1
     */

    private String noticeId;
    private Long notifyMs;
    private Integer eventType;
    private String sid;
    private JSONObject payload;
    private Integer productId;
}
