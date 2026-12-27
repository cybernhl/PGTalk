package org.springblade.im.push.service;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.friend.FriendManager;
import org.springblade.common.cache.friend.model.FriendInfo;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class FriendFromNameService {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private FriendManager friendManager;

    @Autowired
    private BladeRedis bladeRedis;

    public String getFromName(Long userId, Long fromId, String fromName) {
        String remark = "";
        String nickName = "";
        try {
            FriendInfo friendInfo = friendManager.getFriend(fromId, userId);
            if (friendInfo != null && !StringUtils.isAnyBlank(friendInfo.getRemark(), friendInfo.getNickName())) {
                if (StringUtils.isNotBlank(friendInfo.getRemark())) {
                    return friendInfo.getRemark();
                } else if (StringUtils.isNotBlank(friendInfo.getNickName())) {
                    return friendInfo.getNickName();
                } else {
                    return fromName;
                }
            } else {
                remark = queryFriendRemark(userId, fromId);
                nickName = queryUserNickName(fromId);
                if (friendInfo == null) {
                    friendInfo = new FriendInfo();
                }
                friendInfo.setRemark(StringUtils.isBlank(remark) ? "" : remark);
                friendInfo.setNickName(StringUtils.isBlank(nickName) ? fromName : nickName);
                friendManager.updateFriend(fromId, userId, friendInfo);
            }
        } catch (Exception e) {
            log.error("用戶：{}給好友：{}備註或暱稱異常：{}", userId, fromId, e.getMessage(), e);
        }
        log.info("用戶：{}給好友：{}備註或暱稱=={}", userId, fromId, (StringUtils.isBlank(remark) ? nickName : remark));
        return StringUtils.isBlank(remark) ? nickName : remark;
    }

    private String queryFriendRemark(long userId, long fromId) {
        String remark = "";
        String sql = "select * from im_friend where userId=? and friendId=? group by CONCAT(userId,'-',friendId)";
        List<Map<String, Object>> uFriend = jdbc.queryForList(sql, userId, fromId);
        if (uFriend.size() > 0) {
            log.info(JSON.toJSONString(uFriend));
            remark = (String) uFriend.get(0).getOrDefault("remark", "");
        }
        return remark;
    }

    public String queryUserNickName(long userId) {
        return Optional.ofNullable(PGTalkUserCache.getImUser(userId))
                .map(ImUser::getNickName).orElse("");
    }

}

