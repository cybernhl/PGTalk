package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.finance.service.WalletService;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.mapper.WalletMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Slf4j
@Service
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements WalletService {

    @Autowired
    private WalletHistoryService walletHistoryService;

	@Autowired
	private RedisLockClient redisLockClient;

    /**
     * 返回余额
     *
     * @param userId
     * @return
     */
    @Override
    public BigDecimal getBalance(long userId) {
        return getBalance(userId, WalletAccountEnum.普通账户);
    }

    /**
     * 返回余额
     *
     * @param userId
     * @return
     */
    @Override
    public BigDecimal getBalance(long userId, WalletAccountEnum type) {
        Wallet wallet = this.lambdaQuery().eq(Wallet::getUserId, userId).one();
        if (wallet != null) {
            switch (type) {
                case 普通账户:
                    return wallet.getMoney();
                case 商家账户:
                    return wallet.getMerchantMoney();
                case 直播账户:
                    return wallet.getLiveMoney();
                case 声聊账户:
                    return wallet.getVoiceDiamond();
				case 钻石账户:
					return wallet.getDiamond();
				case 直播钻石账户:
					return wallet.getLiveDiamond();
				case PT账户:
					return wallet.getPtMoney();
            }
        } else {
            wallet = new Wallet();
            wallet.setMoney(new BigDecimal("0.00"));
            wallet.setMerchantMoney(new BigDecimal("0.00"));
            wallet.setLiveMoney(new BigDecimal("0.00"));
            wallet.setVoiceDiamond(new BigDecimal("0.00"));
            wallet.setStatus(1);
            wallet.setUserId(userId);
            save(wallet);
        }
        return new BigDecimal("0.00");
    }

    /**
     * 更新主播账号钱包
     *
     * @param userId
     * @param amount
     * @param moneyDirect
     * @return
     */
	@Override
	public int updateWallet(long userId, BigDecimal amount, int moneyDirect, WalletAccountEnum type) {
		String lockName = "WalletTransactionLock:" + userId;
		long waitTime = RedisLockDefaultConstant.WAIT_TIME;
		long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
		TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
		LockType lockType = LockType.FAIR;
		int rows = 0;
		try {
			boolean tryLock = redisLockClient.tryLock(lockName, lockType, waitTime, leaseTime, timeUnit);
			if (tryLock) {
				LambdaUpdateWrapper<Wallet> updateWrapper = Wrappers.<Wallet>lambdaUpdate().eq(Wallet::getUserId, userId);
				switch (type) {
					case 普通账户:
						updateWrapper.setSql(moneyDirect == 1, "money= money + " + amount)
							.setSql(moneyDirect == -1, "money= money - " + amount);
						break;
					case 商家账户:
						updateWrapper.setSql(moneyDirect == 1, "merchant_money= merchant_money + " + amount)
							.setSql(moneyDirect == -1, "merchant_money= merchant_money - " + amount);
						break;
					case 直播账户:
						updateWrapper.setSql(moneyDirect == 1, "live_money= live_money + " + amount)
							.setSql(moneyDirect == -1, "live_money= live_money - " + amount);
						break;
					case 钻石账户:
						updateWrapper.setSql(moneyDirect == 1, "diamond = diamond + " + amount)
							.setSql(moneyDirect == -1, "diamond = diamond - " + amount);
						break;
					case 直播钻石账户:
						updateWrapper.setSql(moneyDirect == 1, "live_diamond = live_diamond + " + amount)
							.setSql(moneyDirect == -1, "live_diamond = live_diamond - " + amount);
						break;
					case 声聊账户:
						updateWrapper.setSql(moneyDirect == 1, "voice_diamond = voice_diamond + " + amount)
							.setSql(moneyDirect == -1, "voice_diamond = voice_diamond - " + amount);
						break;
					case PT账户:
						updateWrapper.setSql(moneyDirect == 1, "pt_money = pt_money + " + amount)
							.setSql(moneyDirect == -1, "pt_money = pt_money - " + amount);
						break;
				}
				boolean update = update(updateWrapper);
				if (update) {
					rows = 1;
				} else {
					log.error("用户：{}, {}资金更新失败", userId, type.getValue());
				}
			} else {
				log.error("用户：{}, {}获取锁超时", userId, type.getValue());
			}
		} catch (InterruptedException e) {
			log.error("用户：{}, {}资金更新失败，錯誤：{}", userId, type.getValue(), e.getMessage());
			throw Exceptions.unchecked(e);
		} finally {
			log.info("用户：{}, {}资金更新完成,釋放鎖", userId, type.getValue());
			redisLockClient.unLock(lockName, lockType);
		}
		return rows;
	}

    /**
     * 资金详情
     *
     * @param userId
     * @return
     */
    @Override
    public Result walletDetail(long userId) {
    	Wallet wallet  = getWallet(userId);
        BigDecimal balance = wallet.getMoney();
        BigDecimal ptMoney = wallet.getPtMoney();
        BigDecimal diamond = wallet.getDiamond();
        BigDecimal redPacket = walletHistoryService.sumWalletHistory(userId, MoneyTypeEnum.SHB.getCode());
        BigDecimal transfer = walletHistoryService.sumWalletHistory(userId, MoneyTypeEnum.SZZ.getCode());
        Map<String, String> result = new HashMap<>();
        result.put("balance", MoneyFormatUtils.toString(balance));
        result.put("redPacket", MoneyFormatUtils.toString(redPacket));
        result.put("transfer", MoneyFormatUtils.toString(transfer));
        result.put("ptMoney",MoneyFormatUtils.toString(ptMoney));
        result.put("diamond",MoneyFormatUtils.toString(diamond));
        return Result.createSuccessData(result);
    }

    /**
     * 判断余额是否充足
     *
     * @param userId
     * @param amount
     * @return
     */
    @Override
    public boolean validateBalance(long userId, BigDecimal amount) {
        return validateBalance(userId, amount, WalletAccountEnum.普通账户);
    }

    /**
     * 判断余额是否充足
     *
     * @param userId
     * @param amount
     * @return
     */
    @Override
    public boolean validateBalance(long userId, BigDecimal amount, WalletAccountEnum type) {
        if (getBalance(userId, type).compareTo(amount) >= 0) {
            return true;
        }
        return false;
    }

    @Override
    public Wallet getWallet (Long userId) {
    	Wallet wallet = new Wallet();
    	wallet.setUserId(userId);
		wallet = getOne(new QueryWrapper<>(wallet));
		if (wallet == null) {
			wallet = new Wallet();
			wallet.setMoney(new BigDecimal("0.00"));
			wallet.setMerchantMoney(new BigDecimal("0.00"));
			wallet.setLiveMoney(new BigDecimal("0.00"));
			wallet.setVoiceDiamond(new BigDecimal("0.00"));
			wallet.setDiamond(BigDecimal.ZERO);
			wallet.setPtMoney(BigDecimal.ZERO);
			wallet.setLiveDiamond(BigDecimal.ZERO);
			wallet.setStatus(1);
			wallet.setUserId(userId);
			save(wallet);
		}
		return wallet;
	}

	@Override
	public void cleanBalance(Long userId) {
		Wallet wallet = getWallet(userId);
		List<WalletHistory> list = new ArrayList<>();
		if (wallet.getMoney().compareTo(BigDecimal.ZERO) > 0) {
			list.add(buildWalletHistory(userId, wallet.getMoney(), WalletAccountEnum.普通账户));
		}
		if (wallet.getMerchantMoney().compareTo(BigDecimal.ZERO) > 0) {
			list.add(buildWalletHistory(userId, wallet.getMerchantMoney(), WalletAccountEnum.商家账户));
		}
		if (wallet.getDiamond().compareTo(BigDecimal.ZERO) > 0) {
			list.add(buildWalletHistory(userId, wallet.getDiamond(),WalletAccountEnum.钻石账户));
		}
		if (wallet.getPtMoney().compareTo(BigDecimal.ZERO) > 0) {
			list.add(buildWalletHistory(userId, wallet.getPtMoney(), WalletAccountEnum.PT账户));
		}
		if (wallet.getLiveDiamond().compareTo(BigDecimal.ZERO) > 0) {
			list.add(buildWalletHistory(userId, wallet.getLiveDiamond(), WalletAccountEnum.直播钻石账户));
		}
		if (wallet.getVoiceDiamond().compareTo(BigDecimal.ZERO) > 0) {
			list.add(buildWalletHistory(userId, wallet.getVoiceDiamond(), WalletAccountEnum.声聊账户));
		}
		if (list.size() > 0) {
			wallet.setMoney(BigDecimal.ZERO);
			wallet.setMerchantMoney(BigDecimal.ZERO);
			wallet.setDiamond(BigDecimal.ZERO);
			wallet.setLiveDiamond(BigDecimal.ZERO);
			wallet.setVoiceDiamond(BigDecimal.ZERO);
			wallet.setPtMoney(BigDecimal.ZERO);
			this.updateById(wallet);
			walletHistoryService.saveBatch(list);
		}
	}

	private WalletHistory buildWalletHistory(Long userId, BigDecimal money, WalletAccountEnum account) {
		WalletHistory walletHis = new WalletHistory();
		walletHis.setAmount(money);
		walletHis.setDestId(userId);
		walletHis.setDestType(IMConstants.MSG_FROM_P2P);
		walletHis.setMoneyDirect(-1);
		walletHis.setMoneyType(MoneyTypeEnum.賬號註銷資金清零.getCode());
		walletHis.setOccurTime(System.currentTimeMillis());
		walletHis.setUserId(userId);
		walletHis.setWalletType(account.getCode());
		walletHis.setContent("賬號註銷,賬戶清零");
		walletHis.setRemark("賬號註銷,賬戶清零");
		return walletHis;
	}
}
