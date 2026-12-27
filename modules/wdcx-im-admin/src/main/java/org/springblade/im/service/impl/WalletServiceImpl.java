/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.constant.RedisLockDefaultConstant;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.utils.IPWhiteListUtil;
import org.springblade.core.launch.constant.AppConstant;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Exceptions;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.entity.Transform;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.vo.WalletVO;
import org.springblade.im.mapper.WalletMapper;
import org.springblade.im.model.dto.MoneyOperateDTO;
import org.springblade.im.model.dto.TransferDTO;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.ParamCache;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 *  服务实现类
 *
 * @author Tyd
 * @since 2020-03-18
 */
@Slf4j
@Service
@AllArgsConstructor
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements IWalletService {

	private IWalletHistoryService walletHistoryService;

	private IUserPayService userPayService;

	private IUserService userService;

	private ITransformService transformService;

	private Environment environment;

	private RedisLockClient redisLockClient;

	private IFinanceClient financeClient;

	@Override
	public IPage<WalletVO> selectWalletPage(IPage<WalletVO> page, WalletVO wallet) {
		return page.setRecords(baseMapper.selectWalletPage(page, wallet));
	}

	@Override
	public Wallet queryWalletByUserId(long userId) {
		return baseMapper.selectOne(new QueryWrapper<Wallet>().lambda().eq(Wallet::getUserId,userId));
	}

	@Override
	public BigDecimal getMoney(Long userId) {
		return getMoney(userId, WalletAccountEnum.普通账户);
	}

	@Override
	public void initMoney(Long userId) {
		Wallet wallet = new Wallet();
		wallet.setUserId(userId);
		wallet.setMoney(BigDecimal.ZERO);
		wallet.setFrozen(BigDecimal.ZERO);
		wallet.setMerchantMoney(BigDecimal.ZERO);
		wallet.setLiveMoney(BigDecimal.ZERO);
		wallet.setStatus(YesNoEnum.是.getCode());
		this.save(wallet);
	}

	@Override
	public BigDecimal getMoney(Long userId, WalletAccountEnum type) {
		Wallet wallet = Optional.ofNullable(baseMapper.selectOne(Wrappers.<Wallet>lambdaQuery().eq(Wallet::getUserId, userId))).orElse(null);
		if (Func.isEmpty(wallet)) {
			return BigDecimal.ZERO;
		}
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
			default:
				return BigDecimal.ZERO;
		}
	}

	/**
	 * 更新钱包
	 *
	 * @param userId
	 * @param amount
	 * @param moneyDirect
	 * @return
	 */
	@Override
	public boolean updateWallet(long userId, BigDecimal amount, int moneyDirect) {
		return updateWallet(userId, amount, moneyDirect, WalletAccountEnum.普通账户);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateWallet(long userId, BigDecimal amount, int moneyDirect, WalletAccountEnum type) {
		String lockName = "WalletTransactionLock:" + userId;
		long waitTime = RedisLockDefaultConstant.WAIT_TIME;
		long leaseTime = RedisLockDefaultConstant.LEASE_TIME;
		TimeUnit timeUnit = RedisLockDefaultConstant.TIMEUNIT;
		LockType lockType = LockType.FAIR;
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
				return update(updateWrapper);
			}
		} catch (InterruptedException e) {
			throw Exceptions.unchecked(e);
		} finally {
			redisLockClient.unLock(lockName, lockType);
		}
		return false;
	}

	@Override
	public WalletVO detail(Wallet wallet) {
		return baseMapper.walletDetail(wallet.getUserId());
	}

	@Override
	public List<Wallet> statisticsHoldingCurrencyUser() {
		return this.lambdaQuery().gt(Wallet::getMoney, BigDecimal.ZERO).list();
	}

	@Override
	public BigDecimal sumPlatformTotal() {
		Map<String, Object> map = this.getMap(Wrappers.<Wallet>query().select("IFNULL(sum(money),0) as total "));
		return new BigDecimal(map.get("total").toString());
	}

	@Override
	@GlobalTransactional
	@RedisLock(value = "MoneyOperateLock:", param = "#moneyOperateDTO.userId")
	public R moneyOperate(MoneyOperateDTO moneyOperateDTO) {

		Long userId = moneyOperateDTO.getUserId();

		BigDecimal amount = moneyOperateDTO.getAmount();

		Integer moneyDirect = moneyOperateDTO.getMoneyDirect();

		String ipAddress = moneyOperateDTO.getIpAddress();

		Integer walletAccountType = moneyOperateDTO.getWalletAccountType();

		String ipAddressList = ParamCache.getValue(ParamConstant.MONEY_OPERATE_IP_ADDRESS);

		log.debug("请求ip地址=={}", ipAddress);
		List<String> list = new ArrayList<>(Arrays.asList(environment.getActiveProfiles()));
		if (Func.isNotBlank(ipAddressList) && list.contains(AppConstant.PROD_CODE)) {
			if (! IPWhiteListUtil.checkLoginIP(ipAddress, ipAddressList)) {
				return R.fail("非法IP訪問");
			}
		}

		WalletAccountEnum walletAccountEnum = WalletAccountEnum.getEnumByCode(walletAccountType);
		if (Func.isEmpty(walletAccountEnum)) {
			return R.fail("賬戶類型不匹配");
		}

		if (IncomeAndExpenses.支出.getCode().equals(moneyDirect)) {
			BigDecimal money = getMoney(userId, walletAccountEnum);
			if (money.compareTo(amount) < 0) {
				return R.fail("餘額不足");
			}
		}
		Integer moneyType = moneyDirect == 1 ? MoneyTypeEnum.系统加点.getCode() : MoneyTypeEnum.系统扣点.getCode();
		if (walletAccountEnum == WalletAccountEnum.PT账户) {
			moneyType = moneyDirect == 1 ? MoneyTypeEnum.系统加PT.getCode() : MoneyTypeEnum.系统扣PT.getCode();
		}
		R<Long> transaction = financeClient.singleTransaction(userId, userId, amount, moneyOperateDTO.getRemark(), "", moneyDirect, walletAccountType, moneyType);
		if (!transaction.isSuccess()) {
			throw new ServiceException("后台加/扣点失败");
		}
		return R.status(true);
	}

	@Override
	@RedisLock(value = "UserTransferLock:", param = "#transferDTO.userId")
	@GlobalTransactional
	public R transfer(TransferDTO transferDTO) {

		Long userId = transferDTO.getUserId();

		Long destId = transferDTO.getDestId();

		BigDecimal amount = transferDTO.getAmount();

		String payPwd = transferDTO.getPayPwd();

		if (!userPayService.validatePayPwd(userId, payPwd)) {
			return R.fail("支付密码不正确");
		}

		ImUser user = userService.getById(destId);
		if (Func.isEmpty(user)) {
			return R.fail("转账用户不存在");
		}

		BigDecimal money = getMoney(userId);
		if (money.compareTo(amount) < 0) {
			return R.fail("余额不足");
		}

		Transform trans = new Transform();
		trans.setAmount(amount);
		trans.setDestId(destId);
		trans.setMsg("付款");
		trans.setSendTime(System.currentTimeMillis());
		trans.setStatus(2);
		trans.setUserId(user.getId());
		trans.setConfirmTime(System.currentTimeMillis());
		transformService.save(trans);

		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(destId);
		transactionDTO.setAmount(amount);
		transactionDTO.setContent(transferDTO.getRemark());
		transactionDTO.setRecordId(trans.getId().toString());
		transactionDTO.setFromMoneyDirect(IncomeAndExpenses.支出.getCode());
		transactionDTO.setFromMoneyType(MoneyTypeEnum.FZZ.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.SZZ.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.普通账户.getCode());
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		return R.success("成功");
	}

	@Override
	public Set<Long> countVoiceChatUserFunds(BigDecimal limit) {
		return this.lambdaQuery()
			.gt(Wallet::getVoiceDiamond, limit)
			.notExists("select user_id from im_voice_chat_user where agent_id > 0 and user_id = userId")
			.list().stream().map(Wallet::getUserId).collect(Collectors.toSet());
	}
}
