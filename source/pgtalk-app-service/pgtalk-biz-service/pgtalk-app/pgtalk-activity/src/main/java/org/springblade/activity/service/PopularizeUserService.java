package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.PopularizeUser;

import java.math.BigDecimal;

public interface PopularizeUserService extends IService<PopularizeUser> {

	PopularizeUser getPopularizeUser(long userId);

	Result createPopularizeUser (long userId);

	BigDecimal getTotalPopularizeMoney();
}
