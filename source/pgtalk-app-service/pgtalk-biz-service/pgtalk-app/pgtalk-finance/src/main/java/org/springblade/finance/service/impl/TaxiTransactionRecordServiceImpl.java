package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.coupon.enums.CouponStatus;
import org.springblade.coupon.feign.ICouponClient;
import org.springblade.finance.config.TaxiConfig;
import org.springblade.finance.model.dto.TaxiTransactionDTO;
import org.springblade.finance.model.vo.*;
import org.springblade.finance.service.*;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.PayAnalyzeDataDTO;
import org.springblade.im.finance.dto.PayOrderDTO;
import org.springblade.im.finance.dto.TaxiTransactionRecordDTO;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.vo.TaxiOrderVO;
import org.springblade.im.mapper.TaxiTransactionRecordMapper;
import org.springblade.im.third.cache.ThirdManagerCache;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.enums.CallbackStatus;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Base64Utils;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * <p>
 * 的士交易记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-02-01
 */
@Slf4j
@Service
public class TaxiTransactionRecordServiceImpl extends ServiceImpl<TaxiTransactionRecordMapper, TaxiTransactionRecord> implements TaxiTransactionRecordService {

    @Autowired
    private IAppUserClient appUserClient;

	@Autowired
	private WalletService walletService;

	@Autowired
	private WalletHistoryService walletHistoryService;

	@Autowired
	private ConsumerDiscountActivityService consumerDiscountActivityService;

    @Autowired
    private TaxiTransactionCallbackRecordService taxiTransactionCallbackRecordService;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

    @Autowired
    private TaxiConfig taxiConfig;

    @Autowired
    private MessageFactory msgFactory;

    @Autowired
    private ProducerManger producerManger;

	@Autowired
	private ElectronInvoiceService electronInvoiceService;

	@Autowired
	private ConsumerDiscountSettlement consumerDiscountSettlement;

	@Autowired
	private ICouponClient couponClient;

	/**
     * 生成订单
     * @param userId
     * @param qrCodeVO
     */
    private void buildOrder(Long userId, TaxiQrCodeVO qrCodeVO, MerchantManager merchantManager, TaxiTradeDataVO tradeDataVO, BigDecimal realMoney, BigDecimal discount) {
        String id = IdWorker.getIdStr();

        TaxiTransactionRecord taxiTransactionRecord = new TaxiTransactionRecord();
        taxiTransactionRecord.setId(id);
        taxiTransactionRecord.setUserId(userId);
        taxiTransactionRecord.setCompanyId(qrCodeVO.getCompanyID());
        taxiTransactionRecord.setTransactionId(qrCodeVO.getSn());
        taxiTransactionRecord.setPayment(qrCodeVO.getPayment());
        taxiTransactionRecord.setMission(qrCodeVO.getMission());
        taxiTransactionRecord.setTeamNumber(qrCodeVO.getTeam_number());
        taxiTransactionRecord.setPayStatus(PayStatus.NO_PAY.getCode());
        taxiTransactionRecord.setBusinessId(merchantManager.getUserId());
        taxiTransactionRecord.setMchId(merchantManager.getMchId());
        taxiTransactionRecord.setRealMoney(realMoney);
        taxiTransactionRecord.setDiscount(discount);
		LocalDateTime now = LocalDateTime.now();
		taxiTransactionRecord.setCreateTime(now);
		taxiTransactionRecord.setUpdateTime(now);
        if (Objects.nonNull(tradeDataVO)) {
            taxiTransactionRecord.setPlateNumber(tradeDataVO.getPlateNumber());
            taxiTransactionRecord.setDriverName(tradeDataVO.getDriverName());
        }
        this.save(taxiTransactionRecord);
    }

    /**
     * 获取的士交易记录
     * @param transactionId
     * @param userId
     * @return
     */
	@Override
    public TaxiTransactionRecord getTaxiTransactionRecord(Long userId, String transactionId) {
        return this.lambdaQuery()
                .eq(TaxiTransactionRecord::getTransactionId, transactionId)
                .eq(TaxiTransactionRecord::getUserId, userId)
                .one();
    }

