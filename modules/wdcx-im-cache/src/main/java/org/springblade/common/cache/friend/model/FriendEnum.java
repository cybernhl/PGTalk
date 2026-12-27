package org.springblade.common.cache.friend.model;

/**
 * @author azx
 * 好友关系
 */
public enum FriendEnum {
    /**
     * 未知
     */
    NO_FRIEND(-1),
    /**
     * 黑名单
     */
    BLACKLISTED(0),
    /**
     * 好友
     */
    FRIEND(1),

    /**
     * 接收
     */
    RECEIVE(2),
    /**
     * 屏蔽
     */
    BLOCK(3);

    private final int code;


    public int getCode() {
        return code;
    }

    FriendEnum(int code) {
        this.code = code;
    }

}
