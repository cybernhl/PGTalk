package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.creditcard.feign.ICreditCardApiClient;
import org.springblade.finance.config.LinePayConfig;
import org.springblade.finance.config.TransferBankConfig;
import org.springblade.finance.enums.LinePayPaymentStatus;
import org.springblade.finance.model.dto.LinePaymentDTO;
import org.springblade.finance.model.dto.LinePaymentRequestDTO;
import org.springblade.finance.model.dto.LineRechargeBillDTO;
import org.springblade.finance.model.dto.LineRechargeDTO;
import org.springblade.finance.model.vo.ImLineRechargeRecordVo;
import org.springblade.finance.model.vo.LinePayResponseVO;
import org.springblade.finance.model.vo.ZxBarCodeVO;
import org.springblade.finance.sender.FanoutSender;
import org.springblade.finance.service.*;
import org.springblade.finance.utils.BarcodeUtil;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.finance.virtualaccount.PayConfig;
import org.springblade.finance.virtualaccount.factory.BankAccountMethodConfiguration;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.*;
import org.springblade.im.finance.enums.*;
import org.springblade.im.mapper.LineRechargeRecordMapper;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * <p>
 * 線下充值記錄表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Slf4j
@Service
public class LineRechargeRecordServiceImpl extends ServiceImpl<LineRechargeRecordMapper, LineRechargeRecord> implements LineRechargeRecordService {

	@Autowired
	private DtpExecutor asyncTaskExecutor;
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private BankAccountMethodConfiguration bankAccountMethodConfiguration;
    @Autowired
    private TransferBankService transferBankService;
	@Autowired
	private LinePayApiService linePayApiService;
	@Autowired
	private LinePayConfig linePayConfig;
	@Autowired
	private TransferBankConfig transferBankConfig;
	@Autowired
	private WalletHistoryService walletHistoryService;
	@Autowired
	private RechargeRecordService rechargeRecordService;
	@Autowired
	private WalletService walletService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private MohistService mohistService;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private ICreditCardApiClient creditCardApiClient;

