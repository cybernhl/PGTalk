package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.im.live.feign.ILiveMessageClient;
import org.springblade.im.service.ILiveRoomRecordService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 直播消息
 *
 * @author Tyd
 * @date 2021/11/22 16:43
 */
@Slf4j
@ApiIgnore()
@RestController
@AllArgsConstructor
public class LiveMessageClient implements ILiveMessageClient {

	private final ILiveRoomRecordService liveRoomRecordService;

	@Override
	@RedisLock("PullLiveMessageLock")
	public R pullLiveMessage(Integer isFinish) {
		liveRoomRecordService.pullLiveMessage(isFinish);
		return R.status(true);
	}

}
