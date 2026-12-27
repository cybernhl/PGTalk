package org.springblade.im.activity.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ACTIVITY_NAME
)
public interface IGameActivityClient {

	String API_PREFIX = "/client";

	String UPDATE_GAME_ACTIVITY_WORK_PLAN = API_PREFIX + "/update-game-activity-work-plan";

	@GetMapping(UPDATE_GAME_ACTIVITY_WORK_PLAN)
	R updateGameActivityWorkPlan();
}
