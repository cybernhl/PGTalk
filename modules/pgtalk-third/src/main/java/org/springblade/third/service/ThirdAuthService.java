package org.springblade.third.service;

import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.third.model.dto.ImAuthDTO;
import org.springblade.third.model.dto.LoginAuthDTO;
import org.springblade.third.model.dto.ThirdAuthDTO;

public interface ThirdAuthService {
    /**
     * 獲取授權碼
     *
     * @author Tyd
     * @date 2019/5/16 13:23
     */
	Result authCode(ImAuthDTO imAuthDto);

	Result authorize(LoginAuthDTO loginAuthDTO);

    /**
     * 获取AccessToken
     *
     * @author Tyd
     * @date 2019/5/16 13:23
     */
    ApiResult getAccessToken(ThirdAuthDTO thirdAuthDTO);

    /**
     * 检查AccessToken有效性
     *
     * @author Tyd
     * @date 2019/5/17 10:10
     */
    ApiResult checkAccessToken(ThirdAuthDTO thirdAuthDTO);

    /**
     * 刷新AccessToken
     *
     * @author Tyd
     * @date 2019/5/17 10:10
     */
    ApiResult refreshAccessToken(ThirdAuthDTO thirdAuthDTO);

    /**
     * 获取用户信息
     *
     * @author Tyd
     * @date 2019/5/17 11:39
     */
    ApiResult getUserInfo(ThirdAuthDTO thirdAuthDTO);

    ApiResult getUserInfoByToken(ThirdAuthDTO thirdAuthDTO);
}