    /**
     * 解析订单
     * @param user
     * @param dto
     * @return
     */
    @Override
    public Result analyzeData(ImUser user, PayAnalyzeDataDTO dto) {
        String data = dto.getData();
        if (!StringUtils.startsWith(data, taxiConfig.getQrCodeUrl())) {
            return Result.createFail(TipConstant.QRCODE_RESOLVE_ERROR);
        }
        String[] split = StringUtils.split(data, "?");
        if (split.length < 2) {
            return Result.createFail(TipConstant.QRCODE_RESOLVE_ERROR);
        }
        String sysConfig = ParamCache.getValue(SysConfigEnum.台湾巴士商户号.getCode());
        if (Func.isBlank(sysConfig)) {
            return Result.createFail(TipConstant.CONFIGURATION_ERROR);
        }
		MerchantManager merchantManager = ThirdManagerCache.getMerchantManager(sysConfig); //獲取商戶id
		if (Objects.isNull(merchantManager)) {
            return Result.createFail(PayStatusCodeEnum.MCH_NOT_EXISTS.getMessage());
        }
        String base64Str = split[1];
        String jsonApiResult;
        TaxiQrCodeVO qrCodeVO;
        try {
            base64Str = URLDecoder.decode(base64Str, "UTF-8").replaceAll("\n", "").replaceAll("/r", "");
            byte[] decode = Base64Utils.decodeFromString(base64Str);
            jsonApiResult = new String(decode, "UTF-8");
            qrCodeVO = JSONObject.parseObject(jsonApiResult, TaxiQrCodeVO.class);
        } catch (Exception e) {
            log.error("二维码解析错误：{}",e.getMessage(), e);
            return Result.createFail(TipConstant.QRCODE_RESOLVE_ERROR);
        }
        BigDecimal realMoney, discount, payment;
        TaxiTransactionRecord taxiTransactionRecord = getTaxiTransactionRecord(user.getId(), qrCodeVO.getSn());
        if (Objects.nonNull(taxiTransactionRecord)) {
            realMoney = taxiTransactionRecord.getRealMoney();
            payment = taxiTransactionRecord.getPayment();
            discount = taxiTransactionRecord.getDiscount();
            if (PayStatus.SUCCESS.getCode() == taxiTransactionRecord.getPayStatus()) {
                return Result.createFail(TipConstant.ORDER_HAS_BEEN_PAID_SUCCESSFULLY);
            }
			if (PayStatus.NO_PAY.getCode() != taxiTransactionRecord.getPayStatus()) {
				return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
			}
        } else {
            boolean isRecommend;
            if (Objects.nonNull(user.getRecommandUserId()) && user.getRecommandUserId().equals(merchantManager.getUserId())) {
                isRecommend = true;
            } else {
                isRecommend = false;
            }
            payment = qrCodeVO.getPayment();

            // 消费活动
            realMoney = consumerDiscountActivityService.getDiscountMoney(user.getId(), merchantManager.getUserId(), payment, isRecommend);

            // 优惠金额
            discount = MoneyFormatUtils.sub(payment, realMoney, MoneyFormatUtils.DEF_DIV_SCALE);

            // 获取二维码信息
            /*TaxiTradeDataVO tradeDataVO = null;
            try {
                tradeDataVO = getTransDataByQR(qrCodeVO.getSn(), qrCodeVO.getMission(), qrCodeVO.getTeam_number());
            } catch (IOException e) {
                log.error("获取二维码详情失败:" + e.getMessage(), e);
            }*/
            // 生成待支付订单
//            buildOrder(user.getId(), qrCodeVO, merchantManager, tradeDataVO, realMoney, discount);
            buildOrder(user.getId(), qrCodeVO, merchantManager, null, realMoney, discount);
        }
        TaxiOrderVO orderVO = new TaxiOrderVO();
        orderVO.setTotal(MoneyFormatUtils.toString(realMoney));
        orderVO.setDiscount(MoneyFormatUtils.toString(discount));
        orderVO.setPayment(MoneyFormatUtils.toString(payment));
        orderVO.setOutTradeNo(qrCodeVO.getSn());
        orderVO.setName(merchantManager.getName());
        orderVO.setUserId(merchantManager.getUserId());
        orderVO.setDescription("車資");
        Map<String, Object> map = Maps.newHashMap();
        map.put("order", orderVO);
        return Result.createSuccessData(map);
    }

