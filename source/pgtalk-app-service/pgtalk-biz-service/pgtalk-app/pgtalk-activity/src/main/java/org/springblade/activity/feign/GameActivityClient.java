package org.springblade.activity.feign;

import lombok.AllArgsConstructor;
import org.springblade.activity.service.IGameActivityService;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.feign.IGameActivityClient;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore()
@RestController
@AllArgsConstructor
public class GameActivityClient implements IGameActivityClient {

	private IGameActivityService gameActivityService;

	@Override
	public R updateGameActivityWorkPlan() {
		gameActivityService.updateGameActivityWorkPlan();
		return R.status(true);
	}
}
