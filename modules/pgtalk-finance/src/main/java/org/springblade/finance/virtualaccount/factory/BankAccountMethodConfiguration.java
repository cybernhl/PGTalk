package org.springblade.finance.virtualaccount.factory;

import com.google.common.collect.Maps;
import org.springblade.finance.virtualaccount.IVirtualAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

/**
 * 虚拟账号工厂类
 *
 * @author Tyd
 * @date 2020/3/12 11:14
 */
@Component
public class BankAccountMethodConfiguration {

    private Map<String, IVirtualAccountService> virtualAccountServiceMap = Maps.newHashMap();

    @Autowired
    private List<IVirtualAccountService> virtualAccountServices;

    @PostConstruct
    public void init() {
        virtualAccountServices.forEach(virtualAccountService ->
                virtualAccountServiceMap.put(virtualAccountService.getType().getCode(),virtualAccountService));
    }

    public IVirtualAccountService getVirtualAccountService(String type){
        return virtualAccountServiceMap.get(type);
    }
}
