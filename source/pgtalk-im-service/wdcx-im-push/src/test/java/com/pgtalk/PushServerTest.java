package com.pgtalk;

import com.google.gson.Gson;
import org.junit.Test;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.push.model.dto.PushServerDTO;

import java.util.HashMap;

/**
 * @author Tyd
 * @date 2021/06/29 14:40
 */
public class PushServerTest {

    @Test
    public void test() {
        String title = "测试";
        String body = "测试";
        PushServerDTO request = new PushServerDTO();
        request.setType(0);
        request.setApiKey("cbb27e63-92e5-4ffc-bda1-2083e95fce6c");
        request.setTitle(title);
        request.setMessage(body);
        request.setBadge(0);
        request.setClientTime(DateUtil.formatDateTime(DateUtil.now()));
//        request.setDeviceId("21912");
        request.setCustomField(new HashMap<>());
        String postJson = HttpUtil.postJson("https://push.gweb888.com/API/SendMessageToAll.aspx", new Gson().toJson(request));
        System.out.println(postJson);
    }
}
