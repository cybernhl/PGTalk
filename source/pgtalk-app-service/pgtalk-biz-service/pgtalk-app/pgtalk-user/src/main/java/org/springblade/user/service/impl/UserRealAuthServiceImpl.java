package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.UserRealAuthMapper;
import org.springblade.im.user.dto.RealAuthDTO;
import org.springblade.im.user.dto.UserIdCardAuthDTO;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.user.model.dto.BankCardDTO;
import org.springblade.user.model.dto.RealAuthBindBankCard;
import org.springblade.user.model.vo.RealAuthVO;
import org.springblade.user.service.UserBankCardService;
import org.springblade.user.service.UserRealAuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * <p>
 * 实名认证 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Service
public class UserRealAuthServiceImpl extends ServiceImpl<UserRealAuthMapper, UserRealAuth> implements UserRealAuthService {

    @Autowired
    private UserBankCardService userBankCardService;

    @Override
    public UserRealAuth getUserRealAuth(Long userId) {
        return this.lambdaQuery().eq(UserRealAuth::getUserId, userId).one();
    }

	@Override
    public boolean isExistCardNo(Long userId, String cardNo) {
		return this.lambdaQuery().ne(UserRealAuth::getUserId, userId).eq(UserRealAuth::getCardNo, cardNo).count() > 0;
    }

    /**
     * 实名认证
     *
     * @author Tyd
     * @date 2020-11-02 14:31
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateAuth(RealAuthDTO realAuth) {
		Long userId = realAuth.getUserId();
		UserRealAuth userRealAuth = getUserRealAuth(userId);
        if (Objects.nonNull(userRealAuth)) {
            if (ReviewStatus.ING.getCode().equals(userRealAuth.getStatus())) {
                return Result.createFail(TipConstant.REVIEWING_NO_SUBMIT);
            }
            if (ReviewStatus.SUCCESS.getCode().equals(userRealAuth.getStatus())) {
                return Result.createFail(TipConstant.REVIEW_SUCCESS_NO_SUBMIT);
            }
        }
        if (StringUtils.isBlank(realAuth.getRealName())) {
            return Result.createFail(TipConstant.NAME_EMPTY);
        }
        if (Objects.isNull(realAuth.getType())) {
            return Result.createFail(TipConstant.CERTIFICATE_TYPE_NO_EMPTY);
        }
        if (StringUtils.isBlank(realAuth.getCardNo())) {
            return Result.createFail(TipConstant.ID_NUMBER_NO_EMPTY);
        }
        if (StringUtils.isBlank(realAuth.getFrontUrl())) {
            return Result.createFail(TipConstant.FRONT_PHOTO_NO_EMPTY);
        }
        UserRealAuth userRealAuthNew = new UserRealAuth();
        BeanUtils.copyProperties(realAuth, userRealAuthNew);
        userRealAuthNew.setStatus(ReviewStatus.ING.getCode());
		if (Objects.isNull(userRealAuth)) {
			userRealAuthNew.setCreateTime(LocalDateTime.now());
		} else {
			userRealAuthNew.setId(userRealAuth.getId());
		}
		userRealAuthNew.setUpdateTime(LocalDateTime.now());
        this.saveOrUpdate(userRealAuthNew);
        return Result.createSimpleSuccess(TipConstant.SUBMIT_SUCCESS_REVIEWING);
    }

	/**
	 * 实名认证
	 *
	 * @author Tyd
	 * @date 2020-11-02 14:31
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result<String> updateIdCardAuth(UserIdCardAuthDTO realAuth, int status) {
		LocalDateTime now = LocalDateTime.now();
		UserRealAuth userRealAuth = getUserRealAuth(realAuth.getUserId());
		if (userRealAuth == null) {
			userRealAuth = new UserRealAuth();
			userRealAuth.setUserId(realAuth.getUserId());
		}
		userRealAuth.setType(0);
		userRealAuth.setCardNo(realAuth.getCardNo());
		userRealAuth.setRealName(realAuth.getRealName());
		userRealAuth.setCreateTime(now);
		userRealAuth.setUpdateTime(now);
		userRealAuth.setUserId(realAuth.getUserId());
		userRealAuth.setStatus(status);
		userRealAuth.setReviewTime(now);
		userRealAuth.setFrontUrl(realAuth.getFrontUrl());
		saveOrUpdate(userRealAuth);
		if(status == 1){
			return Result.success(TipConstant.AUTH_SUCCESS);
		}
		return Result.error(TipConstant.UNDER_REVIEW);
	}

    /**
     * 实名认证信息
     *
     * @author Tyd
     * @date 2020-11-02 14:42
     */
    @Override
    public Result<RealAuthVO> getUserRealAuthInfo(Long userId) {
        RealAuthVO realAuthVO = new RealAuthVO();
        UserRealAuth userRealAuth = getUserRealAuth(userId);
        if (Objects.nonNull(userRealAuth)) {
            BeanUtils.copyProperties(userRealAuth, realAuthVO);
        } else {
            realAuthVO.setStatus(-1);
        }
        return Result.createSuccessData(realAuthVO);
    }

