package org.springblade.user.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 阿里云直传
 *
 * @author Tyd
 * @date 2020/11/13 15:45
 */
@Data
public class OssStsTokenVO implements Serializable {

    private String securityToken;
    private String accessKeySecret;
    private String accessKeyId;
    private String expiration;
    private String bucketName;
    private String endpoint;
    private String objectKey;
    private String domain;

}
