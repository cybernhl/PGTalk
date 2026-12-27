package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserPay;
import org.springblade.user.model.dto.BioCodeDTO;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface UserPayService extends IService<UserPay> {

    /**
     * 设置支付密码
     *
     * @param userId
     * @param pwd
     * @return
     */
    Result setPayPwd(Long userId, String pwd);

    Result setBioCode(Long userId, BioCodeDTO dto);

    /**
     * 校验支付密码
     *
     * @param userId
     * @param pwd
     * @return
     */
    Result validatePayPwd(long userId, String pwd);

    /**
     * 是否设置了支付密码
     *
     * @param userId
     * @return
     */
    boolean hasPayPwd(long userId);

    UserPay findByUserId(long userId);

}