    /**
     * 实名认证
     *
     * @author Tyd
     * @date 2020-11-02 14:31
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result realAuthBindBankCard(RealAuthBindBankCard realAuthBindBankCard) {

        RealAuthDTO realAuth = realAuthBindBankCard.getRealAuthDTO();

        BankCardDTO userBankCard = realAuthBindBankCard.getUserBankCard();

        UserRealAuth userRealAuth = getUserRealAuth(realAuth.getUserId());
        if (Objects.nonNull(userRealAuth)) {
            if (ReviewStatus.ING.getCode().equals(userRealAuth.getStatus())) {
                return Result.createFail(TipConstant.REVIEWING_NO_SUBMIT);
            }
            if (ReviewStatus.SUCCESS.getCode().equals(userRealAuth.getStatus())) {
                return Result.createFail(TipConstant.REVIEW_SUCCESS_NO_SUBMIT);
            }
        }
        if (StringUtils.isBlank(realAuth.getContactNumber())) {
            return Result.createFail(TipConstant.MOBILE_EMPTY);
        }
        if (StringUtils.isBlank(realAuth.getRealName())) {
            return Result.createFail(TipConstant.NAME_EMPTY);
        }
        if (Objects.isNull(realAuth.getType())) {
            return Result.createFail(TipConstant.CERTIFICATE_TYPE_NO_EMPTY);
        }
        if (StringUtils.isBlank(realAuth.getCardNo())) {
            return Result.createFail(TipConstant.ID_NUMBER_NO_EMPTY);
        }
        if (StringUtils.isBlank(realAuth.getFrontUrl())) {
            return Result.createFail(TipConstant.FRONT_PHOTO_NO_EMPTY);
        }
        if (StringUtils.isBlank(realAuth.getBehindUrl())) {
            return Result.createFail(TipConstant.BACK_PHOTO_NO_EMPTY);
        }
        if (StringUtils.isBlank(userBankCard.getBankName())) {
            return Result.createFail(TipConstant.BANK_NAME_NO_EMPTY);
        }
        if (StringUtils.isBlank(userBankCard.getAccount())) {
            return Result.createFail(TipConstant.BANK_ACCOUNT_NAME_NO_EMPTY);
        }
        if (StringUtils.isBlank(userBankCard.getCardNo())) {
            return Result.createFail(TipConstant.BANK_ACCOUNT_NO_EMPTY);
        }
        if (StringUtils.isBlank(userBankCard.getBankBranchName())) {
            return Result.createFail(TipConstant.BANK_BRANCH_NAME_NO_EMPTY);
        }
        if (StringUtils.isBlank(userBankCard.getBankUrl())) {
            return Result.createFail(TipConstant.BANK_URL_NO_EMPTY);
        }
		LocalDateTime now = LocalDateTime.now();
        if (Objects.isNull(userRealAuth)) {
            userRealAuth = new UserRealAuth();
        }
        userRealAuth.setContactNumber(realAuth.getContactNumber());
        userRealAuth.setCardNo(realAuth.getCardNo());
        userRealAuth.setBehindUrl(realAuth.getBehindUrl());
        userRealAuth.setFrontUrl(realAuth.getFrontUrl());
        userRealAuth.setRealName(realAuth.getRealName());
        userRealAuth.setType(realAuth.getType());
        userRealAuth.setUserId(realAuth.getUserId());
        userRealAuth.setStatus(ReviewStatus.ING.getCode());
        userRealAuth.setCreateTime(now);
        userRealAuth.setUpdateTime(now);
        this.saveOrUpdate(userRealAuth);

        UserBankCard bankCard = userBankCardService.getBankCard(userBankCard.getUserId());
        if (Objects.isNull(bankCard)) {
            bankCard = new UserBankCard();
        }
        bankCard.setUserId(userBankCard.getUserId());
        bankCard.setCardNo(userBankCard.getCardNo());
        bankCard.setBankUrl(userBankCard.getBankUrl());
        bankCard.setBankName(userBankCard.getBankName());
        bankCard.setBankBranchName(userBankCard.getBankBranchName());
        bankCard.setAccount(userBankCard.getAccount());
        bankCard.setStatus(ReviewStatus.ING.getCode());
        bankCard.setSort(1);
        bankCard.setCreateTime(now);
        bankCard.setUpdateTime(now);
        userBankCardService.saveOrUpdate(bankCard);

        return Result.createSimpleSuccess(TipConstant.SUBMIT_SUCCESS_REVIEWING);
    }

	@Override
	public boolean deleteUserRealAuth(Long userId) {
		return this.remove(Wrappers.<UserRealAuth>lambdaQuery().eq(UserRealAuth::getUserId, userId));
	}
}
