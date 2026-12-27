package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.enums.WithdrawType;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.live.entity.LiveWithdraw;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.LiveCurrencyType;
import org.springblade.im.live.enums.LivePayType;
import org.springblade.im.live.enums.LiveWithdrawStatus;
import org.springblade.im.live.vo.LiveWithdrawListVO;
import org.springblade.im.mapper.LiveWithdrawMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.live.model.dto.LiveWithdrawDTO;
import org.springblade.live.model.dto.LiveWithdrawSearchDTO;
import org.springblade.live.service.*;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 直播提现 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-19
 */
@Service
public class LiveWithdrawServiceImpl extends ServiceImpl<LiveWithdrawMapper, LiveWithdraw> implements LiveWithdrawService {

    @Autowired
    private LiveUserService liveUserService;

    @Autowired
    private IAppUserClient userClient;

    @Autowired
    private IFinanceClient financeClient;

    @Autowired
    private LiveConsumptionRecordService liveConsumptionRecordService;


    @Autowired
    private VoiceChatUserService voiceChatUserService;

    @Autowired
    private VoiceChatRecordService voiceChatRecordService;

    private boolean isEnableWithdrawToPGP(WithdrawType withdrawType) {
        String key = "";
        if (withdrawType == WithdrawType.LIVE) {
            key = SysConfigEnum.是否启用直播提现转到PGP.getCode();
        } else if (withdrawType == WithdrawType.VOICE) {
            key = SysConfigEnum.是否启用声聊提现转到PGP.getCode();
        }
        String value = ParamCache.getValue(key);
        if (StringUtils.isBlank(value)) {
            return false;
        }
        return Boolean.parseBoolean(value);
    }

