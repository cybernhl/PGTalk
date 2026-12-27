package org.springblade.im.connnection.notice;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 離線聊天消息計數
 *
 * @author Tyd
 * @date 2022/05/17 17:10
 */
@Data
@AllArgsConstructor
public class OfflineChatSessions implements Serializable {

    private Long offlineMsgTotal;

    private List<OfflineChatSessionCount> messageSessionList;
}
