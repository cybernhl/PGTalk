package org.springblade.friend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.friend.service.FriendRecommendRecordService;
import org.springblade.im.friend.entity.FriendRecommendRecord;
import org.springblade.im.mapper.FriendRecommendRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
@Service
public class FriendRecommendRecordServiceImpl extends ServiceImpl<FriendRecommendRecordMapper, FriendRecommendRecord> implements FriendRecommendRecordService {

    @Override
    public List<FriendRecommendRecord> getRecommendFriend(Long userId) {
        return baseMapper.selectList(new QueryWrapper<FriendRecommendRecord>().lambda().eq(FriendRecommendRecord::getUserId, userId));
    }

    public FriendRecommendRecord findByUserIdAndFriendId(long userId, long friendId) {
        return baseMapper.selectOne(new QueryWrapper<FriendRecommendRecord>().lambda().eq(FriendRecommendRecord::getUserId, userId).eq(FriendRecommendRecord::getRecommendFriendId, friendId));
    }

    @Override
    public void saveRecommendFriendRecord(long userId, long friendId) {
        FriendRecommendRecord record = null;
        if (friendId > 0) {
            record = findByUserIdAndFriendId(userId,friendId);
        }
        if (record == null) {
            record = new FriendRecommendRecord();
            record.setUserId(userId);
            record.setRecommendFriendId(friendId);
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            save(record);
        }
    }
}
