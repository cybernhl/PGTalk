package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.user.dto.UserIdCardAuthDTO;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.user.model.dto.RealAuthBindBankCard;
import org.springblade.im.user.dto.RealAuthDTO;
import org.springblade.user.model.vo.RealAuthVO;

/**
 * <p>
 * 实名认证 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface UserRealAuthService extends IService<UserRealAuth> {

    /**
     * 获取实名认证信息
     * @param userId
     * @return
     */
    UserRealAuth getUserRealAuth(Long userId);

    /**
     * 获取实名认证信息
     * @param userId
     * @return
     */
    Result<RealAuthVO> getUserRealAuthInfo(Long userId);

	boolean isExistCardNo(Long userId, String cardNo);

	/**
     * 实名认证
     * @param realAuth
     * @return
     */
    Result updateAuth(RealAuthDTO realAuth);

	/**
	 * 身份政实名认证
	 * @param userIdCardAuthDTO
	 * @param status
	 * @return
	 */
	Result<String> updateIdCardAuth(UserIdCardAuthDTO userIdCardAuthDTO, int status);


    /**
     * 实名认证并绑定银行卡
     * @param realAuthBindBankCard
     * @return
     */
    Result realAuthBindBankCard(RealAuthBindBankCard realAuthBindBankCard);

	boolean deleteUserRealAuth(Long userId);
}
