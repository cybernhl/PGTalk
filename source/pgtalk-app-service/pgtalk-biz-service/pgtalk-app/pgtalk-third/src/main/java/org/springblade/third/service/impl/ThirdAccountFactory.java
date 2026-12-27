package org.springblade.third.service.impl;

import com.google.common.collect.Maps;
import org.springblade.third.service.ThirdApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

/**
 * 第三方对接工厂类
 *
 * @author Tyd
 * @date 2021/04/12 11:31
 */
@Component
public class ThirdAccountFactory {

    private Map<String, ThirdApiService> thirdApiServiceMap = Maps.newHashMap();

    @Autowired
    private List<ThirdApiService> thirdApiServices;

    @PostConstruct
    public void init() {
        thirdApiServices.forEach(virtualAccountService ->
                thirdApiServiceMap.put(virtualAccountService.getType(),virtualAccountService));
    }

    public ThirdApiService getThirdApiService(String type){
        return thirdApiServiceMap.get(type);
    }
}
