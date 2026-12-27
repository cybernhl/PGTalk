package org.springblade.coupon.factory;

import com.google.common.collect.Maps;
import org.springblade.coupon.service.CouponSettlementService;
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
public class CouponSettlementFactory {

	private Map<Integer, CouponSettlementService> couponSettlementServiceMap = Maps.newHashMap();

	@Autowired
	private List<CouponSettlementService> couponSettlementServices;

	@PostConstruct
	public void init() {
		if (couponSettlementServices != null) {
			couponSettlementServices.forEach(couponSettlementService ->
				couponSettlementServiceMap.put(couponSettlementService.getCouponCategory().getType(), couponSettlementService));
		}
	}

	public CouponSettlementService getCouponSettlementService(Integer type){
		return couponSettlementServiceMap.get(type);
	}

}