    @Override
	@GlobalTransactional
	public Result withdraw(ImUser user, LiveWithdrawDTO dto) {
		Long userId = user.getId();
		BigDecimal userHandleFee = null;
		WithdrawType withdrawType = WithdrawType.getEnumByCode(dto.getWithdrawType());
		if (withdrawType == WithdrawType.LIVE) {
			LiveUser liveUser = liveUserService.getAnchorUser(userId);
			if (Objects.isNull(liveUser)) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			if (liveUser.getAgentId() != null && liveUser.getAgentId() > 0) {
				return Result.createFail(TipConstant.NOT_OPEN);
			}
			userHandleFee = liveUser.getHandlingFee();
		} else if (withdrawType == WithdrawType.VOICE) {
			VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(userId);
			if (Objects.isNull(voiceChatUser)) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			if (voiceChatUser.getAgentId() != null && voiceChatUser.getAgentId() > 0) {
				return Result.createFail(TipConstant.NOT_OPEN);
			}
			userHandleFee = voiceChatUser.getPlatformCommission();
		}
		boolean flag = LivePayType.转到PGP.getCode() == dto.getPayType();
		if (flag && !isEnableWithdrawToPGP(withdrawType)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		BigDecimal amount = MoneyFormatUtils.moneyFormatToBigDecimal(dto.getAmount(), 0, BigDecimal.ROUND_DOWN);
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		String payPwd = dto.getPayPwd();
		if (StringUtils.isBlank(payPwd)) {
			return Result.createFail(TipConstant.PAY_PWD_INCORRECT);
		}
		R validatePayPwd = userClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		if (withdrawType == WithdrawType.LIVE) {
			if (!financeClient.validateBalance(userId, amount, WalletAccountEnum.直播账户).getData()) {
				return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
			}
		} else if (withdrawType == WithdrawType.VOICE) {
			if (!financeClient.validateBalance(userId, amount, WalletAccountEnum.声聊账户).getData()) {
				return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
			}
		}

		BigDecimal handlingFee = BigDecimal.ZERO;

		if (Objects.nonNull(userHandleFee)) {
			// 手续费 比例
			BigDecimal scale = MoneyFormatUtils.div(userHandleFee, new BigDecimal("100"), MoneyFormatUtils.CURRENCY_PRECISION);
			handlingFee = MoneyFormatUtils.mul(amount, scale, 2, BigDecimal.ROUND_HALF_UP);
		}

		BigDecimal realAmount;
		if (flag) {
			realAmount = MoneyFormatUtils.sub(amount, handlingFee, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_HALF_UP);
		} else {
			realAmount = MoneyFormatUtils.sub(amount, handlingFee, 0, BigDecimal.ROUND_HALF_UP);
		}
		Long historyId;
		if (flag) {
			// 直接到账
			boolean isBusiness = false;
			Business business = PGTalkUserCache.getBusiness(user.getId());
			if (Func.isNotEmpty(business)) {
				isBusiness = true;
			}
			// 支出流水
			historyId = withdrawToPGP(userId, withdrawType, amount, realAmount, isBusiness);
		} else {
			// 提到银行卡
			historyId = withdrawToBank(userId, withdrawType, amount);
		}
		LocalDateTime now = LocalDateTime.now();
		LiveWithdraw withdraw = new LiveWithdraw();
		withdraw.setUserId(userId);
		withdraw.setAmount(amount);
		withdraw.setRealAmount(realAmount);
		withdraw.setPayType(dto.getPayType());
		withdraw.setCreateTime(now);
		withdraw.setUpdateTime(now);
		withdraw.setWithdrawType(dto.getWithdrawType());
		withdraw.setAssociateId(historyId.toString());
		withdraw.setCurrencyType(0);
		if (flag) {
			withdraw.setHandlingFee(handlingFee);
			withdraw.setStatus(LiveWithdrawStatus.成功.getCode());
			withdraw.setCompleteTime(now);
			withdraw.setRemark(String.format("%s提現: %s, 實際到賬：%s",withdrawType.name, amount, realAmount));

		} else {
			withdraw.setHandlingFee(MoneyFormatUtils.sub(amount, realAmount, MoneyFormatUtils.DEF_DIV_SCALE));
			withdraw.setExtendData(Func.toJson(dto.getExtendData()));
			withdraw.setStatus(LiveWithdrawStatus.待审核.getCode());
		}
		this.save(withdraw);
		return Result.createSimpleSuccess(TipConstant.WITHDRAW_SUCCESS);
	}

    /**
     * 提现到PGP
     * @param userId
     * @param withdrawType
     * @param amount
     */
    private Long withdrawToPGP(Long userId, WithdrawType withdrawType, BigDecimal amount, BigDecimal realAmount, boolean isBusiness) {
		R<Long> liveWithdrawTransaction = financeClient.liveWithdrawTransaction(userId, "", withdrawType, amount, realAmount, realAmount, isBusiness);
		if (!liveWithdrawTransaction.isSuccess()) {
			throw new ServiceException(liveWithdrawTransaction.getMsg());
		}
		return liveWithdrawTransaction.getData();
	}

	/**
	 * 提现到银行卡
	 * @param userId
	 * @param withdrawType
	 * @param amount
	 */
	private Long withdrawToBank(Long userId, WithdrawType withdrawType, BigDecimal amount) {
		String content = String.format("%s提現: %s", withdrawType.name, amount);
		Integer walletType, moneyType;
		if (withdrawType.value == WithdrawType.VOICE.value) {
			walletType = WalletAccountEnum.声聊账户.getCode();
			moneyType = MoneyTypeEnum.声聊提現到銀行卡.getCode();
		} else {
			walletType = WalletAccountEnum.直播账户.getCode();
			moneyType = MoneyTypeEnum.直播提現到銀行卡.getCode();
		}
		R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, amount, content, "", -1, walletType, moneyType);
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		return singleTransaction.getData();
	}

