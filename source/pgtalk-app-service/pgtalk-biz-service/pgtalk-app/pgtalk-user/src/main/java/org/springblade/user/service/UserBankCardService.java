package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.user.entity.UserBankCard;

import java.util.List;

/**
 * <p>
 * 银行卡 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface UserBankCardService extends IService<UserBankCard> {

    /**
     * 银行卡列表
     *
     * @param userId
     * @return
     */
    Result<List<UserBankCard>> getCardList(long userId);

    UserBankCard getBankCard(long userId, Integer sort);

    /**
     * 绑定银行卡
     *
     * @param userBankCard
     * @return
     */
    Result bandingCard(UserBankCard userBankCard);

    Result<List<UserBankCard>> getBankCardList(long userId);

    List<UserBankCard> getUserBankCardList(long userId);

    /**
     * 获取用户银行卡信息
     *
     * @param userId
     * @param cardNo
     * @return
     */
    UserBankCard getBankCard(long userId, String cardNo);

    /**
     * 获取用户银行卡信息
     *
     * @param userId
     * @return
     */
    UserBankCard getBankCard(long userId);

    Result removeBank(long userId, Long id);

    Result setDefaultBankCard(long userId, Long id);

	boolean deleteUserBankCard(Long userId);
}
