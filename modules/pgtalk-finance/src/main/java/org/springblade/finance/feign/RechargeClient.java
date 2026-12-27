package org.springblade.finance.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.finance.service.RechargeRecordService;
import org.springblade.im.finance.feign.IRechargeClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;

/**
 * 充值相关
 *
 * @author Tyd
 * @date 2021/06/09 17:36
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class RechargeClient implements IRechargeClient {

	@Autowired
	private RechargeRecordService rechargeRecordService;

	@Override
	public R<BigDecimal> sumRechargePgTotal(Long userId, Long startTime, Long endTime) {
		return R.data(rechargeRecordService.sumRechargePgTotal(userId, startTime, endTime));
	}
}
