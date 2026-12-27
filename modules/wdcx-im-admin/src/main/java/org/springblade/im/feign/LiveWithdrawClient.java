package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.im.live.feign.ILiveWithdrawClient;
import org.springblade.im.service.ILiveAgentWithdrawService;
import org.springblade.im.service.ILiveWithdrawService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 直播声聊提现
 *
 * @author Tyd
 * @date 2021/06/23 16:07
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class LiveWithdrawClient implements ILiveWithdrawClient {

	@Autowired
	private ILiveWithdrawService liveWithdrawService;

	@Autowired
	private ILiveAgentWithdrawService liveAgentWithdrawService;

	@Override
	@RedisLock(value = "automaticLiveSettlement", leaseTime = 60 * 60)
	public R automaticLiveSettlement(String date) {
		return liveWithdrawService.automaticLiveSettlement(date);
	}

	@Override
	@RedisLock(value = "automaticVoiceChatSettlement", leaseTime = 60 * 60)
	public R automaticVoiceChatSettlement(String date) {
		return liveWithdrawService.automaticVoiceChatSettlement(date);
	}

	@Override
	@RedisLock(value = "automaticAgentLiveSettlement", param = "#withdrawType", leaseTime = 60 * 60)
	public R automaticAgentLiveSettlement(Integer withdrawType, Integer checkoutPeriod, String date) {
		return liveAgentWithdrawService.automaticAgentLiveSettlement(withdrawType, checkoutPeriod, date);
	}

}
