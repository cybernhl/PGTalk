package org.springblade.third.service.impl;

import com.google.common.collect.Maps;
import org.springblade.third.service.ThirdAccessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 第三方工厂类
 *
 * @author Tyd
 * @date 2020/3/12 11:14
 */
@Component
public class ThirdAccessMethodConfiguration {

	@Autowired
    private Map<String, ThirdAccessService> thirdAccessServiceHashMap = Maps.newHashMap();

    public ThirdAccessService getThirdAccessService(String type){
        return thirdAccessServiceHashMap.get(type);
    }
}