    @Override
	@GlobalTransactional
	public Result payOrder(ImUser user, PayOrderDTO dto) {
		Long userId = user.getId();
		String outTradeNo = dto.getOutTradeNo();
		String payPwd = dto.getPayPwd();
		if (StringUtils.isBlank(payPwd)) {
			return Result.createFail(TipConstant.PAY_PWD_INCORRECT); //安全密碼驗證失敗
		}

		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}

		TaxiTransactionRecord taxiTransactionRecord = getTaxiTransactionRecord(user.getId(), outTradeNo);
		if (Objects.isNull(taxiTransactionRecord)) {
			return Result.createFail("訂單不存在");
		}

		if (PayStatus.SUCCESS.getCode() == taxiTransactionRecord.getPayStatus()) {
			return Result.createFail("訂單已付款,请勿重复操作");
		}

		if (PayStatus.NO_PAY.getCode() != taxiTransactionRecord.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}

		MerchantManager merchantManager = ThirdManagerCache.getMerchantManager(taxiTransactionRecord.getMchId());
		if (Objects.isNull(merchantManager)) {
			return Result.createFail("商戶號不存在");
		}
		//使用PT
		R<DiscountActivityPayBO> calculateDiscountDeduction = consumerDiscountSettlement.calculateDiscountDeduction(userId, taxiTransactionRecord.getBusinessId(), taxiTransactionRecord.getPayment(), dto.getUsePt(), OrderType.Taxi.getCode(), dto.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal payment = discountActivityPayBO.getRealMoney();  //交易支付金额
		if (payment.compareTo(BigDecimal.ZERO) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		if (!walletService.validateBalance(userId, payment)) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		walletService.updateWallet(userId, payment, -1, WalletAccountEnum.普通账户);
		// 保存到交易记录
		WalletHistory userHistory = new WalletHistory();
		userHistory.setAmount(discountActivityPayBO.getRealMoney());
		userHistory.setDestId(merchantManager.getUserId());
		userHistory.setMoneyDirect(-1);
		userHistory.setDestType(IMConstants.MSG_FROM_P2P);
		userHistory.setMoneyType(MoneyTypeEnum.PG支付出款.getCode());
		userHistory.setOccurTime(System.currentTimeMillis());
		userHistory.setUserId(userId);
		userHistory.setExtendData(taxiTransactionRecord.getId());
		userHistory.setContent("車資");
		userHistory.setRemark("車資");
		walletHistoryService.save(userHistory);

		TaxiTransactionRecordDTO taxiTransactionRecordDTO = BeanUtil.copy(taxiTransactionRecord,TaxiTransactionRecordDTO.class);
		taxiTransactionRecordDTO.setExtendData(Func.toJson(discountActivityPayBO));
		Map<String, Object> resultMap = taxiPaySuccess(MoneyTypeEnum.PG支付入款.getCode(), PayType.PGP.getCode(), false, taxiTransactionRecordDTO);
		return Result.createSuccessData(Kv.create().set("order", resultMap));
    }


	@Override
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> taxiPaySuccess(Integer moneyType, Integer payType, boolean createInvoice, TaxiTransactionRecordDTO taxiTransactionRecord) {
		BigDecimal payment = taxiTransactionRecord.getPayment();  //交易金額
		Long businessId = taxiTransactionRecord.getBusinessId();    //商戶id
		Long userId = taxiTransactionRecord.getUserId();			//用戶id
		String transactionId = taxiTransactionRecord.getTransactionId();   //流水號
		DiscountActivityPayBO taxiCodePayBO = JSON.parseObject(taxiTransactionRecord.getExtendData(), DiscountActivityPayBO.class);
		BigDecimal amount = taxiCodePayBO.getAmount();

		if (taxiCodePayBO.getPtDiscountMoney().compareTo(BigDecimal.ZERO)>0){
			//付款人保存pt記錄
			saveFromAndUpdatePtWalletHistory(userId,businessId,amount, taxiCodePayBO.getUserPayAfterDiscount(), taxiCodePayBO.getPtDiscountMoney());
		}

		// 商家PGP入帳流水
		String taxiBuyRecordId = taxiTransactionRecord.getId();

		// 支付成功
		saveOrUpdateTaxiBuyRecord(taxiCodePayBO, taxiTransactionRecord, payType);

		// 商家
		int updateWallet = walletService.updateWallet(businessId, payment, 1, WalletAccountEnum.商家账户); //更新錢包
		if (updateWallet >0){
			// 保存到交易记录
			WalletHistory history = new WalletHistory();
			history.setAmount(payment);
			history.setDestId(userId);
			history.setMoneyDirect(1);
			history.setDestType(IMConstants.MSG_FROM_P2P);
			history.setMoneyType(moneyType);
			history.setOccurTime(System.currentTimeMillis());
			history.setUserId(businessId);
			history.setExtendData(taxiTransactionRecord.getId());
			history.setContent("車資");
			history.setRemark("車資");
			history.setWalletType(WalletAccountEnum.商家账户.getCode());
			String businessRemark = "訂單金額: %s, 商家提供優惠金額: %s, PT活動商家優惠金額: %s";
			history.setRemark(String.format(businessRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(taxiCodePayBO.getMerchantBearMoney()), MoneyFormatUtils.toString(taxiCodePayBO.getPtMerchantBearMoney())));
			history.setExtendData(taxiBuyRecordId);
			walletHistoryService.save(history);
		}
		//折扣活动
		BigDecimal companyBearMoney = taxiCodePayBO.getCompanyBearMoney();  //优惠公司承擔
		BigDecimal discountMoney = taxiCodePayBO.getDiscountMoney();  	//用戶折扣金額
		BigDecimal userPayAfterDiscount = taxiCodePayBO.getUserPayAfterDiscount();	//用户折扣后支付金额
		//PT活动
		BigDecimal ptCompanyBearMoney = taxiCodePayBO.getPtCompanyBearMoney();	//公司承担
		BigDecimal ptDiscountMoney = taxiCodePayBO.getPtDiscountMoney();	//用户折扣PT金额
//		BigDecimal ptMerchantBearMoney = taxiCodePayBO.getPtMerchantBearMoney(); //商家承担

		//公司承担优惠金额
		if (companyBearMoney.compareTo(BigDecimal.ZERO)>0){
			WalletHistory taxiHistory = new WalletHistory();
			taxiHistory.setAmount(companyBearMoney);
			taxiHistory.setDestId(userId);
			taxiHistory.setMoneyDirect(1);
			taxiHistory.setDestType(IMConstants.MSG_FROM_P2P);
			taxiHistory.setMoneyType(MoneyTypeEnum.公司承担折扣金额.getCode());
			taxiHistory.setOccurTime(System.currentTimeMillis());  //獲取當前時間
			taxiHistory.setUserId(businessId);
			taxiHistory.setContent(MoneyTypeEnum.公司承担折扣金额.getValue());
			String fromRemark = "訂單金額: %s, 折扣金額: %s";
			taxiHistory.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(discountMoney)));
			taxiHistory.setExtendData(taxiBuyRecordId);
			taxiHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
			walletHistoryService.save(taxiHistory);
		}
		//公司承担pt抵扣的金额
		if (ptCompanyBearMoney.compareTo(BigDecimal.ZERO)>0){
			WalletHistory taxiHistory = new WalletHistory();
			taxiHistory.setAmount(ptCompanyBearMoney);
			taxiHistory.setDestId(userId);  //交易對象
			taxiHistory.setMoneyDirect(1);
			taxiHistory.setDestType(IMConstants.MSG_FROM_P2P);
			taxiHistory.setMoneyType(MoneyTypeEnum.PT公司承擔金額.getCode());
			taxiHistory.setOccurTime(System.currentTimeMillis());  //獲取當前時間
			taxiHistory.setUserId(businessId);
			taxiHistory.setContent(MoneyTypeEnum.PT公司承擔金額.getValue());
			String fromRemark = "訂單金額: %s, 折扣活動後訂單金額: %s, PT折扣金額: %s";
			taxiHistory.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(userPayAfterDiscount), MoneyFormatUtils.toString(ptDiscountMoney)));
			taxiHistory.setExtendData(taxiBuyRecordId);
			taxiHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
			walletHistoryService.save(taxiHistory);
		}

		if (Func.isNotBlank(taxiTransactionRecord.getCouponId())) {
			couponClient.updateUserCouponStatus(userId, taxiTransactionRecord.getCouponId(), CouponStatus.USED.getCode(), OrderType.Taxi.getCode(), taxiTransactionRecord.getId());
		}

		asyncTaskExecutor.execute(() -> {
			callback(userId, taxiTransactionRecord);
			try {
				if (createInvoice) {
					electronInvoiceService.createInvoice(userId, taxiTransactionRecord.getId(), OrderType.Taxi.getCode(), taxiTransactionRecord.getRealMoney());
				}
			} catch (Exception e) {
				log.error("生成发票失败:{}", e.getMessage(), e);
			}
		});

		//消費通知
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg =  msgFactory.consumeNotice(user, 0,taxiTransactionRecord.getRealMoney(),payType, ptDiscountMoney);
		producerManger.sendForwardAndStoreMsg(msg, userId);

		Map<String, Object> order = Maps.newHashMap();
		order.put("orderNo", transactionId);
