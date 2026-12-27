package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.finance.service.WalletService;
import org.springblade.finance.service.WithdrawService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.OrderDTO;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.entity.Withdraw;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.enums.WithdrawPayType;
import org.springblade.im.finance.enums.WithdrawStatus;
import org.springblade.im.mapper.WithdrawMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * <p>
 * 提现记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class WithdrawServiceImpl extends ServiceImpl<WithdrawMapper, Withdraw> implements WithdrawService {

    @Autowired
    private IAppUserClient userService;
    @Autowired
    private WalletService walletService;
    @Autowired
    private WalletHistoryService walletHistoryService;

    @Override
    public Result<PgPage<Withdraw>> getWithdrawList(long userId, int payType, int pageNo) {
        IPage<Withdraw> iPage = this.page(new Page<>(pageNo, 10),
                Wrappers.<Withdraw>lambdaQuery()
                        .eq(Withdraw::getUserId, userId)
                        .eq(Withdraw::getPayType, payType)
                        .orderByDesc(Withdraw::getCreateTime));
        return Result.createSuccessData(PgPage.of(iPage));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "WithdrawLock:", param = "#dto.userId")
    public Result withdraw(OrderDTO dto) {
        Long userId = dto.getUserId();
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		boolean flag = WithdrawPayType.转到PGP.getCode() == dto.getPayType();
		if (flag && isEnableMerchantToPGP()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		Business business = PGTalkUserCache.getBusiness(user.getId());
		if (Func.isEmpty(business)) {
			return Result.createFail(TipConstant.NOT_BUSINESS);
		}
		BigDecimal amount =  MoneyFormatUtils.moneyFormatToBigDecimal(dto.getAmount(), MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		R validatePayPwd = userService.validatePayPwd(userId, dto.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		BigDecimal balance = walletService.getBalance(userId, WalletAccountEnum.商家账户);
		if (balance.compareTo(amount) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}

		walletService.updateWallet(userId, amount, -1, WalletAccountEnum.商家账户);

		if (flag) {
			// 直接到账
			walletService.updateWallet(userId, amount, 1,WalletAccountEnum.普通账户);
			// 支出流水
			withdrawToPGP(userId, amount);
		}
		WalletHistory history = new WalletHistory();
		history.setDestId(userId);
		history.setUserId(userId);
		history.setDestType(1);
		history.setOccurTime(System.currentTimeMillis());
		history.setAmount(amount);
		history.setContent(String.format("商家结帐提現: %s", amount));
		history.setRemark(String.format("商家结帐提現: %s", amount));
		if (flag) {
			history.setMoneyDirect(1);
			history.setMoneyType(MoneyTypeEnum.商家提現到PGP賬戶.getCode());
			history.setWalletType(WalletAccountEnum.普通账户.getCode());
		} else {
			history.setMoneyDirect(-1);
			history.setMoneyType(MoneyTypeEnum.手动结账.getCode());
			history.setWalletType(WalletAccountEnum.商家账户.getCode());
		}
		walletHistoryService.save(history);

		Withdraw withdraw = new Withdraw();
		withdraw.setUserId(userId);
		withdraw.setDestId(history.getId().toString());
		withdraw.setAmount(amount);
		withdraw.setPayType(dto.getPayType());
		withdraw.setCreateTime(System.currentTimeMillis());
		withdraw.setUpdateTime(System.currentTimeMillis());
		withdraw.setWithdrawType(1);
		if (flag) {
			withdraw.setHandlingFee(BigDecimal.ZERO);
			withdraw.setStatus(WithdrawStatus.已完成.getCode());
			withdraw.setCompleteTime(System.currentTimeMillis());
			withdraw.setRemark(String.format("商家结帐提現: %s", amount));
		} else {
			BigDecimal handlingFee = BigDecimal.ZERO;
			if (Objects.nonNull(business.getHandlingFee())) {
				// 手续费 比例
				BigDecimal scale = MoneyFormatUtils.div(business.getHandlingFee(), new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
				handlingFee = MoneyFormatUtils.mul(amount, scale, 0, BigDecimal.ROUND_HALF_UP);
			}
			withdraw.setMoney(MoneyFormatUtils.sub(amount, handlingFee, 0, BigDecimal.ROUND_HALF_UP));
			withdraw.setHandlingFee(handlingFee);
			withdraw.setStatus(WithdrawStatus.待审核.getCode());
		}
		save(withdraw);
		return Result.createSimpleSuccess(TipConstant.WITHDRAW_SUCCESS);
	}

    private void withdrawToPGP(Long userId, BigDecimal amount) {
        WalletHistory history = new WalletHistory();
        history.setDestId(userId);
        history.setUserId(userId);
        history.setDestType(1);
        history.setOccurTime(System.currentTimeMillis());
        history.setAmount(amount);
        history.setContent(String.format("商家结帐提現到PGP: %s", amount));
        history.setRemark(String.format("商家结帐提現到PGP: %s", amount));
        history.setMoneyDirect(-1);
        history.setMoneyType(MoneyTypeEnum.商家提現到PGP賬戶支出.getCode());
        history.setWalletType(WalletAccountEnum.商家账户.getCode());
        walletHistoryService.save(history);
    }

    private boolean isEnableMerchantToPGP() {
        String value = ParamCache.getValue(SysConfigEnum.是否启用商家提现转到PGP.getCode());
        if (StringUtils.isBlank(value)) {
            return false;
        }
        return Boolean.parseBoolean(value);
    }
}
