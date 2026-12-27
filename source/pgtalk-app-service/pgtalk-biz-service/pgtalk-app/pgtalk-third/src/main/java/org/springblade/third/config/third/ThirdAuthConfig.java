package org.springblade.third.config.third;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 第三方授权配置
 *
 * @author Tyd
 * @date 2020/2/21 14:23
 */
@Data
@Component
public class ThirdAuthConfig {

    //金砖登录授权配置
    @Value("${jz_appId}")
    public String jz_appId;

    @Value("${jz_dataKey}")
    public String jz_dataKey;

    @Value("${jz_secretKey}")
    public String jz_secretKey;

    @Value("${jz_url}")
    public String jz_url;

    @Value("${fbs_exchangeRateUrl}")
    public String fbs_exchangeRateUrl;

    @Value("${fbs_RequestToken}")
    public String fbs_RequestToken;

}
