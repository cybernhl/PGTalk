package org.springblade.third.service;

import org.springblade.common.utils.Result;
import org.springblade.im.user.entity.ImUser;
import org.springblade.third.model.dto.ThirdOperateDTO;

public interface ThirdApiService {

    String getType();

	Result userBind(Long userId, ThirdOperateDTO thirdOperateDTO);

	Result userUnBind(Long userId);

	Result getBalance(Long userId);

	Result recharge(Long userId, ThirdOperateDTO thirdOperateDTO);
}
