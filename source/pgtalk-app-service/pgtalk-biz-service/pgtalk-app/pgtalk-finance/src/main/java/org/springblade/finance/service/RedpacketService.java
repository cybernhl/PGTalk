package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.im.finance.entity.Redpacket;
import org.springblade.im.user.entity.ImUser;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface RedpacketService extends IService<Redpacket> {

    boolean checkRedPacket(long redPacketId);

    long createRedPacket(int redPacketCount, long userId, BigDecimal redPacketAmount, int destType, long destId, int redPacketType, String redPacketContent, String command, String limit);

    int checkOpenLimit(long redPacketId, long userId) throws IOException;

    PgPage<Map<String, Object>> getGroupRedPacket(long userId, long groupId, Integer pageNo);

    String updateRedPacket(long redPacketId, String msgId, ImUser user);

    HashMap<String, Object> getRedPacketOpenStatus(long userId, long redpacketId);

    List<Map<String, Object>> getCommandRedpacket(long userId, long destId, int destType) throws IOException;

	void checkAndReturnRed(Integer redPacketTimeOut);

    void newYearRedEnvelopesClear();
}
