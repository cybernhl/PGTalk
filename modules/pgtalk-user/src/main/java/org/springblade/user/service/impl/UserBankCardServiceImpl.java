package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.UserBankCardMapper;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.user.service.UserBankCardService;
import org.springblade.user.service.UserRealAuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 银行卡 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class UserBankCardServiceImpl extends ServiceImpl<UserBankCardMapper, UserBankCard> implements UserBankCardService {

    @Autowired
    private UserRealAuthService userRealAuthService;

    @Override
    public Result<List<UserBankCard>> getCardList(long userId) {
        List<UserBankCard> list = baseMapper.selectUserBankCard(userId);
        return Result.createSuccessData(list);
    }

    @Override
    public Result<List<UserBankCard>> getBankCardList(long userId) {
        List<UserBankCard> list = baseMapper.getBankCardList(userId);
        return Result.createSuccessData(list);
    }

    @Override
    public List<UserBankCard> getUserBankCardList(long userId) {
        return baseMapper.selectUserBankCard(userId);
    }

    @Override
    public UserBankCard getBankCard(long userId, String cardNo) {
        return this.lambdaQuery().eq(UserBankCard::getUserId, userId).eq(UserBankCard::getCardNo, cardNo).one();
    }

    @Override
    public UserBankCard getBankCard(long userId) {
        return this.lambdaQuery().eq(UserBankCard::getUserId, userId).one();
    }

    @Override
    public UserBankCard getBankCard(long userId, Integer sort) {
        return this.lambdaQuery().eq(UserBankCard::getUserId, userId).eq(UserBankCard::getSort,sort).one();
    }

    /**
     * 绑定银行卡
     *
     * @author Tyd
     * @date 2020-11-02 15:52
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result bandingCard(UserBankCard userBankCard) {
        UserRealAuth userRealAuth = userRealAuthService.getUserRealAuth(userBankCard.getUserId());
        if (Objects.isNull(userRealAuth) || !ReviewStatus.SUCCESS.getCode().equals(userRealAuth.getStatus())) {
            return Result.createFail(TipConstant.REAL_AUTH_NO_SUCCESS);
        }
        UserBankCard bankCard = getBankCard(userBankCard.getUserId(), userBankCard.getCardNo());
        if (Objects.nonNull(bankCard)) {
            if (Objects.isNull(userBankCard.getId())) {
                return Result.createFail(TipConstant.DO_NOT_BIND_THE_BANK_CARD_REPEATEDLY);
            } else if (!userBankCard.getId().equals(bankCard.getId())) {
                return Result.createFail(TipConstant.DO_NOT_BIND_THE_BANK_CARD_REPEATEDLY);
            }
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
        if (Objects.isNull(bankCard)) {
            bankCard = new UserBankCard();
        }
		LocalDateTime now = LocalDateTime.now();
		BeanUtils.copyProperties(userBankCard, bankCard);
		bankCard.setStatus(ReviewStatus.ING.getCode());
		bankCard.setSort(0);
		bankCard.setRemark("");
		bankCard.setCreateTime(now);
        bankCard.setUpdateTime(now);
        this.saveOrUpdate(bankCard);
        return Result.createSimpleSuccess(TipConstant.SUBMIT_SUCCESS_REVIEWING);
    }

    @Override
    public Result removeBank(long userId, Long id) {
        List<UserBankCard> list = baseMapper.selectUserBankCard(userId);
        if (list.size() == 1) {
            return Result.createFail(TipConstant.CAN_T_DELETE);
        }
        UserBankCard bankCard = getById(id);
        if (Objects.isNull(bankCard) || userId != bankCard.getUserId()) {
            return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
        }
        this.removeById(id);
        return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
    }

    @Override
    public Result setDefaultBankCard(long userId, Long id) {
        UserBankCard bankCard = getById(id);
        if (Objects.isNull(bankCard) || userId != bankCard.getUserId()) {
            return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
        }
        UserBankCard card = getBankCard(userId, 1);
        if (Objects.nonNull(card)) {
            card.setSort(0);
            this.updateById(card);
        }
        bankCard.setSort(1);
        this.updateById(bankCard);
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

	@Override
	public boolean deleteUserBankCard(Long userId) {
		return this.remove(Wrappers.<UserBankCard>lambdaQuery().eq(UserBankCard::getUserId, userId));
	}
}
