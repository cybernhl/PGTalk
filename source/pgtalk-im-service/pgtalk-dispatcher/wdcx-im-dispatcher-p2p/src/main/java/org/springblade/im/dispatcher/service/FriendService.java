package org.springblade.im.dispatcher.service;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.friend.FriendManager;
import org.springblade.common.cache.friend.model.FriendEnum;
import org.springblade.common.cache.friend.model.FriendInfo;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class FriendService {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private FriendManager friendManager;

    @Autowired
    private BladeStringRedis bladeStringRedis;


    /**
     * 检测是不是好友   黑名单也不是好友
     *
     * @param userId 发送者ID
     * @param destId 接收者 ID
     * @return -1 非好友  0 被拉黑 1 好友状态 2 不收离线消息
     */
    public FriendEnum friendCheck(Long userId, Long destId) {
        try {
            FriendInfo friendInfo = friendManager.getFriend(userId, destId);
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
                String sql = "select * from im_friend where userId=? and friendId=?";
                List<Map<String, Object>> ufriend = jdbc.queryForList(sql, userId, destId);
                List<Map<String, Object>> dfriend = jdbc.queryForList(sql, destId, userId);
                if ((ufriend.size() > 0) && (dfriend.size() > 0)) {
                    if (dfriend.get(0).get("isBlack") != null && Integer.parseInt(dfriend.get(0).get("isBlack").toString()) == 1) {
                        friendInfo.setIsBlack(1);
                        friendManager.updateFriend(userId, destId, friendInfo);
                        return FriendEnum.BLACKLISTED;
                    }

                    if (dfriend.get(0).get("receiveTip") != null && Integer.parseInt(dfriend.get(0).get("receiveTip").toString()) == 1) {
                        friendInfo.setReceiveTip(1);
                        friendManager.updateFriend(userId, destId, friendInfo);
                        return FriendEnum.RECEIVE;
                    } else {
                        friendInfo.setReceiveTip(0);
                        friendManager.updateFriend(userId, destId, friendInfo);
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

    /**
     * 检测是否为客服账号
     *
     * @param userId 用户Id
     * @return 是返回 true
     */
    public String serviceCheck(long userId) {
        return bladeStringRedis.hGet(RedisConstant.SERVICE_ACCOUNT, String.valueOf(userId));
    }

    /**
     * 处理二维码收付款
     */
    public ImMessage processQrCodeTransfer(ImMessage data) {
        String remark = data.getFromName();
        String avatar = data.getImageIconUrl();
        try {
            if (data.getMessageType() == IMConstants.MSG_TYPE_QR_TRANSFER) {
                String sql = "select * from im_business where user_id = ? and status = 1";
                List<Map<String, Object>> business = jdbc.queryForList(sql, data.getFromId());
                if (business.size() > 0) {
                    remark = business.get(0).get("nick_name").toString();
                    avatar = business.get(0).get("avatar").toString();
                }
                JSONObject jsonObject = JSONObject.parseObject(data.getContent());
                if (jsonObject.containsKey("businessId")) {
                    if (business.size() > 0) {
                        jsonObject.put("businessId", business.get(0).get("id").toString());
                    } else {
                        jsonObject.put("businessId", "");
                    }
                }
                log.info("商家名称=={}", remark);
                log.info("商家头像=={}", avatar);
                data.setFromName(remark);
                data.setContent(jsonObject.toJSONString());
                return data;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return data;
    }
}

