package org.springblade.creditcard.factory;

import com.google.common.collect.Maps;
import org.springblade.creditcard.service.CreditCardApiService;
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
public class CreditCardFactory {

    private Map<String, CreditCardApiService> creditCardServiceServiceMap = Maps.newHashMap();

	@Autowired(required = false)
    private List<CreditCardApiService> creditCardServiceServices;

    @PostConstruct
    public void init() {
		if (creditCardServiceServices != null) {
			creditCardServiceServices.forEach(creditCardApiService ->
				creditCardServiceServiceMap.put(creditCardApiService.getType().name(),creditCardApiService));
		}
    }

    public CreditCardApiService getCreditCardService(String type){
        return creditCardServiceServiceMap.get(type);
    }
}
