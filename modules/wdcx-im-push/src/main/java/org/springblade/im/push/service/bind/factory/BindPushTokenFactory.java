package org.springblade.im.push.service.bind.factory;

import org.springblade.im.push.enums.PushType;
import org.springblade.im.push.service.bind.BindPushTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 推送token绑定
 *
 * @author Tyd
 * @date 2021-03-17 19:16
 */
@Component
public class BindPushTokenFactory {

    @Autowired
    private Map<String, BindPushTokenService> map;


    public BindPushTokenService getBindPushTokenService(Integer code) {

        if (Objects.isNull(code)) {
            return null;
        }

        PushType pushType = PushType.getEnumByCode(code);

        switch (pushType) {
            case 极光:
                return map.get("jPushBindPushTokenService");
            case 谷歌:
                return map.get("googleBindPushTokenService");
            case AIRSHIP:
                return map.get("airShipBindPushTokenService");
            case 阿里云:
                return map.get("aliYunBindPushTokenService");
            case PUSH_SERVER:
                return map.get("pushServerBindPushTokenService");
            default:
                return null;
        }
    }
}
