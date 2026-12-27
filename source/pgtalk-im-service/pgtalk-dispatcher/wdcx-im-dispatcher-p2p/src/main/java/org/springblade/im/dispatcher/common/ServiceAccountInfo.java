package org.springblade.im.dispatcher.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 客服账号信息
 *
 * @author Tyd
 * @date 2020/08/19 16:18
 */
@Data
public class ServiceAccountInfo implements Serializable {

    private Long userId;

    private String nickName;

    private String avatar;

}
