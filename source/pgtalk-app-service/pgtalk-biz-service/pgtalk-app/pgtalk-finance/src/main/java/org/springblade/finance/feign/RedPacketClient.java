package org.springblade.finance.feign;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.finance.service.RedpacketService;
import org.springblade.im.finance.feign.IRedPacketClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author Tyd
 * @date 2021/04/28 16:42
 */
@Slf4j
@ApiIgnore()
@RestController
public class RedPacketClient implements IRedPacketClient {

	@Autowired
	private RedpacketService redpacketService;

	@Override
	@RedisLock("ReturnRedPacket")
	public R checkAndReturnRed(Integer redPacketTimeOut) {
		redpacketService.checkAndReturnRed(redPacketTimeOut);
		return R.status(true);
	}

	@Override
	@RedisLock("NewYearRedEnvelopesClear")
	public R newYearRedEnvelopesClear() {
		redpacketService.newYearRedEnvelopesClear();
		return R.status(true);
	}
}
