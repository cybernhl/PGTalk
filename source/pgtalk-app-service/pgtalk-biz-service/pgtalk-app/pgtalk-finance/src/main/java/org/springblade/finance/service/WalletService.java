package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.finance.enums.WalletAccountEnum;

import java.math.BigDecimal;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface WalletService extends IService<Wallet> {


    int updateWallet(long userId, BigDecimal amount, int moneyDirect, WalletAccountEnum type);

    /**
     * 资金详情
     *
     * @param userId
     * @return
     */
    Result walletDetail(long userId);

    /**
     * 获取余额
     *
     * @param userId
     * @return
     */
    BigDecimal getBalance(long userId);

    BigDecimal getBalance(long userId, WalletAccountEnum type);

    /**
     * 资金是否充足
     *
     * @param userId
     * @param amount
     * @return
     */
    boolean validateBalance(long userId, BigDecimal amount);

    /**
     * 资金是否充足
     *
     * @param userId
     * @param amount
     * @param type
     * @return
     */
    boolean validateBalance(long userId, BigDecimal amount, WalletAccountEnum type);

	/**
	 * 获取钱包
	 * @param userId 用户 Id
	 * @return
	 */
	Wallet getWallet(Long userId);

    void cleanBalance(Long userId);
}
