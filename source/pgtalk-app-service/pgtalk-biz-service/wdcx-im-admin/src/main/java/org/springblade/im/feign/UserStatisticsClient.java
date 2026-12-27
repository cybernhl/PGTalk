package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.CountType;
import org.springblade.im.service.IUserStatisticsService;
import org.springblade.im.user.feign.IUserStatisticsClient;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * UserLoginCount Feign
 *
 * @author Chill
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class UserStatisticsClient implements IUserStatisticsClient {

	private IUserStatisticsService userStatisticsService;

	@Override
	public R statistics(Integer type) {

		CountType countType = CountType.getCountType(type);

		switch (countType) {
			case PER_HOUR_LOGIN:
				userStatisticsService.generateSummaryGraphByHour();
				break;
			case PER_DAY_LOGIN:
				userStatisticsService.generateSummaryGraphByDay();
				break;
			case PER_DAY_REGISTER:
				userStatisticsService.generateRegisterCountByDay();
				break;
			case PER_DAY_BUSINESS:
				userStatisticsService.generateBusinessCountByDay();
				break;
			case ONLINE_USER:
				userStatisticsService.generateOnlineUserByHour();
				break;
			default:
				break;
		}
		return R.success("成功");
	}
}
