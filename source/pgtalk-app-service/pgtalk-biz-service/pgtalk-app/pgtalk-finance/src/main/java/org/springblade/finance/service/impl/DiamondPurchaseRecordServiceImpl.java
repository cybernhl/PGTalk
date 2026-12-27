package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.config.LinePayConfig;
import org.springblade.finance.enums.LinePayPaymentStatus;
import org.springblade.finance.model.dto.*;
import org.springblade.finance.model.vo.ExchangeVO;
import org.springblade.finance.model.vo.ImLineRechargeRecordVo;
import org.springblade.finance.model.vo.LinePayResponseVO;
import org.springblade.finance.model.vo.PiPayOrderInfoVO;
import org.springblade.finance.service.*;
import org.springblade.finance.utils.IosVerifyUtil;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.finance.virtualaccount.factory.BankAccountMethodConfiguration;
import org.springblade.im.activity.enums.StatusEnum;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.*;
import org.springblade.im.finance.enums.*;
import org.springblade.im.mapper.DiamondPurchaseRecordMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.rmi.ServerException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author Tyd
 * @date 2021/06/22 18:31
 */
@Slf4j
@Service
public class DiamondPurchaseRecordServiceImpl extends ServiceImpl<DiamondPurchaseRecordMapper, DiamondPurchaseRecord> implements IDiamondPurchaseRecordService {

	@Autowired
	private IDiamondPurchaseProductService diamondPurchaseProductService;
	@Autowired
	private WalletService walletService;
	@Autowired
	private IAppUserClient userClient;
	@Autowired
	private WalletHistoryService walletHistoryService;
	@Autowired
	private BankAccountMethodConfiguration bankAccountMethodConfiguration;
	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private TransferBankService transferBankService;
	@Autowired
	private LineRechargeRecordService lineRechargeRecordService;
	@Autowired
	private LinePayApiService linePayApiService;
	@Autowired
	private LinePayConfig linePayConfig;
	@Autowired
	private ElectronInvoiceService electronInvoiceService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private PiPayApiService piPayApiService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private Environment environment;
	@Autowired
	private IDiamondActivityService diamondActivityService;

	@Override
	public PgPage<DiamondPurchaseRecord> getRecordList(Long loginUserId, Integer pageNo, Integer pageSize, Integer destType) {
		DiamondPurchaseRecord record = new DiamondPurchaseRecord();
		record.setUserId(loginUserId);
		record.setStatus(StatusEnum.SUCCESS.getCode());
		record.setDestType(destType);
		return PgPage.of(page(new Page<>(pageNo, pageSize), new QueryWrapper<>(record).orderByDesc("create_time")));
	}

	@Override
	public DiamondPurchaseRecord getRecordByTransactionId(String transactionId) {
		DiamondPurchaseRecord record = new DiamondPurchaseRecord();
		record.setTransactionId(transactionId);
		return getOne(new QueryWrapper<>(record));
	}

	/**
	 * 生成预订单
	 *
	 * @author Tyd
	 * @date 2020/6/9 17:05
	 */
	@Override
	public Result<String> buildPurchaseOrder(Long loginUserId, PurchaseOrderDTO orderDTO) throws ServerException {
		String transactionId = IdWorker.getTimeId();
		DiamondPurchaseProduct product = diamondPurchaseProductService.getByProductId(orderDTO.getProductId());
		if (Func.isNull(product)) {
			return Result.error("商品不存在");
		}
		DiamondPurchaseRecord record = new DiamondPurchaseRecord();
		record.setUserId(loginUserId);
		record.setTransactionId(transactionId);
		record.setProductId(product.getProductId());
		record.setStatus(0);
		record.setActivityId(0L);
		record.setCreateTime(LocalDateTime.now());
		record.setUpdateTime(LocalDateTime.now());
		Long recordId = saveRecords(loginUserId, product, 0L, StatusEnum.PENDING.getCode(), transactionId, "", product.getPayModel(), 0);
		if (recordId != null) {
			return Result.data(transactionId);
		}
		return Result.error(TipConstant.ERROR);
	}