//                resultMap.put("driverName", taxiTransactionRecord.getDriverName());
//                resultMap.put("plateNumber", taxiTransactionRecord.getPlateNumber());
		order.put("payment", MoneyFormatUtils.toString(taxiTransactionRecord.getPayment()));
		order.put("discount", MoneyFormatUtils.toString(taxiTransactionRecord.getDiscount()));
		order.put("realMoney", MoneyFormatUtils.toString(taxiTransactionRecord.getRealMoney()));
		order.put("ptDiscountMoney",MoneyFormatUtils.toString(taxiTransactionRecord.getPtDiscountMoney()));
		order.put("couponDiscountMoney",MoneyFormatUtils.toString(taxiTransactionRecord.getCouponDiscountMoney()));
		order.put("teamNumber", taxiTransactionRecord.getTeamNumber());
		order.put("payTime", taxiTransactionRecord.getPayTime());
		order.put("mission", taxiTransactionRecord.getMission());

		return order;
	}

	//用戶PT交易流水
	private void saveFromAndUpdatePtWalletHistory(Long userId,Long businessId,BigDecimal amount, BigDecimal userPayAfterDiscount, BigDecimal ptDiscountMoney) {
		WalletHistory taxiWalletHis = new WalletHistory();
		taxiWalletHis.setUserId(userId);
		taxiWalletHis.setDestId(businessId);
		taxiWalletHis.setMoneyType(MoneyTypeEnum.掃碼付PT數量給商家.getCode());
		taxiWalletHis.setAmount(ptDiscountMoney);    //PT折扣金额
		taxiWalletHis.setDestType(IMConstants.MSG_FROM_P2P);
		taxiWalletHis.setMoneyDirect(-1);
		taxiWalletHis.setContent("車資");
		taxiWalletHis.setOccurTime(System.currentTimeMillis());   //更新時間
		taxiWalletHis.setWalletType(WalletAccountEnum.PT账户.getCode());
		String fromRemark = "訂單金額: %s,商家優惠折扣後金額: %s,PT折扣金額: %s";
		//优惠折扣活动后用户给支付金额 userPayAfterDiscount
		taxiWalletHis.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount),MoneyFormatUtils.toString(userPayAfterDiscount),MoneyFormatUtils.toString(ptDiscountMoney)));
		walletHistoryService.save(taxiWalletHis);
		// 付款人，更新wallet
		walletService.updateWallet(userId, ptDiscountMoney, -1, WalletAccountEnum.PT账户);
	}

	/**
	 * 回调
	 * @param userId
	 * @param taxiTransactionRecord
	 */
	@Override
	public void callback(Long userId, TaxiTransactionRecord taxiTransactionRecord) {
		String transactionRecordId = taxiTransactionRecord.getId();
		TaxiTransactionDTO taxiTransactionDTO = new TaxiTransactionDTO();
		taxiTransactionDTO.setTRANSACTION_NO(taxiTransactionRecord.getId());
		taxiTransactionDTO.setRESULT(1);
		taxiTransactionDTO.setPAY_TYPE(39);
		taxiTransactionDTO.setAMOUNT(taxiTransactionRecord.getPayment().intValue());
		taxiTransactionDTO.setMEM_NO(taxiTransactionRecord.getTeamNumber());
		taxiTransactionDTO.setACCOUNT(userId.toString());
		taxiTransactionDTO.setTIME_STAMP(System.currentTimeMillis() / 1000 + "");
		taxiTransactionDTO.setCODE("0000");
		taxiTransactionDTO.setMESSAGE("成功");
		taxiTransactionDTO.setReserve1(taxiTransactionRecord.getTransactionId());
		taxiTransactionDTO.setCS("");
		taxiTransactionDTO.setNOTIFICATION_MODE("0");
		taxiTransactionDTO.setCaller(IMConstants.ROBOT_NAME);
		taxiTransactionDTO.setJobID(taxiTransactionRecord.getMission());

		TaxiResultVO request = new TaxiResultVO();
		request.setENCRYPTION(0);
		request.setFORMAT(1);
		request.setVAUCHER("PGTalk");
		request.setDATA(new Gson().toJson(taxiTransactionDTO));

		String requestJson = new Gson().toJson(request);
		Optional<String> response = insertTransaction(transactionRecordId, requestJson);
		if (response.isPresent()) {
			TaxiResultVO taxiResultVO = JSONObject.parseObject(response.get(), TaxiResultVO.class);
			TaxiTransactionResultVO resultVO = JSONObject.parseObject(taxiResultVO.getDATA(), TaxiTransactionResultVO.class);
			// 保存回调记录
			taxiTransactionCallbackRecordService.saveCallbackRecord(transactionRecordId, requestJson, response.get());
			if (resultVO.getRESULT() == 1) {
				log.info("调用ITC新增交易记录成功: {}", resultVO.getID());
				taxiTransactionRecord.setOrderNo(resultVO.getID());
				taxiTransactionRecord.setCallbackStatus(CallbackStatus.SUCCESS.getCode());
				taxiTransactionRecord.setCallbackTime(LocalDateTime.now());
				this.updateById(taxiTransactionRecord);
			} else {
				log.error("调用ITC新增交易记录失败: {}", resultVO.getREASON());
			}
		}
	}

	public void saveOrUpdateTaxiBuyRecord(DiscountActivityPayBO discountActivityPayBO, TaxiTransactionRecord taxiTransactionRecord, Integer payType) {
		//保存消費記錄
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();  //用户实际支付金额
		taxiTransactionRecord.setRealMoney(realMoney); //实际支付金额

		// 優惠券折扣
		taxiTransactionRecord.setCouponId(discountActivityPayBO.getCouponId());
		taxiTransactionRecord.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		taxiTransactionRecord.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		taxiTransactionRecord.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());

		// 优惠折扣活动
		taxiTransactionRecord.setDiscount(discountActivityPayBO.getDiscountMoney());  //用户折扣金额
		taxiTransactionRecord.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());  //公司承担
		taxiTransactionRecord.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());	//商家承担
		taxiTransactionRecord.setUserPayAfterDiscount(discountActivityPayBO.getUserPayAfterDiscount());	 //用户折扣后支付金额
		taxiTransactionRecord.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());  //商家折扣后到賬

		//PT活動
		taxiTransactionRecord.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());   //用户折扣PT金额
		taxiTransactionRecord.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());  //商家承担
		taxiTransactionRecord.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney()); //平台承担
		taxiTransactionRecord.setRealMoney(discountActivityPayBO.getRealMoney());	//用户实际支付金额
		taxiTransactionRecord.setMerchantRealMoney(realMoney.subtract(discountActivityPayBO.getPtMerchantBearMoney()));  // 商家实际到账金额 优惠活动后价格减平臺承担PT金额
		taxiTransactionRecord.setPayType(payType);
		LocalDateTime now = LocalDateTime.now();
		taxiTransactionRecord.setUpdateTime(now);
		// 标记支付成功
		taxiTransactionRecord.setPayTime(now);
		taxiTransactionRecord.setPayStatus(PayStatus.SUCCESS.getCode());
		this.updateById(taxiTransactionRecord);
	}

	/**
	 * 调用ITC新增交易记录
	 */
	public Optional<String> insertTransaction(String orderNo, String json) {
		HttpRequest httpRequest = HttpRequest.post(taxiConfig.getRequestUrl().concat("/InsertTransaction"));
		return httpRequest
			.disableSslValidation()
			.bodyString(json)
			.execute()
			.onFailed(((request, e) -> {
				log.error("调用ITC新增交易记录请求失败: {}", e.getMessage(), e);
				taxiTransactionCallbackRecordService.saveCallbackRecord(orderNo, json, e.getMessage());
			}))
			.onSuccessOpt(ResponseSpec::asString);
	}

    /**
     * 通过二维码获取信息
     */
    private TaxiTradeDataVO getTransDataByQR(String qrSn, String jobId, String memNo) throws IOException {
        Map<String, Object> params = Maps.newHashMap();
        params.put("QRSN", qrSn);
        params.put("JobID", jobId);
        params.put("MemNo", memNo);
        String uuid = StringUtil.randomUUID();
        params.put("rd", uuid);
        String checkSalt = uuid.toUpperCase() + "@@" + qrSn + "taxi";
        params.put("cs", DigestUtil.md5Hex(checkSalt));
        String response = HttpRequest.post(taxiConfig.getRequestUrl().concat("/GetTransDataByQR")).disableSslValidation().bodyString(new Gson().toJson(params)).execute().asString();
        if (StringUtils.isNotBlank(response)) {
            TaxiTradeResultVO taxiTradeApiResultVO = JSONObject.parseObject(response, TaxiTradeResultVO.class);
            List<TaxiTradeDataVO> data = taxiTradeApiResultVO.getTransData();
            if (data.size() > 0) {
                return data.get(0);
            }
        }
        return null;
    }

    public static void main(String[] args) {
		Map<String, Object> params = Maps.newHashMap();
		params.put("QRSN", "SA601cc6b6_99766");
		params.put("JobID", "");
		params.put("MemNo", "99766");
		String uuid = StringUtil.randomUUID();
		params.put("rd", uuid);
		String checkSalt = uuid.toUpperCase() + "@@" + "SA601cc6b6_99766" + "taxi";
		params.put("cs", DigestUtil.md5Hex(checkSalt));
		String response = HttpUtil.postJson("https://itctest.to-life.com.tw:44380/taxi-itc/api/GetTransDataByQR", new Gson().toJson(params));
		if (StringUtils.isNotBlank(response)) {
			TaxiTradeResultVO taxiTradeApiResultVO = JSONObject.parseObject(response, TaxiTradeResultVO.class);
			List<TaxiTradeDataVO> data = taxiTradeApiResultVO.getTransData();
			if (data.size() > 0) {
				System.out.println(JSONObject.toJSONString(data.get(0)));
			}
			System.out.println(taxiTradeApiResultVO.getRmsg());
		}
	}
}