    /**
     * 统计提现
     *
     * @param anchorId
     * @return
     */
    private BigDecimal statisticsWithdraw(Long anchorId,Integer withdrawType,Integer currencyType) {
        Map<String, Object> map = this.getMap(Wrappers.<LiveWithdraw>query()
                .select("IFNULL(sum(amount),0) as total ").lambda()
                .eq(LiveWithdraw::getUserId, anchorId)
                .eq(LiveWithdraw::getWithdrawType,withdrawType)
				.eq(LiveWithdraw::getCurrencyType,currencyType)
                .and(item -> item.eq(LiveWithdraw::getStatus, LiveWithdrawStatus.待审核.getCode()).or().eq(LiveWithdraw::getStatus, LiveWithdrawStatus.成功.getCode())
                ));
        return new BigDecimal(map.get("total").toString());
    }

    @Override
    public Result liveIncome(Long userId, Integer withdrawType, Integer currencyType) {
        Map<String, Object> result = Maps.newHashMap();
        BigDecimal balance = BigDecimal.ZERO;
        BigDecimal totalIncome = BigDecimal.ZERO;
		BigDecimal money = BigDecimal.ZERO;
		boolean isEnableWithdrawToPGP = true;
        if (withdrawType == WithdrawType.LIVE.value) {
			LiveUser anchorUser = liveUserService.getAnchorUser(userId);
			if (Objects.nonNull(anchorUser.getAgentId()) && anchorUser.getAgentId() > 0) {
				isEnableWithdrawToPGP = false;
			}
			if (currencyType == LiveCurrencyType.PGP.getCode()) {
				balance = financeClient.getBalance(userId, WalletAccountEnum.直播账户).getData();
			} else if (currencyType == LiveCurrencyType.钻石.getCode()) {
				balance = financeClient.getBalance(userId, WalletAccountEnum.直播钻石账户).getData();
			}
            totalIncome = liveConsumptionRecordService.statisticsTotalIncome(userId, null, null,currencyType);
			money = financeClient.sumWalletHistory(userId, MoneyTypeEnum.代理商直播钻石提现支出.getCode()).getData();
		} else if (withdrawType == WithdrawType.VOICE.value) {
			VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(userId);
			if (Objects.nonNull(voiceChatUser.getAgentId()) && voiceChatUser.getAgentId() > 0) {
				isEnableWithdrawToPGP = false;
			}
			balance = financeClient.getBalance(userId, WalletAccountEnum.声聊账户).getData();
			totalIncome = voiceChatRecordService.statisticsTotalIncome(userId);
			money = financeClient.sumWalletHistory(userId, MoneyTypeEnum.代理商声聊钻石提现支出.getCode()).getData();
		}
		int showPGP = 1;
		if (currencyType == LiveCurrencyType.PGP.getCode() && withdrawType == WithdrawType.LIVE.value) {
			showPGP = Func.toInt(ParamCache.getValue(ParamConstant.SHOW_LIVE_INCOME_DETAIL_WITH_PGP), 1);
		}
		BigDecimal withdraw = statisticsWithdraw(userId,withdrawType,currencyType);
		result.put("isEnableWithdrawToPGP", isEnableWithdrawToPGP && isEnableWithdrawToPGP(WithdrawType.getEnumByCode(withdrawType)));
		result.put("showPGP", showPGP);
		result.put("balance", MoneyFormatUtils.toString(balance));
        result.put("totalIncome", MoneyFormatUtils.toString(totalIncome));
        result.put("withdraw", MoneyFormatUtils.toString(withdraw.add(money)));
        return Result.createSuccessData(result);
    }

    @Override
    public Result<PgPage<LiveWithdrawListVO>> getLiveWithdrawList(Long userId, LiveWithdrawSearchDTO dto) {
        IPage<LiveWithdrawListVO> iPage = new Page<>(dto.getPageNo(), dto.getPageSize());
        List<LiveWithdrawListVO> list = baseMapper.getLiveWithdrawList(iPage, userId, dto.getPayType(),dto.getWithdrawType());
        iPage.setRecords(list);
        return Result.createSuccessData(PgPage.of(iPage));
    }

}