	/**
	 * 苹果内购校验
	 *
	 * @param applePay
	 * @param loginUserId
	 * @return
	 */
	@RedisLock(value = "ApplePayLock:", param = "#applePay.platformOrderId")
	public Result applePayCallBack(ApplePayDTO applePay, Long loginUserId) {
		log.info("苹果内购校验开始》》》,{}", applePay);
		DiamondPurchaseRecord record = getRecordByTransactionId(applePay.getPlatformOrderId());
		if (Func.isEmpty(record)) {
			return Result.error("订单不存在");
		}
		if (Func.isNotEmpty(record) && record.getStatus() == 1) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		String verifyResult = null;
		String payload = applePay.getPayload().replaceAll("%2B", "+");
		try {
			verifyResult = IosVerifyUtil.buyAppVerify(payload, 1);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			return Result.error("請求蘋果認證失敗");
		}
		if (Func.isBlank(verifyResult)) {
			return Result.error("蘋果內購無數據返回");
		}
		log.info("苹果平台返回JSON》》》" + verifyResult);
		JSONObject appleReturn = JSONObject.parseObject(verifyResult);
		String states = appleReturn.getString("status");
		log.info("states》》》" + states);
		log.info("appleReturn》》》" + appleReturn);
		//是沙盒环境，应沙盒测试，否则执行下面
		if ("21007".equals(states)) {
			try {
				verifyResult = IosVerifyUtil.buyAppVerify(payload, 0);//2.再沙盒测试  发送平台验证
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("請求蘋果認證失敗");
			}
			appleReturn = JSONObject.parseObject(verifyResult);
			states = appleReturn.getString("status");
			String prod = "prod";
			String profile = environment.getActiveProfiles()[0];
			if (prod.equals(profile)) {
				return Result.error(TipConstant.RECHARGE_ERROR);
			}
		}
		//验证状态码
		if ("0".equals(states)) {
			String receipt = appleReturn.getString("receipt");
			JSONObject returnJson = JSONObject.parseObject(receipt);
			String inApp = returnJson.getString("in_app");
			JSONArray arr = JSONArray.parseArray(inApp);
			//如果单号一致  则保存到数据库
			try {
				boolean flag = false;
				String purchaseOrderNumber = "";
				for (int i = 0; i < arr.size(); i++) {
					JSONObject obj = arr.getJSONObject(i);
					//处理业务逻辑
					String productId = obj.getString("product_id");
					if (productId.equalsIgnoreCase(record.getProductId())) {
						flag = true;
						purchaseOrderNumber = obj.getString("transaction_id");
						record.setPurchaseOrderNumber(purchaseOrderNumber);
						break;
					}
				}
				if (flag) {
					boolean success = updateRecord(record);
					if (success) {
						return Result.success(TipConstant.SUCCESS);
					}
				} else {
					return Result.error(TipConstant.PRODUCT_NOT_EXIT);
				}
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error(TipConstant.RECHARGE_ERROR);
			}
		}
		return Result.error(TipConstant.RECHARGE_ERROR);
	}

