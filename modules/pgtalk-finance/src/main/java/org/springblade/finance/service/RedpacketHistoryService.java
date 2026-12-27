package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.RedpacketHistory;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface RedpacketHistoryService extends IService<RedpacketHistory> {

    HashMap<String, Object> getRedPacketHistoryInfo(long redPacketId, long userId);

    RedpacketHistory getRedpacketHistory(long redPacketId, long userId);

    List<RedpacketHistory> getRedpacketHistory(long redPacketId);

    List<RedpacketHistory> getRedpacketHistoryList(long userId, long redPacketId);
}
