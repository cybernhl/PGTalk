package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.RegisterActivity;
import org.springblade.im.user.entity.ImUser;

/**
 * <p>
 * 注册活动 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface RegisterActivityService extends IService<RegisterActivity> {

	/**
	 * 注册赠送
	 *
	 * @param user
	 * @param paramsActivityType
	 */
	void processRegisterActivity(ImUser user, Integer paramsActivityType, Integer specificConditions);
}