    @Override
    public boolean receiveFlag() {
        return Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否打開匯款.getCode()), false);
    }

    @Override
    public ImLineRechargeRecordVo receiveInfo(ImLineRechargeRecordVo lineRechargeRecordVo) {
        //查询配置线下信息
        ExtendData extendData = new ExtendData();
        extendData.setPayee(ParamCache.getValue(SysConfigEnum.线下收款人户名.getCode()));
        extendData.setBankName(ParamCache.getValue(SysConfigEnum.线下收款银行.getCode()));
        extendData.setBankBranch(ParamCache.getValue(SysConfigEnum.线下收款银行支行.getCode()));
        String account = ParamCache.getValue(SysConfigEnum.线下收款卡号.getCode());
        extendData.setAccount(account);
        lineRechargeRecordVo.setFlowNo(account);
        lineRechargeRecordVo.setReceiveData(extendData);
        return lineRechargeRecordVo;
    }

    /**
     * 待付款订单列表
     *
     * @param userId
     * @return
     */
	@Override
    public Long getUnpaidRechargeRecordId(Long userId, String remittanceType) {
        return this.lambdaQuery()
			.eq(LineRechargeRecord::getStatus, 0)
			.eq(LineRechargeRecord::getUserId, userId)
			.isNull(BankAccountType.ZXBC.getCode().equals(remittanceType), LineRechargeRecord::getBill)
			.eq(BankAccountType.ZXBC.getCode().equals(remittanceType), LineRechargeRecord::getRemittanceType, BankAccountType.ZXBC.getCode())
			.ne(!BankAccountType.ZXBC.getCode().equals(remittanceType), LineRechargeRecord::getRemittanceType, BankAccountType.ZXBC.getCode())
			.orderByDesc(LineRechargeRecord::getCreateTime)
			.last("Limit 1").oneOpt().map(LineRechargeRecord::getId).orElse(0L);
    }

    /**
     * 保存數據
     *
     * @param lineRechargeDTO
     * @param loginUserId
     * @return
     */
    @Override
    public Result saveLineRechargeRecord(LineRechargeDTO lineRechargeDTO, Long loginUserId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        if (!Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否打開匯款.getCode()), false)) {
            return Result.createFail(TipConstant.NOT_OPEN);
        }
        TransferBank bank = transferBankService.getById(lineRechargeDTO.getBankId());
        if (Objects.isNull(bank)) {
            return Result.createFail(TipConstant.CONFIGURATION_ERROR);
        }
        // 是否已经实名认证
        if (IsEnable.isEnable(bank.getRealAuth())) {
			R<UserRealAuth> userRealAuthR = appUserClient.getUserRealAuth(user.getId());
			UserRealAuth userRealAuth = userRealAuthR.getData();
			if (!userRealAuthR.isSuccess() || !ReviewStatus.SUCCESS.getCode().equals(userRealAuth.getStatus())) {
                return Result.createFail(TipConstant.REAL_AUTH_NO_SUCCESS);
            }
        }
        if (StringUtils.isAllBlank(user.getMail(), user.getPhoneCode())) {
            return Result.createFail(TipConstant.EMAIL_OR_PHONE_CODE_EMPTY);
        }
        String bankName = "", account = lineRechargeDTO.getAccount(), payee = lineRechargeDTO.getPayee();
        if (!BankAccountType.ZXBC.getCode().equals(bank.getCardNo())) {
			R<UserBankCard> userBankCardR = appUserClient.getBankCard(user.getId(), account);
			if (userBankCardR.isSuccess()) {
				UserBankCard bankCard = userBankCardR.getData();
				bankName = bankCard.getBankName();
				payee = bankCard.getAccount();
				account = bankCard.getCardNo();
			}
			if (StringUtils.isAnyBlank(account, payee)) {
				return Result.createFail(TipConstant.PARAMS_EMPTY);
			}
        }
		Long orderId = getUnpaidRechargeRecordId(user.getId(), bank.getCardNo());
		if (orderId > 0) {
			return Result.getResponse(4, TipConstant.REMITTANCE_NO_COMPLETE, orderId);
		}
		Long userId = user.getId();
        BigDecimal money = lineRechargeDTO.getMoney();
        if (money.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.createFail(TipConstant.MONEY_INCORRECT);
        }
		if(money.compareTo(transferBankConfig.getRemittanceMin()) < 0) {
			return Result.createFailI18n(TipConstant.REMITTANCE_MIN, MoneyFormatUtils.toString(transferBankConfig.getRemittanceMin()));
		}
        BigDecimal remittanceLimit = Objects.isNull(bank.getRemittanceLimit()) ? new BigDecimal("20000") : bank.getRemittanceLimit();
        if (remittanceLimit.compareTo(BigDecimal.ZERO) > 0 && money.compareTo(remittanceLimit) > 0) {
            return Result.createFailI18n(TipConstant.REMITTANCE_LIMIT, MoneyFormatUtils.toString(remittanceLimit));
        }
		BigDecimal monthRemittanceLimit = bank.getMonthRemittanceLimit();
		if (Func.isNotEmpty(monthRemittanceLimit) && monthRemittanceLimit.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal usedLimit;
			if (AccountType.移动支付.getType() == bank.getAccountType()) {
				usedLimit = getMobilePaymentUsedLimit(bank.getCardNo());
			} else if (AccountType.虚拟账号.getType() == bank.getAccountType()) {
				usedLimit = getVirtualBankUsedLimit(bank.getCardNo());
			} else {
				usedLimit = getCompanyBankUsedLimit(bank.getCardNo());
			}
			if (usedLimit.compareTo(monthRemittanceLimit) >= 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
			if (usedLimit.add(money).compareTo(monthRemittanceLimit) > 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
		}
        String flowNo = getFlowNo(bank, money);
        if (StringUtils.isBlank(flowNo)) {
            return Result.createFail(TipConstant.CONFIGURATION_ERROR);
        }
        try {
			ImLineRechargeRecordVo recordVo = buildLineRechargeInfo(lineRechargeDTO, bank, money, flowNo);

			LineRechargeRecord record = new LineRechargeRecord();
			record.setUserId(userId);
			record.setReceiveAccount(recordVo.getReceiveData());
			record.setBankName(bankName);
			record.setAccount(account);
			record.setPayee(payee);
			record.setStatus(LineRechargeStatus.ING.getCode());
			record.setMoney(money);
			record.setAmount(BigDecimal.ZERO);
			record.setGiveAmount(BigDecimal.ZERO);
			record.setTotalAmount(BigDecimal.ZERO);
			record.setGiveNum(BigDecimal.ZERO);
			record.setCreateTime(System.currentTimeMillis());
			record.setUpdateTime(System.currentTimeMillis());
			record.setFlowNo(recordVo.getFlowNo());
			record.setPayStatus(0);
			record.setRemittanceType(recordVo.getRemittanceType());
			record.setBankId(bank.getId());
			save(record);

			// 发送通知
			asyncTaskExecutor.execute(appUserClient::sendRemittanceNotice);

			recordVo.setBankName(bankName);
			recordVo.setAccount(account);
			recordVo.setPayee(payee);
            recordVo.setRemittanceId(record.getId());
            return Result.createSuccessData(recordVo);
        } catch (Exception e) {
            log.error("线下提交支付信息出错", e);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    /**
     * 付款信息
     * @param lineRechargeDTO
     * @param bank
     * @param money
     * @param flowNo
     * @return
     */
    @Override
    public ImLineRechargeRecordVo buildLineRechargeInfo(LineRechargeDTO lineRechargeDTO, TransferBank bank, BigDecimal money, String flowNo) {
        String remittanceDesc = getRemittanceDesc(bank, money);
        // 初始化收款信息
        ImLineRechargeRecordVo recordVo = new ImLineRechargeRecordVo();
        recordVo.setRemittanceDesc(remittanceDesc);
        recordVo.setAccount(lineRechargeDTO.getAccount());
        recordVo.setMoney(lineRechargeDTO.getMoney());
        DateTime now = DateTime.now();
        recordVo.setExpiration(PayConfig.EXPIRED_DAY);
        recordVo.setExpiredTime(now.toString("YYYY-MM-dd 23:59:59"));
        ExtendData extendData = new ExtendData();
        extendData.setPayee(bank.getAccount());
        extendData.setBankName(bank.getBankName());
        extendData.setBankBranch(bank.getBankBranchName());
        recordVo.setBarCodeVO(new ZxBarCodeVO());
        if (AccountType.实体账号.getType() == bank.getAccountType()) {
            extendData.setAccount(bank.getCardNo());
            recordVo.setFlowNo(bank.getCardNo());
            recordVo.setRemittanceType("default");
        } else {
            extendData.setAccount(flowNo);
            recordVo.setRemittanceType(bank.getCardNo());
            if (BankAccountType.ZXBC.getCode().equals(bank.getCardNo())) {
                recordVo.setBarCodeVO(processBarcode(flowNo));
                String secondBarCode = recordVo.getBarCodeVO().getSecondBarCode().replaceAll("^(0+)", "");
                recordVo.setFlowNo(secondBarCode);
            } else {
                recordVo.setFlowNo(flowNo);
            }
        }
        recordVo.setReceiveData(extendData);
        return recordVo;
    }

    /**
     * 汇款说明
     * @param transferBank
     * @return
     */
    public String getRemittanceDesc(TransferBank transferBank, BigDecimal money) {
        String defaultContent = "1:请向上方银行账号汇入 ${remittance_money} TWD\n" +
                "2:完成汇款后可在購買记录中查看購買值状态\n" +
                "3:请在 ${remittance_time} 之前完成汇款";
        DateTime now = DateTime.now();
        String content = StringUtils.defaultIfBlank(transferBank.getRemittanceDesc(), defaultContent);
        Map<String, Object> params = Maps.newHashMap();
        params.put("remittance_money", MoneyFormatUtils.toString(money));
        params.put("remittance_time", now.toString("YYYY-MM-dd 23:59:59"));
        return PlaceholderUtil.getDefaultResolver().resolveByMap(content, params);
    }

    /**
     * 虚拟账号
     * @param bank
     * @param money
     * @return
     */
    public String getFlowNo(TransferBank bank, BigDecimal money) {
        return AccountType.实体账号.getType() == bank.getAccountType() ? bank.getCardNo() :
                bankAccountMethodConfiguration.getVirtualAccountService(bank.getCardNo()).getFinalOrderNo(bank.getEnterpriseCode(), money.intValue());
    }

    /**
     * 超商二维码
     *
     * @param flowNo
     * @return
     */
	@Override
    public ZxBarCodeVO processBarcode(String flowNo) {
        String[] barCode = StringUtils.split(flowNo, ",");
        String firstBarCode = barCode[0];
        String secondBarCode = barCode[1];
        String thirdBarCode = barCode[2];
        Future<String> firstBarCodeBase64 = asyncTaskExecutor.submit(() -> BarcodeUtil.generateBase64(firstBarCode));
        Future<String> secondBarCodeBase64 = asyncTaskExecutor.submit(() -> BarcodeUtil.generateBase64(secondBarCode));
        Future<String> thirdBarCodeBase64 = asyncTaskExecutor.submit(() -> BarcodeUtil.generateBase64(thirdBarCode));
        ZxBarCodeVO barCodeVO = new ZxBarCodeVO();
        barCodeVO.setFirstBarCode(firstBarCode);
        barCodeVO.setSecondBarCode(secondBarCode);
        barCodeVO.setThirdBarCode(thirdBarCode);
        try {
            barCodeVO.setFirstBarCodeBase64(firstBarCodeBase64.get());
            barCodeVO.setSecondBarCodeBase64(secondBarCodeBase64.get());
            barCodeVO.setThirdBarCodeBase64(thirdBarCodeBase64.get());
        } catch (InterruptedException e) {
            log.error("生成Barcode失败：{}", e.getMessage(), e);
        } catch (ExecutionException e) {
            log.error("生成Barcode失败：{}", e.getMessage(), e);
        }
        return barCodeVO;
    }

    @Override
    public LineRechargeRecord getLineRechargeByFlowNo(String flowNo, Integer payStatus) {
        return this.lambdaQuery().eq(LineRechargeRecord::getFlowNo, flowNo).eq(LineRechargeRecord::getPayStatus, payStatus).one();
    }

    @Override
    public Result getLineRechargeRecordList(long userId, int pageNo) {
        IPage<Map<String, Object>> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page(pageNo, 20);
        QueryWrapper<LineRechargeRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("*").lambda().eq(LineRechargeRecord::getUserId, userId).orderByDesc(LineRechargeRecord::getUpdateTime);
        return Result.createSuccessData(PgPage.of(this.pageMaps(page, queryWrapper)));
    }

    @Override
    public Result viewCouponCode(Long userId, Long remittanceId) {
        LineRechargeRecord lineRechargeRecord = this.lambdaQuery()
                .eq(LineRechargeRecord::getUserId, userId)
                .eq(LineRechargeRecord::getStatus, 0)
                .eq(LineRechargeRecord::getRemittanceType, BankAccountType.ZXBC.getCode())
                .eq(LineRechargeRecord::getId, remittanceId).one();
        if (Objects.isNull(lineRechargeRecord)) {
            return Result.createFail(TipConstant.ERROR);
        }
        ExtendData extendData = lineRechargeRecord.getReceiveAccount();
        String flowNo = extendData.getAccount();
        return Result.createSuccessData(processBarcode(flowNo));
    }

    @Override
    public Result uploadBill(Long loginUserId, LineRechargeBillDTO dto) {
        Long remittanceId = dto.getRemittanceId();
        String bill = dto.getBill();
        if (StringUtils.isBlank(bill)) {
            return Result.createFail("请上传票据");
        }
        LineRechargeRecord lineRechargeRecord = this.lambdaQuery()
                .eq(LineRechargeRecord::getUserId, loginUserId)
                .eq(LineRechargeRecord::getStatus, 0)
                .eq(LineRechargeRecord::getRemittanceType, BankAccountType.ZXBC.getCode())
                .eq(LineRechargeRecord::getId, remittanceId).one();
        if (Objects.isNull(lineRechargeRecord)) {
            return Result.createFail(TipConstant.ERROR);
        }
        lineRechargeRecord.setBill(bill);
        this.updateById(lineRechargeRecord);
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

	@Override
	@RedisLock(value = "ConfirmPaymentLock:", param = "#dto.remittanceId")
	public Result confirmPayment(Long loginUserId, LineRechargeBillDTO dto) {
		Long remittanceId = dto.getRemittanceId();
		LineRechargeRecord lineRechargeRecord = this.lambdaQuery()
			.eq(LineRechargeRecord::getUserId, loginUserId)
			.eq(LineRechargeRecord::getStatus, 0)
			.eq(LineRechargeRecord::getRemittanceType, "default")
			.eq(LineRechargeRecord::getId, remittanceId).one();
		if (Objects.isNull(lineRechargeRecord)) {
			return Result.createFail(TipConstant.ERROR);
		}
		lineRechargeRecord.setRemittanceTime(DateUtils.formatDateTime(DateUtils.now()));
		lineRechargeRecord.setUpdateTime(System.currentTimeMillis());
		lineRechargeRecord.setPayStatus(1);
		this.updateById(lineRechargeRecord);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "RemittanceCancelOrderLock:", param = "#dto.remittanceId")
	public Result cancelOrder(Long loginUserId, LineRechargeBillDTO dto) {
		Long remittanceId = dto.getRemittanceId();
		LineRechargeRecord lineRechargeRecord = this.lambdaQuery()
			.eq(LineRechargeRecord::getUserId, loginUserId)
			.eq(LineRechargeRecord::getStatus, 0)
			.eq(LineRechargeRecord::getId, remittanceId).one();
		if (Objects.isNull(lineRechargeRecord)) {
			return Result.createFail(TipConstant.ERROR);
		}
		lineRechargeRecord.setUpdateTime(System.currentTimeMillis());
		lineRechargeRecord.setStatus(LineRechargeStatus.CANCEL.getCode());
		this.updateById(lineRechargeRecord);
		// 若是信用卡, 关闭信用卡订单
		if ("creditCard".equals(lineRechargeRecord.getRemittanceType())) {
			creditCardApiClient.updateCreditCardConsumerRecordStatus(lineRechargeRecord.getUserId(), lineRechargeRecord.getFlowNo(), OrderType.BuyPGP.getCode(), PayStatus.CANCEL.getCode(), "用戶取消訂單");
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Override
	public Result generateLinePayOrder(Long userId, LinePaymentDTO dto) {
		Long bankId = dto.getBankId();
		BigDecimal amount = new BigDecimal(dto.getAmount().toString());
		TransferBank bank = transferBankService.getOne(Wrappers.<TransferBank>lambdaQuery().eq(TransferBank::getId, bankId).eq(TransferBank::getStatus, IsEnable.enabled.getCode()));
		if (Func.isEmpty(bank)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		BigDecimal remittanceLimit = Objects.isNull(bank.getRemittanceLimit()) ? new BigDecimal("20000") : bank.getRemittanceLimit();
		if (remittanceLimit.compareTo(BigDecimal.ZERO) > 0 && new BigDecimal(amount.toString()).compareTo(remittanceLimit) > 0) {
			return Result.createFailI18n(TipConstant.REMITTANCE_LIMIT, MoneyFormatUtils.toString(remittanceLimit));
		}
		BigDecimal monthRemittanceLimit = bank.getMonthRemittanceLimit();
		if (Func.isNotEmpty(monthRemittanceLimit) && monthRemittanceLimit.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal mobilePaymentUsedLimit = getMobilePaymentUsedLimit(bank.getCardNo());
			if (mobilePaymentUsedLimit.compareTo(monthRemittanceLimit) >= 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
			if (mobilePaymentUsedLimit.add(amount).compareTo(monthRemittanceLimit) > 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
		}
		String orderNo = IdWorker.getIdStr();
		LinePaymentRequestDTO linePaymentRequestDTO = new LinePaymentRequestDTO();
		linePaymentRequestDTO.setAmount(new BigDecimal(amount.toString()));
		linePaymentRequestDTO.setCurrency("TWD");
		linePaymentRequestDTO.setOrderId(orderNo);
		LinePaymentRequestDTO.Packages packages = new LinePaymentRequestDTO.Packages();
		packages.setId(bankId.toString());
		packages.setAmount(amount);
		String avatar = ParamCache.getValue(ParamConstant.DEFAULT_AVATAR);
		LinePaymentRequestDTO.Packages.Products products = new LinePaymentRequestDTO.Packages.Products();
		products.setId(bankId.toString());
		products.setName("購買PGP");
		products.setImageUrl(avatar);
		products.setQuantity(BigDecimal.ONE);
		products.setPrice(amount);
		packages.setProducts(Lists.newArrayList(products));
		linePaymentRequestDTO.setPackages(Lists.newArrayList(packages));
		LinePaymentRequestDTO.RedirectUrls redirectUrls = new LinePaymentRequestDTO.RedirectUrls();
		// 应用类型 1 web
		if (1 == dto.getAppType()) {
			redirectUrls.setConfirmUrl(linePayConfig.getRemittanceWebCallbackUrl());
			redirectUrls.setCancelUrl(linePayConfig.getRemittanceWebCallbackUrl());
			redirectUrls.setConfirmUrlType(LinePaymentRequestDTO.ConfirmUrlType.CLIENT.name());
			redirectUrls.setAppPackageName("");
		} else {
			redirectUrls.setConfirmUrl(linePayConfig.getRemittanceAppCallbackUrl());
			redirectUrls.setCancelUrl(linePayConfig.getRemittanceAppCallbackUrl());
			redirectUrls.setConfirmUrlType(LinePaymentRequestDTO.ConfirmUrlType.CLIENT.name());
			redirectUrls.setAppPackageName("com.fbs.im.pgTalk");
		}
		linePaymentRequestDTO.setRedirectUrls(redirectUrls);
		Result<LinePayResponseVO.Info> result = linePayApiService.generateOrders(linePaymentRequestDTO);
		if (result.isSuccess()) {
			LinePayResponseVO.Info data = result.getData();
			String transactionId = data.getTransactionId();
			LineRechargeRecord record = new LineRechargeRecord();
			record.setUserId(userId);
			record.setMoney(amount);
			record.setCurrency("TWD");
			record.setAmount(BigDecimal.ZERO);
			record.setGiveAmount(BigDecimal.ZERO);
			record.setTotalAmount(BigDecimal.ZERO);
			record.setGiveNum(BigDecimal.ZERO);
			record.setCreateTime(System.currentTimeMillis());
			record.setUpdateTime(System.currentTimeMillis());
			record.setFlowNo(orderNo);
			record.setStatus(LineRechargeStatus.ING.getCode());
			record.setPayStatus(LineRechargeStatus.ING.getCode());
			record.setRemittanceType("linePay");
			record.setBankId(bank.getId());
			record.setRemittanceAccount(transactionId);
			record.setCallbackMessage(Func.toJson(data));
			this.save(record);
			return Result.data(data.getPaymentUrl());
		}
		return result;
	}

	@Override
	@Transactional
	@RedisLock(value = "LinePayOrderLock:", param = "#orderId")
	public Result linePayCallback(String orderId, String transactionId, boolean isEntity) {
		if (StringUtils.isAnyBlank(orderId, transactionId)) {
			return Result.createFail(TipConstant.PARAMS_INCORRECT);
		}
		LineRechargeRecord lineRechargeRecord = this.getLineRechargeByFlowNo(orderId, 0);
		if (lineRechargeRecord == null) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (lineRechargeRecord.getPayStatus() == 1) {
			return Result.createFail(TipConstant.ORDER_HAS_ARRIVED);
		}
		if (lineRechargeRecord.getStatus() == 1) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		if (!transactionId.equals(lineRechargeRecord.getRemittanceAccount())) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		String status = linePayApiService.checkPaymentStatus(lineRechargeRecord.getRemittanceAccount());
		LinePayPaymentStatus linePayPaymentStatus = LinePayPaymentStatus.acquireByCode(status);
		Long userId = lineRechargeRecord.getUserId();
		if (LinePayPaymentStatus.交易已被用戶取消 == linePayPaymentStatus) {
			log.info("用户：{}, 汇款订单号：{}, {}", userId, orderId, linePayPaymentStatus.name());
			lineRechargeRecord.setStatus(LineRechargeStatus.CANCEL.getCode());
			lineRechargeRecord.setUpdateTime(System.currentTimeMillis());
			this.updateById(lineRechargeRecord);
			return Result.data(2, lineRechargeRecord.getId(), TipConstant.ORDER_CANCELLED);
		}

		if (LinePayPaymentStatus.授權完成 == linePayPaymentStatus) {
			BigDecimal money = MoneyFormatUtils.moneyFormatToBigDecimal(lineRechargeRecord.getMoney(), 0);
			log.info("用户：{}, 汇款订单号：{}, 支付金额:{}, {}", userId, orderId, money, linePayPaymentStatus.name());
			Result<LinePayResponseVO.Info> confirmOrders = linePayApiService.confirmOrders(lineRechargeRecord.getRemittanceAccount(), "TWD", money);
			if (confirmOrders.isSuccess()) {
				log.info("用户：{}, 汇款订单号：{}, 确认支付完成", userId, orderId);
				lineRechargeRecord.setRemittanceTime(DateUtils.formatDateTime(DateUtils.now()));
				lineRechargeRecord.setPayStatus(1);
				lineRechargeRecord.setAmount(money);
				processRemittanceAfter(MoneyTypeEnum.LinePay充值.getCode(), "linePay", MoneyTypeEnum.LinePay充值.getValue(), lineRechargeRecord);
				if (isEntity) {
					Map<String, Object> resultMap = new HashMap<>();
					resultMap.put("amount", lineRechargeRecord.getAmount());
					resultMap.put("money", lineRechargeRecord.getMoney());
					return Result.data(resultMap);
				}
				return Result.data(lineRechargeRecord.getId());
			} else {
				log.error("用户：{}, 汇款订单号：{}，确认订单支付失败===={}", userId, orderId, confirmOrders.getMsg());
			}
		}

		if (LinePayPaymentStatus.付款失敗 == linePayPaymentStatus) {
			log.info("用户：{}, 汇款订单号：{}, {}", userId, orderId, linePayPaymentStatus.name());
			lineRechargeRecord.setStatus(LineRechargeStatus.FILE.getCode());
			lineRechargeRecord.setUpdateTime(System.currentTimeMillis());
			this.updateById(lineRechargeRecord);
			return Result.data(3, lineRechargeRecord.getId(), TipConstant.ORDER_PAYMENT_FAILED);
		}
		log.error("用户：{}, 汇款订单号：{}，订单状态===={}", userId, orderId, Func.isNotEmpty(linePayPaymentStatus.name())?linePayPaymentStatus.name():"失败");
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 获取虚拟银行当月使用上限
	 * @param type
	 * @return
	 */
	private BigDecimal getVirtualBankUsedLimit(String type) {
		LocalDateTime dateTime = LocalDateTime.now();
		// 月初
		Long firstDay = DateUtils.getStartTime(dateTime.with(TemporalAdjusters.firstDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		// 月末
		Long lastDay = LocalDateTime.of(dateTime.with(TemporalAdjusters.lastDayOfMonth()).toLocalDate(), LocalTime.MAX).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		Map<String, Object> map = this.getMap(Wrappers.<LineRechargeRecord>query()
			.select("IFNULL(sum( money ),0) AS total").lambda()
			.eq(LineRechargeRecord::getRemittanceType, type)
			.between(LineRechargeRecord::getCreateTime, firstDay, lastDay)
			.and(item -> item.eq(LineRechargeRecord::getPayStatus, 1).or().eq(LineRechargeRecord::getStatus, 1)));
		return new BigDecimal(Func.toStr(map.get("total"), "0"));
	}

	/**
	 * 获取公司银行当月使用上限
	 * @param cardNo
	 * @return
	 */
	private BigDecimal getCompanyBankUsedLimit(String cardNo) {
		LocalDateTime dateTime = LocalDateTime.now();
		// 月初
		Long firstDay = DateUtils.getStartTime(dateTime.with(TemporalAdjusters.firstDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		// 月末
		Long lastDay = LocalDateTime.of(dateTime.with(TemporalAdjusters.lastDayOfMonth()).toLocalDate(), LocalTime.MAX).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		Map<String, Object> map = this.getMap(Wrappers.<LineRechargeRecord>query()
			.select("IFNULL(sum( money ),0) AS total").lambda()
			.eq(LineRechargeRecord::getFlowNo, cardNo)
			.between(LineRechargeRecord::getCreateTime, firstDay, lastDay)
			.and(item -> item.eq(LineRechargeRecord::getPayStatus, 1).or().eq(LineRechargeRecord::getStatus, 1)));
		return new BigDecimal(Func.toStr(map.get("total"), "0"));
	}

	/**
	 * 获取移动支付
	 * @param type
	 * @return
	 */
	@Override
	public BigDecimal getMobilePaymentUsedLimit(String type) {
		LocalDateTime dateTime = LocalDateTime.now();
		// 月初
		LocalDateTime firstDay = DateUtils.getStartTime(dateTime.with(TemporalAdjusters.firstDayOfMonth()));
		// 月末
		LocalDateTime lastDay = LocalDateTime.of(dateTime.with(TemporalAdjusters.lastDayOfMonth()).toLocalDate(), LocalTime.MAX);
		return baseMapper.getMobilePaymentUsedLimit(type, DateUtils.formatDateTime(firstDay), DateUtils.formatDateTime(lastDay));
	}

	@Override
	public Result checkMonthLimit(LineRechargeDTO dto) {
		BigDecimal money = dto.getMoney();
		if (money.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		if(money.compareTo(transferBankConfig.getRemittanceMin()) < 0) {
			return Result.createFailI18n(608, TipConstant.REMITTANCE_MIN, MoneyFormatUtils.toString(transferBankConfig.getRemittanceMin()));
		}
		TransferBank bank = transferBankService.getById(dto.getBankId());
		if (Objects.isNull(bank)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		BigDecimal monthRemittanceLimit = bank.getMonthRemittanceLimit();
		if (Func.isNotEmpty(monthRemittanceLimit) && monthRemittanceLimit.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal usedLimit;
			if (AccountType.移动支付.getType() == bank.getAccountType()) {
				usedLimit = getMobilePaymentUsedLimit(bank.getCardNo());
			} else if (AccountType.虚拟账号.getType() == bank.getAccountType()) {
				usedLimit = getVirtualBankUsedLimit(bank.getCardNo());
			} else {
				usedLimit = getCompanyBankUsedLimit(bank.getCardNo());
			}
			if (usedLimit.compareTo(monthRemittanceLimit) >= 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
			if (usedLimit.add(dto.getMoney()).compareTo(monthRemittanceLimit) > 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	/**
	 * 汇款自动上分
	 *
	 * @param record
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void processRemittanceAfter(Integer moneyType, String source, String orderRemark, LineRechargeRecord record) {
		Long userId = record.getUserId();
		BigDecimal amount = record.getAmount();
		BigDecimal balance = walletService.getBalance(userId);
		int updateWallet = walletService.updateWallet(userId, amount, 1, WalletAccountEnum.普通账户);
		if (updateWallet > 0) {
			String walletRemark = orderRemark + "加点："+ MoneyFormatUtils.toString(amount) ;
			//构建钱包history
			WalletHistory walletHistory = new  WalletHistory();
			walletHistory.setUserId(userId);
			walletHistory.setMoneyType(moneyType);
			walletHistory.setAmount(amount);
			walletHistory.setDestType(1);
			walletHistory.setDestId(userId);
			walletHistory.setMoneyDirect(1);
			walletHistory.setContent(walletRemark);
			walletHistory.setRemark(walletRemark);
			walletHistory.setOccurTime(System.currentTimeMillis());
			walletHistoryService.save(walletHistory);

			String remark = orderRemark + MoneyFormatUtils.toString(amount) + "NTD";
			//保留充點流水
			RechargeRecord rechargeRecord = new RechargeRecord();
			rechargeRecord.setUserId(userId);
			rechargeRecord.setAmount(amount);
			rechargeRecord.setMoney(amount);
			rechargeRecord.setExchangeRate(BigDecimal.ONE);
			rechargeRecord.setSource(source);
			rechargeRecord.setCurrency("NTD");
			rechargeRecord.setRemark(remark);
			rechargeRecord.setSourceId(String.valueOf(record.getId()));
			rechargeRecord.setTransactionId(String.valueOf(record.getId()));
			rechargeRecord.setDestId(walletHistory.getId());
			rechargeRecord.setStatus(1);
			rechargeRecord.setInitBalance(balance);
			rechargeRecord.setCurrentBalance(balance.add(amount));
			rechargeRecord.setCreateTime(System.currentTimeMillis());
			rechargeRecord.setUpdateTime(System.currentTimeMillis());
			rechargeRecordService.save(rechargeRecord);

			record.setUpdateTime(System.currentTimeMillis());
			record.setGiveAmount(BigDecimal.ZERO);
			record.setRealMoney(amount);
			record.setTotalAmount(amount);
			record.setStatus(LineRechargeStatus.SUCCESS.getCode());
			this.updateById(record);

			ImUser user = PGTalkUserCache.getImUser(userId);

			// 充值通知
			ImMessage msg =  msgFactory.rechargeNotice(userId, source, amount, user);
			producerManger.sendForwardAndStoreMsg(msg, userId);

			// 推荐奖励
			fanoutSender.sendRechargeMsg(user);

			// 購點滿贈
			fanoutSender.sendPresentationMsg(record);

			asyncTaskExecutor.execute(() -> mohistService.save(userId, record.getId().toString(), amount, 0));
		}
	}

	/**
	 * 根據時間查詢用戶該時間段消費
	 *
	 * @param startTime
	 * @param endTime
	 */
	@Override
	public BigDecimal getListByUserId(long userId,long rechargeId, long startTime, long endTime) {
		BigDecimal count = baseMapper.selectListByUserId(userId, rechargeId, startTime, endTime);
		return count;

	}
}
