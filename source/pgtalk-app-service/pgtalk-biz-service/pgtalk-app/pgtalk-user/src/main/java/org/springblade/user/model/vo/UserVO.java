package org.springblade.user.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户
 *
 * @author Tyd
 * @date 2020/09/18 10:12
 */
@Data
public class UserVO implements Serializable {

    private Long id;
    private String name;
    private String idNo;
    private String nickName;
    private String realName;
    private String mobile;
    private String mail;
    private String sex;
    private Long birthday;
    private String sign;
    private String province;
    private Integer isOnline;
    private Integer needAuth;
    private Integer searchMobile;
    private Integer newNotification;
    private String city;
    private String district;
    private Long createTime;
    private Integer status;
    private String detail;
    private Integer isAuth;
    private String headUrl;
    private Long recommandUserId;
    private String longitude;
    private String feedBackImage;
    private String latitude;
    private Integer isBusiness;
}