	@Override
	public Result<ExchangeVO> exchange(Long loginUserId, Long id, String payPwd, Integer exchangeType) {
		DiamondPurchaseProduct product = diamondPurchaseProductService.getById(id);
		if (product == null) {
			return Result.error(TipConstant.PRODUCT_NOT_EXIT);
		}
		if (product.getActivityId() > 0) {
			if (!diamondActivityService.checkActivityTime(product.getActivityId())) {
				return Result.getResponse(3, TipConstant.ACTIVITY_IS_OVER);
			}
		}
		R validatePayPwd = userClient.validatePayPwd(loginUserId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.error(validatePayPwd.getCode(), validatePayPwd.getMsg());
		}
		BigDecimal balance,payMoney;
		if (exchangeType == 0) {
			balance = walletService.getBalance(loginUserId, WalletAccountEnum.普通账户);
			payMoney = product.getPayPgp();
		} else {
			Boolean isEnablePTExchangeDiamond = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否開啟PT兌換鑽石.getCode()), true);
			if (!isEnablePTExchangeDiamond) {
				return Result.error(TipConstant.NOT_OPEN);
			}
			balance = walletService.getBalance(loginUserId, WalletAccountEnum.PT账户);
			payMoney = product.getPayPt();
		}
		if (balance.compareTo(payMoney) <0){
			return Result.error(2, TipConstant.PT_BALANCE_NOT_ENOUGH);
		}
		boolean transaction = transaction(loginUserId, product,exchangeType);
		if (transaction) {
			Wallet wallet = walletService.getWallet(loginUserId);
			ExchangeVO exchangeVO = new ExchangeVO();
			if (wallet != null) {
				exchangeVO.setMoney(wallet.getMoney());
				exchangeVO.setDiamond(wallet.getDiamond());
				exchangeVO.setPtMoney(wallet.getPtMoney());
			}
			return Result.data(exchangeVO);
		}
		return Result.error(TipConstant.ERROR);
	}

	@Transactional(rollbackFor = Exception.class)
	public boolean transaction(Long loginUserId, DiamondPurchaseProduct product, Integer exchangeType) {
		boolean success = false;
		Long flowId = fromTransaction(loginUserId, product,exchangeType);
		if (flowId != null && flowId > 0) {
			int totalCount, sendCount;
			if (exchangeType == 1) {
				totalCount = product.getBuyCount() + product.getSendCount();
				sendCount = product.getSendCount();
			} else {
				if (diamondActivityService.checkGiveQualifications(loginUserId, product.getActivityId(), product.getPayPgp())) {
					totalCount = product.getBuyCount() + product.getSendCount();
					sendCount = product.getSendCount();
				} else {
					totalCount = product.getBuyCount();
					sendCount = 0;
				}
			}
			success = toTransaction(loginUserId, product.getId(), totalCount, exchangeType);
			if (success) {
				Long recordId = saveRecords(loginUserId, product, flowId, StatusEnum.SUCCESS.getCode(), IdWorker.getTimeId(), "", product.getPayModel(), exchangeType, sendCount > 0);
				if (recordId == null ) {
					return false;
				}
				if (exchangeType == 0) {
					//購買通知
					ImUser user = PGTalkUserCache.getImUser(loginUserId);
					ImMessage msg =  msgFactory.bugDiamondNotice(user, product.getBuyCount(), product.getPayModel(), sendCount, LocalDateTime.now());
					producerManger.sendForwardAndStoreMsg(msg, loginUserId);
					asyncTaskExecutor.execute(() -> electronInvoiceService.createInvoice(loginUserId, recordId.toString(), OrderType.Diamond.getCode(), product.getPayPgp()));
				}
			}
		}
		return success;
	}

	private Long fromTransaction(Long loginUserId, DiamondPurchaseProduct product, Integer exchangeType) {
		int moneyDirect = -1;
		WalletAccountEnum walletAccountEnum;
		BigDecimal amount;
		if (exchangeType == 1){
			walletAccountEnum = WalletAccountEnum.PT账户;
			amount = product.getPayPt();
		} else {
			walletAccountEnum = WalletAccountEnum.普通账户;
			amount = product.getPayPgp();
		}
		boolean flag = walletService.updateWallet(loginUserId, amount, -1, walletAccountEnum) > 0;
		Long flowId = 0L;
		if (flag) {
			flowId = saveWalletHistory(product.getId(), loginUserId, walletAccountEnum, moneyDirect, exchangeType, amount);
		}
		return flowId;
	}

	private boolean toTransaction(Long loginUserId, Long productId, Integer diamond,Integer exchangeType) {
		int moneyDirect = 1;
		WalletAccountEnum walletAccountEnum = WalletAccountEnum.钻石账户;
		BigDecimal amount = new BigDecimal(diamond + "");
		int updateWallet = walletService.updateWallet(loginUserId, amount, 1, walletAccountEnum);
		boolean flag = updateWallet > 0;
		if (flag) {
			Long flowId = saveWalletHistory(productId, loginUserId, walletAccountEnum, moneyDirect, exchangeType, amount);
			return flowId != null && flowId > 0;
		}
		return false;
	}

	private Long saveWalletHistory(Long productId, Long loginUserId, WalletAccountEnum walletAccountEnum, int moneyDirect, Integer exchangeType, BigDecimal amount) {
		WalletHistory walletHistory = new WalletHistory();
		if (moneyDirect == -1) {
			if (exchangeType == null || exchangeType == 0) {
				walletHistory.setAmount(amount);
				walletHistory.setMoneyType(MoneyTypeEnum.PGP兌換鑽石支出.getCode());
				walletHistory.setContent(MoneyTypeEnum.PGP兌換鑽石支出.getValue());
				walletHistory.setRemark(MoneyTypeEnum.PGP兌換鑽石支出.getValue());
			} else {
				walletHistory.setAmount(amount);
				walletHistory.setMoneyType(MoneyTypeEnum.PT兌換鑽石支出.getCode());
				walletHistory.setContent(MoneyTypeEnum.PT兌換鑽石支出.getValue());
				walletHistory.setRemark(MoneyTypeEnum.PT兌換鑽石支出.getValue());
			}

		} else if (moneyDirect == 1) {
			walletHistory.setAmount(amount);
			if (exchangeType == null || exchangeType == 0) {
				walletHistory.setMoneyType(MoneyTypeEnum.PGP兌換鑽石收入.getCode());
				walletHistory.setContent(MoneyTypeEnum.PGP兌換鑽石收入.getValue());
				walletHistory.setRemark(MoneyTypeEnum.PGP兌換鑽石收入.getValue());
			} else {
				walletHistory.setMoneyType(MoneyTypeEnum.PT兌換鑽石收入.getCode());
				walletHistory.setContent(MoneyTypeEnum.PT兌換鑽石收入.getValue());
				walletHistory.setRemark(MoneyTypeEnum.PT兌換鑽石收入.getValue());
			}
		}
		walletHistory.setUserId(loginUserId);
		walletHistory.setDestId(loginUserId);
		walletHistory.setMoneyDirect(moneyDirect);
		walletHistory.setDestType(1);
		walletHistory.setOccurTime(System.currentTimeMillis());
		walletHistory.setExtendData(productId.toString());
		walletHistory.setWalletType(walletAccountEnum.getCode());
		boolean success = walletHistoryService.save(walletHistory);
		if (success) {
			return walletHistory.getId();
		}
		return 0L;
	}


	@Override
	public Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType) {
		return saveRecords(loginUserId, product, flowId, status, transactionId, orderNo, payModel, exchangeType, true, "", null);
	}

	@Override
	public Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType, boolean isSend) {
		return saveRecords(loginUserId, product, flowId, status, transactionId, orderNo, payModel, exchangeType, isSend, "", null);
	}

	@Override
	public Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType, String remittanceType, ExtendData receiveData) {
		return saveRecords(loginUserId, product, flowId, status, transactionId, orderNo, payModel, exchangeType, true, remittanceType, receiveData);
	}

	@Override
	public Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType, boolean isSend, String remittanceType, ExtendData receiveData) {
		DiamondPurchaseRecord record = new DiamondPurchaseRecord();
		record.setTransactionId(transactionId);
		record.setUserId(loginUserId);
		record.setCreateTime(LocalDateTime.now());
		record.setUpdateTime(LocalDateTime.now());
		if (PayModelEnums.PGTalk購買.getValue() == product.getPayModel()) {
			if (exchangeType == null || exchangeType == 0) {
				record.setPayPgp(product.getPayPgp());
			} else if (exchangeType == 1) {
				//pt支付
				record.setPayPt(product.getPayPt());
			}
		} else {
			record.setPayPgp(BigDecimal.ZERO);
		}
		record.setPayMoney(product.getPayMoney());
		record.setFlowId(flowId);
		record.setBuyCount(product.getBuyCount());
		if (isSend) {
			record.setSendCount(product.getSendCount());
		} else {
			record.setSendCount(0);
		}
		record.setActivityId(product.getActivityId());
		record.setPayModel(payModel);
		record.setAppType(product.getAppType());
		record.setProductId(product.getProductId());
		record.setPurchaseOrderNumber(orderNo);
		record.setStatus(status);
		record.setDestType(0);
		record.setDescription(DiamondChangeDesc.儲值.name());
		record.setRemittanceType(remittanceType);
		record.setReceiveAccount(receiveData);
		boolean success =  save(record);
		if (success) {
			return record.getId();
		}
		return null;
	}

	@Override
	public boolean saveConsumeRecords(Long loginUserId, Integer consumeCount, int fromMoneyType, String content) {
		DiamondPurchaseRecord record = new DiamondPurchaseRecord();
		record.setTransactionId(IdWorker.getTimeId());
		record.setUserId(loginUserId);
		record.setCreateTime(LocalDateTime.now());
		record.setUpdateTime(LocalDateTime.now());
		record.setPayPgp(BigDecimal.ZERO);
		record.setFlowId(0L);
		record.setBuyCount(consumeCount);
		record.setSendCount(0);
		record.setPayModel(0);
		record.setAppType(0);
		record.setProductId("");
		record.setStatus(StatusEnum.SUCCESS.getCode());
		record.setDestType(1);
		record.setActivityId(0L);
		if (fromMoneyType == MoneyTypeEnum.直播礼物打赏.getCode()) {
			record.setDescription(DiamondChangeDesc.直播打賞.name());
		} else if (fromMoneyType == MoneyTypeEnum.購買隨機禮物.getCode()) {
			record.setDescription(DiamondChangeDesc.隨機禮消費.name());
		} else if (fromMoneyType == MoneyTypeEnum.声聊用户支出.getCode()) {
			record.setDescription(content);
		} else if (fromMoneyType == MoneyTypeEnum.付费房间.getCode()) {
			record.setDescription(DiamondChangeDesc.房間費用.name());
		} else {
			record.setDescription(content);
		}
		return save(record);
	}

	@Override
	@RedisLock(value = "UpdateDiamondPurchaseRecordLock:", param = "#record.userId")
	@Transactional(rollbackFor = Exception.class)
	public boolean updateRecord(DiamondPurchaseRecord record) {
		Integer buyCount = record.getBuyCount();
		Long userId = record.getUserId();
		int totalCount, sendCount;
		if (record.getAppType() == 2 || diamondActivityService.checkGiveQualifications(userId, record.getActivityId(), record.getPayPgp())) {
			sendCount = record.getSendCount();
			totalCount = buyCount + sendCount;
		} else {
			sendCount = 0;
			totalCount = buyCount;
		}
		int updateWallet = walletService.updateWallet(userId, new BigDecimal(totalCount + ""), 1, WalletAccountEnum.钻石账户);
		if (updateWallet == 0) {
			throw new ServiceException("內購鑽石收入交易更新钱包失败");
		}
		WalletHistory walletHistory = new WalletHistory();
		walletHistory.setAmount(new BigDecimal((record.getBuyCount() + record.getSendCount()) + ""));
		walletHistory.setMoneyType(MoneyTypeEnum.內購鑽石收入.getCode());
		walletHistory.setContent(MoneyTypeEnum.內購鑽石收入.getValue());
		walletHistory.setRemark(MoneyTypeEnum.內購鑽石收入.getValue());
		walletHistory.setUserId(userId);
		walletHistory.setDestId(userId);
		walletHistory.setMoneyDirect(1);
		walletHistory.setDestType(1);
		walletHistory.setOccurTime(System.currentTimeMillis());
		walletHistory.setExtendData(record.getProductId() + "");
		walletHistory.setWalletType(WalletAccountEnum.钻石账户.getCode());
		boolean success = walletHistoryService.save(walletHistory);
		if (!success) {
			throw new ServiceException("內購鑽石收入交易更新流水失败");
		}
		LocalDateTime now = LocalDateTime.now();
		record.setSendCount(sendCount);
		record.setUpdateTime(now);
		record.setStatus(StatusEnum.SUCCESS.getCode());
		record.setFlowId(walletHistory.getId());
		success = updateById(record);
		if (!success) {
			throw new ServiceException("钻石购买记录更新失败");
		}
		//購買通知
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg =  msgFactory.bugDiamondNotice(user, buyCount, record.getPayModel(), sendCount, now);
		producerManger.sendForwardAndStoreMsg(msg, userId);
		return true;
	}

	@Override
	public Result saveLineRechargeRecord(DiamondPurchaseDTO diamondPurchaseDTO, Long loginUserId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		TransferBank bank = transferBankService.getById(diamondPurchaseDTO.getBankId());
		if (Objects.isNull(bank)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		String bankName = "", account = "", payee = "";
		boolean isConvenienceStore = BankAccountType.ZXBC.getCode().equals(bank.getCardNo());
		if (!isConvenienceStore) {
			R<UserBankCard> userBankCardR = appUserClient.getBankCard(user.getId(), diamondPurchaseDTO.getAccount());
			UserBankCard bankCard = userBankCardR.getData();
			if (Func.isNotEmpty(bankCard)) {
				if (!userBankCardR.isSuccess()) {
					return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
				} else {
					if (!ReviewStatus.SUCCESS.getCode().equals(bankCard.getStatus())) {
						return Result.createFail(TipConstant.BANK_CARD_REVIEWING);
					}
				}
				bankName = bankCard.getBankName();
				payee = bankCard.getAccount();
				account = bankCard.getCardNo();
			} else {
				if (StringUtils.isAnyBlank(diamondPurchaseDTO.getAccount(), diamondPurchaseDTO.getPayee())) {
					return Result.createFail(TipConstant.PARAMS_EMPTY);
				}
				payee = diamondPurchaseDTO.getPayee();
				account = diamondPurchaseDTO.getAccount();
			}
		}
		Long orderId = getUnpaidConvenienceStoreRechargeRecordId(loginUserId, bank.getCardNo());
		if (orderId > 0) {
			return Result.getResponse(4, TipConstant.REMITTANCE_NO_COMPLETE, orderId);
		}
		Long userId = user.getId();
		DiamondPurchaseProduct product = diamondPurchaseProductService.getById(diamondPurchaseDTO.getId());
		if (product == null) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		if (product.getActivityId() > 0) {
			if (!diamondActivityService.checkActivityTime(product.getActivityId())) {
				return Result.getResponse(3, TipConstant.ACTIVITY_IS_OVER);
			}
		}
		String bankAccount = getFlowNo(bank, product.getPayPgp());
		if (StringUtils.isBlank(bankAccount)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		try {
			LineRechargeDTO lineRechargeDTO = new LineRechargeDTO();
			lineRechargeDTO.setAccount(diamondPurchaseDTO.getAccount());
			lineRechargeDTO.setBankId(diamondPurchaseDTO.getBankId());
			lineRechargeDTO.setPayee(diamondPurchaseDTO.getPayee());
			lineRechargeDTO.setMoney(product.getPayPgp());
			ImLineRechargeRecordVo recordVo = lineRechargeRecordService.buildLineRechargeInfo(lineRechargeDTO, bank, product.getPayPgp(), bankAccount);

			String flowNo = recordVo.getFlowNo();
			Long recordId = saveRecords(userId, product, 0L, 0, flowNo, "", PayModelEnums.虛擬賬號.getValue(),0, bank.getCardNo(), recordVo.getReceiveData());
			recordVo.setBankName(bankName);
			recordVo.setAccount(bankAccount);
			recordVo.setPayee(payee);
			recordVo.setRemittanceId(recordId);
			return Result.createSuccessData(recordVo);
		} catch (Exception e) {
			log.error("线下提交支付信息出错", e);
		}
		return Result.createFail(TipConstant.ERROR);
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

	@Override
	public Result generateLinePayOrder(Long userId, LinePaymentDTO dto) {
		DiamondPurchaseProduct product = diamondPurchaseProductService.getById(dto.getProductId());
		if (product == null) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		if (product.getActivityId() > 0) {
			if (!diamondActivityService.checkActivityTime(product.getActivityId())) {
				return Result.getResponse(3, TipConstant.ACTIVITY_IS_OVER);
			}
		}
		dto.setAmount(product.getPayPgp().intValue());
		Long bankId = dto.getBankId();
		TransferBank bank = transferBankService.getOne(Wrappers.<TransferBank>lambdaQuery().eq(TransferBank::getId, bankId).eq(TransferBank::getStatus, IsEnable.enabled.getCode()));
		if (Func.isEmpty(bank)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		BigDecimal monthRemittanceLimit = bank.getMonthRemittanceLimit();
		if (Func.isNotEmpty(monthRemittanceLimit) && monthRemittanceLimit.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal mobilePaymentUsedLimit = lineRechargeRecordService.getMobilePaymentUsedLimit(bank.getCardNo());
			if (mobilePaymentUsedLimit.compareTo(monthRemittanceLimit) >= 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
			if (mobilePaymentUsedLimit.add(product.getPayPgp()).compareTo(monthRemittanceLimit) > 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
		}
		String orderNo = IdWorker.getTimeId();
		LinePaymentRequestDTO linePaymentRequestDTO = new LinePaymentRequestDTO();
		linePaymentRequestDTO.setAmount(new BigDecimal(dto.getAmount().toString()));
		linePaymentRequestDTO.setCurrency("TWD");
		linePaymentRequestDTO.setOrderId(orderNo);
		LinePaymentRequestDTO.Packages packages = new LinePaymentRequestDTO.Packages();
		packages.setId(bankId.toString());
		packages.setAmount(new BigDecimal(dto.getAmount().toString()));
		String avatar = ParamCache.getValue(ParamConstant.DEFAULT_AVATAR);
		LinePaymentRequestDTO.Packages.Products products = new LinePaymentRequestDTO.Packages.Products();
		products.setId(product.getId() + "");
		products.setName("購買鑽石");
		products.setImageUrl(avatar);
		products.setQuantity(BigDecimal.ONE);
		products.setPrice(new BigDecimal(dto.getAmount().toString()));
		packages.setProducts(Lists.newArrayList(products));
		linePaymentRequestDTO.setPackages(Lists.newArrayList(packages));
		LinePaymentRequestDTO.RedirectUrls redirectUrls = new LinePaymentRequestDTO.RedirectUrls();
		redirectUrls.setConfirmUrl(linePayConfig.getDiamondWebCallbackUrl());
		redirectUrls.setCancelUrl(linePayConfig.getDiamondWebCallbackUrl());
		redirectUrls.setConfirmUrlType(LinePaymentRequestDTO.ConfirmUrlType.CLIENT.name());
		redirectUrls.setAppPackageName("");
		linePaymentRequestDTO.setRedirectUrls(redirectUrls);
		Result<LinePayResponseVO.Info> result = linePayApiService.generateOrders(linePaymentRequestDTO);
		if (result.isSuccess()) {
			LinePayResponseVO.Info data = result.getData();
			String transactionId = data.getTransactionId();
			saveRecords(userId,product,0L, 0, orderNo,transactionId,PayModelEnums.LINE_PAY.getValue(),0);
			return Result.data(data.getPaymentUrl());
		}
		return result;
	}

	@Override
	@Transactional
	@RedisLock(value = "LinePayDiamondOrderLock:", param = "#orderId")
	public Result linePayCallback(String orderId, String transactionId) {
		if (StringUtils.isAnyBlank(orderId, transactionId)) {
			return Result.createFail(TipConstant.PARAMS_INCORRECT);
		}
		DiamondPurchaseRecord record = getRecordByTransactionId(orderId);
		if (record == null) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (record.getStatus() == 1) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		if (!transactionId.equals(record.getPurchaseOrderNumber())) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		String status = linePayApiService.checkPaymentStatus(record.getPurchaseOrderNumber());
		LinePayPaymentStatus linePayPaymentStatus = LinePayPaymentStatus.acquireByCode(status);
		Long userId = record.getUserId();
		if (LinePayPaymentStatus.交易已被用戶取消 == linePayPaymentStatus) {
			log.info("用户：{}, 鑽石购买订单号：{}, {}", userId, orderId, linePayPaymentStatus.name());
			record.setStatus(LineRechargeStatus.CANCEL.getCode());
			record.setUpdateTime(LocalDateTime.now());
			this.updateById(record);
			return Result.createFail(TipConstant.ORDER_CANCELLED);
		}

		if (LinePayPaymentStatus.授權完成 == linePayPaymentStatus) {
			BigDecimal money = MoneyFormatUtils.moneyFormatToBigDecimal(record.getPayPgp(), 0);
			log.info("用户：{}, 鑽石购买订单号：{}, 支付金额:{}, {}", userId, orderId, money, linePayPaymentStatus.name());
			Result<LinePayResponseVO.Info> confirmOrders = linePayApiService.confirmOrders(record.getPurchaseOrderNumber(), "TWD", money);
			if (confirmOrders.isSuccess()) {
				log.info("用户：{}, 鑽石购买订单号：{}, 确认支付完成", userId, orderId);
				updateRecord(record);
				asyncTaskExecutor.execute(() -> electronInvoiceService.liveCreateInvoiceByDiamondPurchaseRecord(record));
				Map<String, Object> resultMap = new HashMap<>();
				resultMap.put("amount", record.getBuyCount());
				resultMap.put("sendCount", record.getSendCount());
				resultMap.put("money", record.getPayPgp());
				return Result.data(resultMap);
			} else {
				log.error("用户：{}, 鑽石购买订单号：{}，确认订单支付失败===={}", userId, orderId, confirmOrders.getMsg());
			}
		}

		if (LinePayPaymentStatus.付款失敗 == linePayPaymentStatus) {
			log.info("用户：{}, 鑽石购买订单号：{}, {}", userId, orderId, linePayPaymentStatus.name());
			record.setStatus(LineRechargeStatus.FILE.getCode());
			record.setUpdateTime(LocalDateTime.now());
			this.updateById(record);
			return Result.createFail(TipConstant.ORDER_PAYMENT_FAILED);
		}

		log.error("用户：{}, 鑽石购买订单号：{}，订单状态===={}", userId, orderId, Func.isNotEmpty(linePayPaymentStatus.name())?linePayPaymentStatus.name():"失败");
		return Result.createFail(TipConstant.ERROR);
	}

	@Override
	public Result generatePiPayOrder(Long userId, LinePaymentDTO dto) {
		DiamondPurchaseProduct product = diamondPurchaseProductService.getById(dto.getProductId());
		if (product == null) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		if (product.getActivityId() > 0) {
			if (!diamondActivityService.checkActivityTime(product.getActivityId())) {
				return Result.getResponse(3, TipConstant.ACTIVITY_IS_OVER);
			}
		}
		dto.setAmount(product.getPayPgp().intValue());
		Long bankId = dto.getBankId();
		TransferBank bank = transferBankService.getOne(Wrappers.<TransferBank>lambdaQuery().eq(TransferBank::getId, bankId).eq(TransferBank::getStatus, IsEnable.enabled.getCode()));
		if (Func.isEmpty(bank)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		BigDecimal monthRemittanceLimit = bank.getMonthRemittanceLimit();
		if (Func.isNotEmpty(monthRemittanceLimit) && monthRemittanceLimit.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal mobilePaymentUsedLimit = lineRechargeRecordService.getMobilePaymentUsedLimit(bank.getCardNo());
			if (mobilePaymentUsedLimit.compareTo(monthRemittanceLimit) >= 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
			if (mobilePaymentUsedLimit.add(product.getPayPgp()).compareTo(monthRemittanceLimit) > 0) {
				return Result.createFail(TipConstant.CURRENT_PAYMENT_METHOD_IS_OVER);
			}
		}
		String orderNo = IdWorker.getIdStr();
		Result generateOrders = piPayApiService.generateOrders(orderNo, "購買鑽石", dto.getAmount());
		if (generateOrders.isSuccess()) {
			saveRecords(userId,product,0L, 0, orderNo,orderNo,PayModelEnums.PI_PAY.getValue(),0);
			return Result.data(generateOrders.getData());
		}
		return generateOrders;
	}

	@Override
	@Transactional
	@RedisLock(value = "PiPayDiamondOrderLock:", param = "#piPayOrderInfoVO.order_id")
	public String piPayCallback(String notifyType, PiPayOrderInfoVO piPayOrderInfoVO) {
		try {
			String orderId = piPayOrderInfoVO.getOrder_id();
			log.info("鑽石购买PiPay回调：{}, {}", notifyType, Func.toJson(piPayOrderInfoVO));
			DiamondPurchaseRecord record = getRecordByTransactionId(orderId);
			if (record == null || record.getStatus() == 1) {
				return "success";
			}
			Long userId = record.getUserId();
			if (StringUtils.equals(notifyType, "order_expired")) {
				log.info("用户：{}, 鑽石购买PiPay订单号：{}, 订单已过期", userId, orderId);
				record.setStatus(LineRechargeStatus.CANCEL.getCode());
				record.setUpdateTime(LocalDateTime.now());
				this.updateById(record);
				return "success";
			}
			if (StringUtils.equals(notifyType, "order_failed")) {
				log.info("用户：{}, 鑽石购买PiPay订单号：{}, 失败", userId, orderId);
				record.setStatus(LineRechargeStatus.FILE.getCode());
				record.setUpdateTime(LocalDateTime.now());
				this.updateById(record);
				return "success";
			}
			if (StringUtils.equals(notifyType, "order_confirm")) {
				Result<PiPayOrderInfoVO> result = piPayApiService.queryOrder(orderId);
				if (!result.isSuccess()) {
					log.info("用户：{}, 查询鑽石购买PiPay订单号失败", userId, orderId);
					return "fail";
				}
				PiPayOrderInfoVO payOrderInfoVO = result.getData();
				if (payOrderInfoVO.getStatus().equals("F")) {
					log.info("用户：{}, 查询鑽石购买PiPay订单号：{}, 交易失败", userId, orderId);
					record.setStatus(LineRechargeStatus.FILE.getCode());
					record.setUpdateTime(LocalDateTime.now());
					this.updateById(record);
					return "success";
				}
				if (payOrderInfoVO.getStatus().equals("S")) {
					BigDecimal money = MoneyFormatUtils.moneyFormatToBigDecimal(record.getPayPgp(), 0);
					log.info("用户：{}, 鑽石购买订单号：{}, 支付金额:{}, 订单已确认", userId, orderId, money);
					updateRecord(record);
					asyncTaskExecutor.execute(() -> electronInvoiceService.liveCreateInvoiceByDiamondPurchaseRecord(record));
					return "success";
				}
			}
			return "success";
		} catch (Exception e) {
			log.error("处理PiPay回调异常:{},{}回调数据===={}", e.getMessage(), notifyType, Func.toJson(piPayOrderInfoVO));
			return "fail";
		}
	}

	@Override
	public Long saveActivityRecords(Long userId, String recordId, BigDecimal amount, Long flowId, Integer payModel, String content, String remark) {
		DiamondPurchaseRecord record = new DiamondPurchaseRecord();
		record.setUserId(userId);
		record.setFlowId(flowId);
		record.setCreateTime(LocalDateTime.now());
		record.setUpdateTime(LocalDateTime.now());
		record.setTransactionId(recordId);
		record.setPayModel(payModel);
		record.setPayMoney(BigDecimal.valueOf(0));
		record.setPayPgp(BigDecimal.valueOf(0));
		record.setPayPt(BigDecimal.valueOf(0));
		record.setAppType(0);
		record.setStatus(1);
		record.setBuyCount(0);
		record.setSendCount(amount.intValue());
		record.setDestType(0);
		record.setDescription(content);
		record.setRemark(remark);
		boolean save = this.save(record);
		if (!save) {
			log.error("用户:{} ", userId);
			throw new ServiceException("流水写入失败");
		}
		return record.getId();
	}

	@Override
	public BigDecimal countCurrentRechargeMoney(Long userId, Long activityId, LocalDateTime startTime, LocalDateTime endTime) {
		Map<String, Object> map = this.getMap(Wrappers.<DiamondPurchaseRecord>query().select("IFNULL(sum(pay_pgp),0) AS total ")
			.lambda().eq(DiamondPurchaseRecord::getUserId, userId)
				.eq(DiamondPurchaseRecord::getAppType, 1)
				.eq(DiamondPurchaseRecord::getDestType, 0)
				.eq(DiamondPurchaseRecord::getStatus, IsEnable.enabled.getCode())
				.eq(DiamondPurchaseRecord::getActivityId, activityId)
				.between(DiamondPurchaseRecord::getCreateTime, startTime, endTime));
		String total = map.getOrDefault("total", "0").toString();
		return new BigDecimal(total);
	}


	@Override
	public Long getUnpaidConvenienceStoreRechargeRecordId(Long userId, String remittanceType) {
		return this.lambdaQuery().eq(DiamondPurchaseRecord::getStatus, 0)
			.eq(DiamondPurchaseRecord::getDestType, 0)
			.eq(DiamondPurchaseRecord::getUserId, userId)
			.eq(DiamondPurchaseRecord::getPayModel, PayModelEnums.虛擬賬號.getValue())
			.eq(BankAccountType.ZXBC.getCode().equals(remittanceType), DiamondPurchaseRecord::getRemittanceType, remittanceType)
			.ne(!BankAccountType.ZXBC.getCode().equals(remittanceType), DiamondPurchaseRecord::getRemittanceType, remittanceType)
			.isNull(BankAccountType.ZXBC.getCode().equals(remittanceType), DiamondPurchaseRecord::getBill)
			.last("Limit 1").oneOpt().map(DiamondPurchaseRecord::getId).orElse(0L);
	}

	@Override
	public Result uploadBill(Long loginUserId, LineRechargeBillDTO dto) {
		Long remittanceId = dto.getRemittanceId();
		String bill = dto.getBill();
		if (Func.isBlank(bill)) {
			return Result.createFail("请上传票据");
		}
		DiamondPurchaseRecord diamondPurchaseRecord = this.lambdaQuery()
			.eq(DiamondPurchaseRecord::getUserId, loginUserId)
			.eq(DiamondPurchaseRecord::getDestType, 0)
			.eq(DiamondPurchaseRecord::getStatus, 0)
			.eq(DiamondPurchaseRecord::getPayModel, PayModelEnums.虛擬賬號.getValue())
			.eq(DiamondPurchaseRecord::getRemittanceType, BankAccountType.ZXBC.getCode())
			.eq(DiamondPurchaseRecord::getId, remittanceId).one();
		if (Func.isEmpty(diamondPurchaseRecord)) {
			return Result.createFail(TipConstant.ERROR);
		}
		diamondPurchaseRecord.setBill(bill);
		this.updateById(diamondPurchaseRecord);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "BuyDiamondCancelOrderLock:", param = "#orderId")
	public Result cancelOrder(Long loginUserId, Long orderId) {
		DiamondPurchaseRecord diamondPurchaseRecord = this.lambdaQuery()
			.eq(DiamondPurchaseRecord::getUserId, loginUserId)
			.eq(DiamondPurchaseRecord::getDestType, 0)
			.eq(DiamondPurchaseRecord::getStatus, 0)
			.eq(DiamondPurchaseRecord::getPayModel, PayModelEnums.虛擬賬號.getValue())
			.eq(DiamondPurchaseRecord::getRemittanceType, BankAccountType.ZXBC.getCode())
			.eq(DiamondPurchaseRecord::getId, orderId).one();
		if (Func.isEmpty(diamondPurchaseRecord)) {
			return Result.createFail(TipConstant.ERROR);
		}
		diamondPurchaseRecord.setUpdateTime(LocalDateTime.now());
		diamondPurchaseRecord.setStatus(LineRechargeStatus.CANCEL.getCode());
		this.updateById(diamondPurchaseRecord);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Override
	public Result viewCouponCode(Long userId, Long orderId) {
		DiamondPurchaseRecord diamondPurchaseRecord = this.lambdaQuery()
			.eq(DiamondPurchaseRecord::getUserId, userId)
			.eq(DiamondPurchaseRecord::getStatus, 0)
			.eq(DiamondPurchaseRecord::getPayModel, PayModelEnums.虛擬賬號.getValue())
			.eq(DiamondPurchaseRecord::getRemittanceType, BankAccountType.ZXBC.getCode())
			.eq(DiamondPurchaseRecord::getId, orderId).one();
		if (Objects.isNull(diamondPurchaseRecord)) {
			return Result.createFail(TipConstant.ERROR);
		}
		ExtendData extendData = diamondPurchaseRecord.getReceiveAccount();
		String flowNo = extendData.getAccount();
		return Result.createSuccessData(lineRechargeRecordService.processBarcode(flowNo));
	}
}
