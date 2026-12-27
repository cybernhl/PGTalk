package org.springblade.im.connnection.notice;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 離線消息計數
 *
 * @author Tyd
 * @date 2022/05/18 15:58
 */
@Data
@AllArgsConstructor
public class OfflineChatSessionCount implements Serializable {

    // 對方ID
    private Long fromId;

    // 消息類型
    private Integer fromType;

    // 離線消息數量
    private Integer msgCount;

    // 同步消息數量
    private Integer syncCount;

    // @消息的消息ID
    private String atMsgId;

    // 在線消息數量
    private Integer onlineCount;

    // 最後一條消息
    private String newMsg;

    public OfflineChatSessionCount(Long fromId, Integer fromType, Integer msgCount, String newMsg) {
        this.fromId = fromId;
        this.fromType = fromType;
        this.msgCount = msgCount;
        this.newMsg = newMsg;
    }

    public OfflineChatSessionCount(Long fromId, Integer fromType, Integer msgCount, Integer syncCount, Integer onlineCount, String atMsgId, String newMsg) {
        this.fromId = fromId;
        this.fromType = fromType;
        this.msgCount = msgCount;
        this.syncCount = syncCount;
        this.onlineCount = onlineCount;
        this.newMsg = newMsg;
        this.atMsgId = atMsgId;
    }
}
