package org.springblade.im.connnection.service.friend;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.friend.FriendManager;
import org.springblade.common.cache.friend.model.FriendEnum;
import org.springblade.common.cache.friend.model.FriendInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


@Slf4j
@Service
public class FriendService {

    @Autowired
    private JdbcTemplate jdbc;

	@Autowired
	private FriendManager friendManager;

	public void updateOnline(Long userId, int online) {
		try {
            long currentTimeMillis = System.currentTimeMillis();
            jdbc.update("update im_user set isOnline=?, last_login_time=? where id=?", online, currentTimeMillis, userId);
        } catch (Exception e) {
			log.error("更新在线状态失败");
		}
	}

    /**
     * 检测是不是好友   黑名单也不是好友
     *
     * @param fromId 发送者ID
     * @param destId 接收者 ID
     * @return -1 非好友  0 被拉黑 1 好友状态 2 不收离线消息
     */
    public FriendEnum friendCheck(Long fromId, Long destId) {
        try {
            FriendInfo friendInfo = friendManager.getFriend(fromId, destId);
            if (friendInfo != null) {
                if (friendInfo.getIsBlack() == 1) {
                    return FriendEnum.BLACKLISTED;
                }
                if (friendInfo.getReceiveTip() == 0) {
                    return FriendEnum.BLOCK;
                }
                return FriendEnum.RECEIVE;
            } else {
                friendInfo = new FriendInfo();
                String sql = "select * from im_friend where userId=? and friendId=? and isFriend = 1";
                List<Map<String, Object>> ufriend = jdbc.queryForList(sql, fromId, destId);
                List<Map<String, Object>> dfriend = jdbc.queryForList(sql, destId, fromId);
                if ((ufriend.size() > 0) && (dfriend.size() > 0)) {
                    if (dfriend.get(0).get("isBlack") != null && Integer.parseInt(dfriend.get(0).get("isBlack").toString()) == 1) {
                        friendInfo.setIsBlack(1);
						friendManager.updateFriend(fromId, destId, friendInfo);
                        return FriendEnum.BLACKLISTED;
                    }

                    if (dfriend.get(0).get("receiveTip") != null && Integer.parseInt(dfriend.get(0).get("receiveTip").toString()) == 1) {
                        friendInfo.setReceiveTip(1);
						friendManager.updateFriend(fromId, destId, friendInfo);
                        return FriendEnum.RECEIVE;
                    } else {
                        friendInfo.setReceiveTip(0);
						friendManager.updateFriend(fromId, destId, friendInfo);
                        return FriendEnum.BLOCK;
                    }
                } else {
                    return FriendEnum.NO_FRIEND;
                }
            }

        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return FriendEnum.NO_FRIEND;
        }
    }
}
