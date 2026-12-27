package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.user.TokenCacheManager;
import org.springblade.common.utils.PasswordUtil;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.UserPayMapper;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserPay;
import org.springblade.user.cache.UserCacheManager;
import org.springblade.user.model.dto.BioCodeDTO;
import org.springblade.user.service.UserPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class UserPayServiceImpl extends ServiceImpl<UserPayMapper, UserPay> implements UserPayService {

    @Autowired
    private UserCacheManager userCacheManager;
    @Autowired
    private TokenCacheManager tokenCacheManager;

    /**
     * 生物密码前缀
     */
    private final static String BIO_CODE_PREFIX = "BC@";

    private UserPay getUserPayByUserId(Long userId) {
        return this.lambdaQuery().eq(UserPay::getUserId, userId).one();
    }

    @Override
	public Result setPayPwd(Long userId, String pwd) {
        UserPay userPay = getUserPayByUserId(userId);
//        if (userPay != null && pwd.equals(userPay.getOldPwd())) {
//            return Result.createFail(TipConstant.PAY_PWD_SAME_WITH_LAST);
//        }
        if (userPay != null && userPay.getUserId() > 0) {
            String salt = userPay.getSalt();
            if (StringUtils.isBlank(salt)) {
                salt = PasswordUtil.getSalt();
                userPay.setSalt(salt);
            }
            userPay.setOldPwd(userPay.getPayPwd());
            userPay.setPayPwd(PasswordUtil.encrypt(pwd, salt));
            userPay.setUpdateTime(System.currentTimeMillis());
            this.updateById(userPay);
        } else {
            String salt = PasswordUtil.getSalt();
            userPay = new UserPay();
            userPay.setUserId(userId);
            userPay.setSalt(salt);
            userPay.setCreateTime(System.currentTimeMillis());
            userPay.setUpdateTime(System.currentTimeMillis());
            userPay.setPayPwd(PasswordUtil.encrypt(pwd, salt));
            this.save(userPay);
        }
        return Result.createSimpleSuccess(TipConstant.PAY_PWD_SETTING_SUCCESS);
    }

    @Override
    public Result setBioCode(Long userId, BioCodeDTO dto) {
        UserPay userPay = getUserPayByUserId(userId);
        if (Objects.isNull(userPay)) {
            return Result.createFail(TipConstant.PLEASE_SET_SECURE_PASSWORD);
        }
        boolean checkCode = checkCode(userId, dto);
        if (!checkCode) {
            return Result.createFail(TipConstant.SETTING_ERROR);
        }
        if (!PasswordUtil.check(dto.getPayPwd(), userPay.getPayPwd(), userPay.getSalt())) {
            return Result.createFail(TipConstant.PAY_PWD_INCORRECT);
        }
        String salt = userPay.getSalt();
        String bioCode = dto.getUniqueId().concat("@@").concat(userId.toString());
        userPay.setUniqueId(dto.getUniqueId());
        userPay.setBioCode(PasswordUtil.encrypt(DigestUtil.md5Hex(bioCode), salt));
        userPay.setUpdateTime(System.currentTimeMillis());
        this.updateById(userPay);
        return Result.createSimpleSuccess(TipConstant.PAY_FINGERPRINT_SETTING_SUCCESS);
    }

    /**
     * 校验检核码
     * @param userId
     * @param dto
     * @return
     */
    private static boolean checkCode(Long userId, BioCodeDTO dto) {
        String checkCode = dto.getCheckCode();
        String pwd = dto.getPayPwd().toUpperCase();
        String uniqueId = dto.getUniqueId();
        String result = DigestUtil.md5Hex(pwd.concat("@@").concat(uniqueId).concat("@@").concat(userId.toString()));
        if (checkCode.equals(result)) {
            return true;
        }
        return false;
    }

    @Override
    public Result validatePayPwd(long userId, String pwd) {
        if (StringUtils.isBlank(pwd)) {
            return Result.createFail(TipConstant.PAY_PWD_INCORRECT);
        }
        String userStr = String.valueOf(userId);
        int count = userCacheManager.getUserPayErrCount(userStr);
        if (count >= 5) {
            tokenCacheManager.deleteAppToken(userStr);
            userCacheManager.deleteUserPayErrCount(userStr);
            return Result.createSimpleSuccess(601, TipConstant.PASSWORD_INCORRECT_MANY_TIMES);
        }
        boolean hasPayPwd = hasPayPwd(userId);
        if (!hasPayPwd) {
            return Result.createFail(TipConstant.PLEASE_SET_SECURE_PASSWORD);
        }
        UserPay userPay = getUserPayByUserId(userId);
        String salt = userPay.getSalt();
        String payPwd;
        if (StringUtils.startsWith(pwd, BIO_CODE_PREFIX)) {
            pwd = pwd.substring(BIO_CODE_PREFIX.length());
            payPwd = userPay.getBioCode();
            String oldBioCode = DigestUtil.md5Hex(userPay.getUniqueId().concat("@@").concat(userPay.getUserId().toString()));
            //若是不匹配,则说明变更设备了
            if (!oldBioCode.equals(pwd)) {
                return Result.createSimpleSuccess(602, TipConstant.BIOMETRIC_VERIFICATION_HAS_BEEN_CHANGED_PLEASE_RESET);
            }
        } else {
            payPwd = userPay.getPayPwd();
        }
        if (PasswordUtil.check(pwd, payPwd, salt)) {
            return Result.createSuccessData("success");
        }
        userCacheManager.increaseUserPayErrCount(userStr);
        return Result.createFail(TipConstant.PAY_PWD_INCORRECT);
    }

    @Override
    public boolean hasPayPwd(long userId) {
        UserPay userPay = getUserPayByUserId(userId);
        if (userPay != null && userPay.getUserId() > 0) {
            return true;
        }
        return false;
    }

    @Override
    public UserPay findByUserId(long userId) {
        return baseMapper.selectOne(new QueryWrapper<>(new UserPay().setUserId(userId)));
    }
}
