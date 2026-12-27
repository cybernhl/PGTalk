package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户信息
 *
 * @author Tyd
 * @date 2021/01/19 14:06
 */
@ApiModel
@Getter
@Setter
public class UserInfo {
    private Long userId;
    private String nickname;
    private String headUrl;
    /**
     * 粉丝数量
     */
    private int fansCount;
    /**
     * 是否关注
     */
    private int isSubscribe;
    /**
     * 是否禁言
     */
    private int isMute;
}
