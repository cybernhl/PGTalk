package org.springblade.user.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tencentcloudapi.captcha.v20190722.CaptchaClient;
import com.tencentcloudapi.captcha.v20190722.models.DescribeCaptchaResultRequest;
import com.tencentcloudapi.captcha.v20190722.models.DescribeCaptchaResultResponse;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 腾讯滑块验证
 *
 * @author Tyd
 * @date 2019/5/21 11:37
 */
@Slf4j
@Component
public class CaptchaVerifyUtils {

    @Value("${sliderVerification.appId}")
    private String APP_ID;
    @Value("${sliderVerification.appSecret}")
    private String APP_SECRET;

    public int verifyTicket(String ticket, String rand, String userIp) {
        try {
            Credential cred = new Credential("AKIDf8KFvMPR64pdAQeGH1g6HAo8F5gK45IN", "i02pOinc9sMaXCbkdF6BE3aAF4cQlOkp");

            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("captcha.tencentcloudapi.com");

            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);

            CaptchaClient client = new CaptchaClient(cred, "ap-singapore", clientProfile);
            Map<String, String> map = new HashMap<String, String>();
            map.put("CaptchaType","9");
            map.put("Ticket",ticket);
            map.put("UserIp",userIp);
            map.put("Randstr",rand);
            map.put("CaptchaAppId",APP_ID);
            map.put("AppSecretKey",APP_SECRET);
            String params = Func.toJson(map);

            DescribeCaptchaResultRequest req = DescribeCaptchaResultRequest.fromJsonString(params, DescribeCaptchaResultRequest.class);

            DescribeCaptchaResultResponse resp = client.DescribeCaptchaResult(req);

            String res = DescribeCaptchaResultRequest.toJsonString(resp);

            JSONObject result = JSON.parseObject(res);
            int code = result.getInteger("CaptchaCode");
            return code;

        } catch (TencentCloudSDKException e) {
            log.error("请求验证失败：" + e.getMessage(), e);
        }


        return -1;
    }
}
