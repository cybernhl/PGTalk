package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.finance.entity.RedpacketHistory;
import org.springblade.im.mapper.RedpacketHistoryMapper;
import org.springblade.im.mapper.RedpacketMapper;
import org.springblade.finance.service.RedpacketHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class RedpacketHistoryServiceImpl extends ServiceImpl<RedpacketHistoryMapper, RedpacketHistory> implements RedpacketHistoryService {

    @Autowired
    private RedpacketHistoryMapper redpacketHistoryMapper;

    @Autowired
    private RedpacketMapper redpacketMapper;

    /**
     * 查看抢红包的
     *
     * @param redPacketId
     * @return
     */
    @Override
    public HashMap<String, Object> getRedPacketHistoryInfo(long redPacketId, long userId) {
        Map<String, Object> redPacket = redpacketMapper.selectRedpacket(redPacketId);
        HashMap<String, Object> map = new HashMap<String, Object>();
        if (redPacket != null) {
            Object status = redPacket.get("status");
            if (status != null && "2".equals(status.toString())) {
                long time = Long.parseLong(redPacket.get("finishTime").toString()) - Long.parseLong(redPacket.get("sendTime").toString());
                java.text.DecimalFormat df = new java.text.DecimalFormat("#");
                map.put("time", df.format(Math.rint(time / 1000)));
            } else {
                map.put("time", -1);
            }
        } else {
            map.put("time", -1);
        }
        map.put("redPacket", redPacket == null ? new HashMap<>() : redPacket);

        List<Map<String, Object>> list = redpacketHistoryMapper.selectRedpacketHistory(redPacketId);
        map.put("redPacketHistory", list == null ? new ArrayList<>() : list);
        return map;
    }

    @Override
    public RedpacketHistory getRedpacketHistory (long redPacketId, long userId) {
        return baseMapper.selectOne(new QueryWrapper<>(new RedpacketHistory().setRedPacketId(redPacketId).setUserId(userId)));
    }

    @Override
    public List<RedpacketHistory> getRedpacketHistory(long redPacketId) {
        return baseMapper.selectList(new QueryWrapper<>(new RedpacketHistory().setRedPacketId(redPacketId)));
    }

    @Override
    public List<RedpacketHistory> getRedpacketHistoryList (long userId, long redPacketId) {
        return baseMapper.selectList(new QueryWrapper<>(new RedpacketHistory().setUserId(userId).setRedPacketId(redPacketId)));
    }

}
