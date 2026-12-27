package org.springblade.im.feign;

import io.seata.spring.annotation.GlobalTransactional;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.agora.media.PackableEx;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.ExtendData;
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.live.entity.LiveAgentWithdraw;
import org.springblade.im.service.IBusinessAgentWithdrawService;
import org.springblade.im.service.ILiveAgentWithdrawService;
import org.springblade.im.service.ILiveWithdrawService;
import org.springblade.im.user.feign.IBusinessWithdrawClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author Tyd
 * @date 2021/08/26 19:09
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class BusinessWithdrawClient implements IBusinessWithdrawClient {

	@Autowired
	private IBusinessAgentWithdrawService businessAgentWithdrawService;

	@RedisLock(value = "automaticBusinessSettlement", param = "#withdrawType", leaseTime = 60 * 60)
	@GlobalTransactional
	@Override
	public R automaticBusinessSettlement(Integer checkoutPeriod, String date) {
		return businessAgentWithdrawService.automaticBusinessSettlement(checkoutPeriod, date);
	}
}
