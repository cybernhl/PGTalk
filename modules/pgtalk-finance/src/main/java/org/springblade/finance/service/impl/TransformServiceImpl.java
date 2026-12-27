package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.enums.OrderType;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.enums.CouponStatus;
import org.springblade.coupon.feign.ICouponClient;
import org.springblade.finance.model.constants.FinaceConstants;
import org.springblade.finance.sender.FanoutSender;
import org.springblade.finance.service.ConsumerTransferRecordService;
import org.springblade.finance.service.TransformService;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.finance.service.WalletService;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountDealsTransactionDTO;
import org.springblade.im.finance.entity.ConsumerPresentationRecordActivity;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.entity.Transform;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.OrderStatus;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.group.entity.Group;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.mapper.TransformMapper;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Slf4j
@Service
public class TransformServiceImpl extends ServiceImpl<TransformMapper, Transform> implements TransformService {
	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private WalletService walletService;
	@Autowired
	private WalletHistoryService walletHistoryService;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private IGroupClient groupClient;
	@Autowired
	private IFriendClient friendClient;
	@Autowired
	private ConsumerTransferRecordService consumerTransferRecordService;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private ICouponClient couponClient;
	@Autowired
	private ConsumerDiscountSettlement consumerDiscountSettlement;

	public static final int TRANSFORM_TIME_OUT = 1000 * 24 * 60 * 60;//	1000*24*60*60


	@Override
	public Result createReceipt(ImUser user, BigDecimal amount) {
		amount = MoneyFormatUtils.moneyFormatToBigDecimal(amount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (BigDecimal.ZERO.compareTo(amount) > 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		String name = user.getName();

		String headUrl = user.getHeadUrl();

		Long businessId = 0L;

		Business business = PGTalkUserCache.getBusiness(user.getId());
		if (Func.isNotEmpty(business)) {
			businessId = business.getId();
			name = business.getNickName();
			headUrl = business.getAvatar();
		}
		HashMap<String, Object> data = new HashMap<String, Object>();
		data.put("receiptId", user.getId());
		data.put("businessId", businessId);
		data.put("qrcodeType", 1);
		data.put("receiptName", name);
		data.put("receiptHeadUrl", headUrl);
		data.put("amount", MoneyFormatUtils.toString(amount));
		return Result.createSuccessData(data);
	}

	@Override
	public Result createPayment(ImUser user, BigDecimal amount) {
		amount = MoneyFormatUtils.moneyFormatToBigDecimal(amount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (BigDecimal.ZERO.compareTo(amount) > 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		String name = user.getName();
		String headUrl = user.getHeadUrl();
		Long businessId = 0L;
		Business business = PGTalkUserCache.getBusiness(user.getId());
		if (Func.isNotEmpty(business)) {
			businessId = business.getId();
			name = business.getNickName();
			headUrl = business.getAvatar();
		}
		HashMap<String, Object> data = new HashMap<String, Object>();
		data.put("paymentId", user.getId());
		data.put("businessId", businessId);
		data.put("qrcodeType", 2);
		data.put("paymentName", name);
		data.put("paymentHeadUrl", headUrl);
		data.put("amount", MoneyFormatUtils.toString(amount));
		return Result.createSuccessData(data);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "TransferLock:", param = "#user.id")
	public Result createTransfer(ImUser user, String msg, BigDecimal amount, long destId, String payPwd, long groupId) {
		Long userId = user.getId();
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		amount = MoneyFormatUtils.moneyFormatToBigDecimal(amount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (BigDecimal.ZERO.compareTo(amount) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		if (!walletService.validateBalance(userId, amount)) {
			return Result.getResponse(3, "{\"info\":\"" + TipConstant.BALANCE_NOT_ENOUGH + "\"}");
		}
		ImUser imUser = PGTalkUserCache.getImUser(destId);
		if (Func.isEmpty(imUser)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		if (StringUtils.isBlank(String.valueOf(groupId)) || groupId == 0) {
			Transform trans = createTransferBySingle(userId, imUser, amount, msg);
			// 通知好友有转账信息
			ImMessage imMsg = msgFactory.transferNotice(trans.getId(), userId, destId, msg, trans.getAmount(), user);
			producerManger.sendForwardAndStoreMsg(imMsg, destId);
			return Result.createSuccessData(trans);
		} else {
			R<Group> group = groupClient.getGroupById(groupId);
			if (!group.isSuccess()) {
				return Result.getResponse(4, "{\"info\":\"" + TipConstant.GROUP_INFO_ERROR + "\"}");
			}
			if (userId == destId) {
				return Result.createFail(TipConstant.CAN_T_SET_YOURSELF);
			}
			Transform trans = createTransferByGroup(userId, imUser, amount, msg, groupId);
			ImMessage imMsg = msgFactory.transferNotice(trans.getId(), userId, destId, msg, trans.getAmount(), groupId, user);

			//	通知群成员有转账消息
			producerManger.sendForwardAndStoreMsg(imMsg, groupId, IMConstants.MSG_FROM_GROUP);
			return Result.createSuccessData(trans);
		}
	}

	@Override
	public Result createTransferNew(ImUser user, String msg, BigDecimal amount, long destId, String payPwd, long groupId, String version) {
		amount = MoneyFormatUtils.moneyFormatToBigDecimal(amount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (BigDecimal.ZERO.compareTo(amount) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		Long userId = user.getId();
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		if (!walletService.validateBalance(userId, amount)) {
			return Result.getResponse(3, "{\"info\":\"" + TipConstant.BALANCE_NOT_ENOUGH + "\"}");
		}
		ImUser imUser = PGTalkUserCache.getImUser(destId);
		if (Func.isEmpty(imUser)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		if (StringUtils.isBlank(String.valueOf(groupId)) || groupId == 0) {
			Transform trans = createTransferBySingle(userId, imUser, amount, msg);
			// 通知好友有转账信息
			ImMessage imMsg = msgFactory.transferNotice(trans.getId(), userId, destId, msg, trans.getAmount(), user);
			if (StringUtils.isBlank(version)) {
				producerManger.sendForwardAndStoreMsg(imMsg, destId);
			}
			HashMap<String, Object> transMap = JSONObject.parseObject(JSONObject.toJSONString(trans, SerializerFeature.WriteNullStringAsEmpty), HashMap.class);
			transMap.put("msgObj", imMsg);
			return Result.createSuccessData(transMap);
		} else {
			R<Group> group = groupClient.getGroupById(groupId);
			if (!group.isSuccess()) {
				return Result.getResponse(4, "{\"info\":\"" + TipConstant.GROUP_INFO_ERROR + "\"}");
			}
			if (userId == destId) {
				return Result.createFail(TipConstant.CAN_T_SET_YOURSELF);
			}
			Transform trans = createTransferByGroup(userId, imUser, amount, msg, groupId);
			ImMessage imMsg = msgFactory.transferNotice(trans.getId(), userId, destId, msg, trans.getAmount(), groupId, user);
			//	通知群成员有转账消息
			if (StringUtils.isBlank(version)) {
				producerManger.sendForwardAndStoreMsg(imMsg, groupId, IMConstants.MSG_FROM_GROUP);
			}
			HashMap<String, Object> transMap = JSONObject.parseObject(JSONObject.toJSONString(trans, SerializerFeature.WriteNullStringAsEmpty), HashMap.class);
			transMap.put("msgObj", imMsg);
			return Result.createSuccessData(transMap);
		}
	}

	/**
	 * 开始转账
	 *
	 * @param userId
	 * @param destUser
	 * @param amount
	 * @param msg
	 * @return
	 */
	public Transform createTransferBySingle(long userId, ImUser destUser, BigDecimal amount, String msg) {
		Transform trans = new Transform();
		trans.setAmount(amount);
		trans.setDestId(destUser.getId());
		trans.setMsg(msg);
		trans.setSendTime(System.currentTimeMillis());
		trans.setStatus(1);
		trans.setUserId(userId);
		save(trans);

		// 保存到交易记录
		WalletHistory walletHis = new WalletHistory();
		walletHis.setAmount(amount);
		walletHis.setDestId(destUser.getId());
		walletHis.setDestType(IMConstants.MSG_FROM_P2P);
		walletHis.setMoneyDirect(-1);
		walletHis.setMoneyType(MoneyTypeEnum.FZZ.getCode());
		walletHis.setOccurTime(System.currentTimeMillis());
		walletHis.setUserId(userId);
		walletHis.setContent(destUser.getName());
		walletHis.setRemark(destUser.getName());
		walletHis.setExtendData(trans.getId().toString());
		walletHistoryService.save(walletHis);

		// 更新wallet
		walletService.updateWallet(userId, amount, -1, WalletAccountEnum.普通账户);
		return trans;
	}

	/**
	 * 开始群组转账
	 *
	 * @param userId
	 * @param destUser
	 * @param amount
	 * @param msg
	 * @return
	 * @throws IOException
	 */
	public Transform createTransferByGroup(long userId, ImUser destUser, BigDecimal amount, String msg, long groupId) {
		Transform trans = new Transform();
		trans.setAmount(amount);
		trans.setDestId(destUser.getId());
		trans.setMsg(msg);
		trans.setSendTime(System.currentTimeMillis());
		trans.setStatus(1);
		trans.setUserId(userId);
		trans.setGroupId(groupId);
		save(trans);

		// 保存到交易记录
		WalletHistory walletHis = new WalletHistory();
		walletHis.setAmount(amount);
		walletHis.setDestId(destUser.getId());
		walletHis.setDestType(IMConstants.MSG_FROM_GROUP);
		walletHis.setMoneyDirect(-1);
		walletHis.setMoneyType(MoneyTypeEnum.FZZ.getCode());
		walletHis.setOccurTime(System.currentTimeMillis());
		walletHis.setUserId(userId);
		walletHis.setContent(destUser.getName());
		walletHis.setRemark(destUser.getName());
		walletHis.setExtendData(trans.getId().toString());
		walletHistoryService.save(walletHis);
		// 更新wallet
		walletService.updateWallet(userId, amount, -1, WalletAccountEnum.普通账户);
		return trans;
	}

	private boolean updateConfirmTransfer(Long id, Long userId, Integer status) {
		return this.lambdaUpdate()
			.set(Transform::getConfirmTime, System.currentTimeMillis())
			.set(Transform::getStatus, status)
			.eq(Transform::getId, id)
			.eq(Transform::getDestId, userId).update();
	}

	private boolean updateTransfer(long id, Integer status) {
		return this.lambdaUpdate()
			.set(Transform::getStatus, status)
			.eq(Transform::getId, id)
			.update();
	}

	@Override
	@RedisLock(value = "TransferLock:", param = "#transId")
	public Result confirmTransfer(Long userId, long transId, String version) {
		try {
			Transform transform = getById(transId);
			ImUser fromUser = PGTalkUserCache.getImUser(transform.getUserId());
			if (transform != null && transform.getStatus() == FinaceConstants.TRANS_PENDING) {
				boolean confirmTransfer = updateConfirmTransfer(transId, userId, 2);
				if (confirmTransfer) {
					// 保存到交易记录
					WalletHistory walletHis = new WalletHistory();
					walletHis.setAmount(transform.getAmount());
					walletHis.setDestId(transform.getUserId());
					walletHis.setDestType(IMConstants.MSG_FROM_P2P);
					walletHis.setMoneyDirect(1);
					walletHis.setMoneyType(MoneyTypeEnum.SZZ.getCode());
					walletHis.setOccurTime(System.currentTimeMillis());
					walletHis.setUserId(userId);
					walletHis.setContent(fromUser.getName());
					walletHis.setRemark(fromUser.getName());
					walletHis.setExtendData(transform.getId().toString());
					walletHistoryService.save(walletHis);

					// 更新wallet
					walletService.updateWallet(userId, transform.getAmount(), 1, WalletAccountEnum.普通账户);

					ImMessage msg = null;
					// 通知好友 ，已收钱
					ImUser imUser = PGTalkUserCache.getImUser(transform.getDestId());
					if (transform.getGroupId() == 0) {
						msg = msgFactory.transferRecNoticeBySingle(transform, imUser);
						if (StringUtils.isBlank(version)) {
							producerManger.sendForwardAndStoreMsg(msg, transform.getUserId());
						}
					} else {
						msg = msgFactory.transferRecNoticeByGroup(transform, imUser);
						if (StringUtils.isBlank(version)) {
							producerManger.sendForwardAndStoreMsg(msg, transform.getUserId());
						}
					}
					HashMap<String, Object> res = new HashMap<>();
					res.put("msgObj", msg);
					return Result.createSuccessData(res);
				}
			}
		} catch (Exception e) {
			log.error("转账确认失败:" + e.getMessage(), e);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 转账退回功能 1，更新转账信息状态为退回 2，添加交易记录到账单 3，通知发起转账人，钱已经退回 4, 修改余额
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateCheckAndReturnTrans() {
		Long nowTime = System.currentTimeMillis();
		List<Transform> transList = baseMapper.getTransFormList(1, nowTime - TRANSFORM_TIME_OUT);
		if (transList != null) {
			log.info("退回列表===" + JSONObject.toJSONString(transList));
			for (Transform trans : transList) {
				try {
					long sendTime = trans.getSendTime();
					// 测试时为1分钟
					if (nowTime - sendTime > TRANSFORM_TIME_OUT) {
						long userId = trans.getUserId();
						BigDecimal amount = trans.getAmount();
						long id = trans.getId();

						// 更新转账状态
						boolean success = updateTransfer(id, 3);
						if (!success) {
							new RuntimeException();
						}

						long destId;

						int destType;

						if (trans.getGroupId() > 0) {
							destId = trans.getGroupId();
							destType = IMConstants.MSG_FROM_GROUP;
						} else {
							destId = trans.getDestId();
							destType = IMConstants.MSG_FROM_P2P;
						}

						// 保存到交易记录
						WalletHistory history = new WalletHistory();
						history.setAmount(amount);
						history.setDestId(destId);
						history.setMoneyDirect(1);
						history.setDestType(destType);
						history.setMoneyType(MoneyTypeEnum.ZHTH.getCode());
						history.setOccurTime(System.currentTimeMillis());
						history.setUserId(userId);
						history.setExtendData(trans.getId().toString());
						walletHistoryService.save(history);

						// 修改余额
						int rows = walletService.updateWallet(userId, amount, 1, WalletAccountEnum.普通账户);
						if (rows == 0) {
							new RuntimeException();
						}
						boolean sendNotice = false;
						try {
							// 只有群组成员或者还是好友才发通知
							if ((trans.getGroupId() > 0 && groupClient.isGroupMember(userId, trans.getGroupId()).getData()) || ((trans.getGroupId() == 0) && friendClient.isFriend(userId, trans.getDestId()).getData())) {
								sendNotice = true;
							}
						} catch (Exception e) {
							// TODO: handle exception
						}
						if (sendNotice) {
							// 通知转账发起人，钱已经退回
							ImMessage message = msgFactory.transferBackNotice(trans);
							producerManger.sendForwardAndStoreMsg(message, userId);
						}
					}
				} catch (Exception e) {
					// TODO: handle exception
					log.error("转账退回异常:" + e.getMessage(), e);
				}
			}
		}
	}

	/**
	 * 二维码收款
	 *
	 * @param user
	 * @return
	 * @throws IOException
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "QrCodeTransferLock:", param = "#user.id")
	public Result qrCodeTransfer(ImUser user, long destId, String payPwd, BigDecimal amount, Integer usePt, String couponId) {
		BigDecimal money = MoneyFormatUtils.moneyFormatToBigDecimal(amount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		Long userId = user.getId();
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		if (userId <= 0 || destId <= 0 || userId.equals(destId)) {
			return Result.createFail(TipConstant.PARAMS_INCORRECT);
		}
		ImUser destUser = PGTalkUserCache.getImUser(destId);
		if (Func.isEmpty(destUser)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		R<DiscountActivityPayBO> calculateDiscountDeduction = consumerDiscountSettlement.calculateDiscountDeduction(userId, destId, money, usePt, OrderType.QRCode.getCode(), couponId);
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		// 用户实际支付金额
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();

		if (realMoney.compareTo(BigDecimal.ZERO) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		if (!walletService.validateBalance(userId, realMoney)) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		// 用户实际支付金额
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 优惠折扣
		BigDecimal discount = discountActivityPayBO.getDiscountMoney();
		// 公司承担金额
		BigDecimal companyBearMoney = discountActivityPayBO.getCompanyBearMoney();
		// 商家承担金额
		BigDecimal merchantBearMoney = discountActivityPayBO.getMerchantBearMoney();
		// 商家实际到账金额
		BigDecimal merchantMoneyAfterDiscount = discountActivityPayBO.getMerchantMoneyAfterDiscount();
		// 商家实际到账金额
		BigDecimal merchantRealMoney = merchantMoneyAfterDiscount.subtract(discountActivityPayBO.getPtMerchantBearMoney()); // 优惠活动后价格减商家承担PT金额
		// 用户PT折扣金额
		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();
		// 公司承担PT金额
		BigDecimal ptCompanyBearMoney = discountActivityPayBO.getPtCompanyBearMoney();
		// 商家承担PT金额
		BigDecimal ptMerchantBearMoney = discountActivityPayBO.getPtMerchantBearMoney();

		boolean isBusiness = false;
		Business business = PGTalkUserCache.getBusiness(destId);
		if (Func.isNotEmpty(business)) {
			isBusiness = true;
		}

		ImUser fromUser = PGTalkUserCache.getImUser(user.getId());
		// 收款人，保存到交易记录
		WalletHistory walletHis = new WalletHistory();
		walletHis.setAmount(realMoney);
		walletHis.setDestId(user.getId());
		walletHis.setDestType(IMConstants.MSG_FROM_P2P);
		walletHis.setMoneyDirect(1);
		walletHis.setMoneyType(MoneyTypeEnum.SZZ.getCode());
		walletHis.setOccurTime(System.currentTimeMillis());
		walletHis.setUserId(destId);
		walletHis.setContent(fromUser.getName());
		walletHis.setRemark(fromUser.getName());

		if (isBusiness) {
			String businessRemark = "訂單金額: %s, 商家提供優惠金額: %s, PT活動商家優惠金額: %s";
			walletHis.setRemark(String.format(businessRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(merchantBearMoney), MoneyFormatUtils.toString(ptMerchantBearMoney)));
			walletHis.setWalletType(WalletAccountEnum.商家账户.getCode());
			// 商家为收款人，更新商家账户
			walletService.updateWallet(destId, merchantRealMoney, 1, WalletAccountEnum.商家账户);
		} else {
			walletHis.setWalletType(WalletAccountEnum.普通账户.getCode());
			// 收款人，更新wallet
			walletService.updateWallet(destId, realMoney, 1, WalletAccountEnum.普通账户);
		}
		walletHistoryService.save(walletHis);

		// 付款人，保存到交易记录
		WalletHistory fromWalletHis = new WalletHistory();
		fromWalletHis.setAmount(realMoney);
		fromWalletHis.setDestId(destId);
		fromWalletHis.setDestType(IMConstants.MSG_FROM_P2P);
		fromWalletHis.setMoneyDirect(-1);
		fromWalletHis.setMoneyType(MoneyTypeEnum.FZZ.getCode());
		fromWalletHis.setOccurTime(System.currentTimeMillis());
		fromWalletHis.setUserId(user.getId());
		fromWalletHis.setContent(destUser.getName());
		if (isBusiness) {
			String fromRemark = "訂單金額: %s, 折扣金額: %s, pt折扣金額: %s";
			fromWalletHis.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(discount), MoneyFormatUtils.toString(ptDiscountMoney)));
		}
		fromWalletHis.setWalletType(WalletAccountEnum.普通账户.getCode());
		walletHistoryService.save(fromWalletHis);
		// 付款人，更新wallet
		walletService.updateWallet(user.getId(), realMoney, -1, WalletAccountEnum.普通账户);

		if (ptDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			// 付款人保存PT交易记录
			saveFromPtWalletHistoryAndUpdateWallet(amount,userPayAfterDiscount,ptDiscountMoney,user.getId(),destUser.getId(), destUser.getName());
		}

		// 保存消费记录
		ConsumerTransferRecord consumerTransferRecord = new ConsumerTransferRecord();
		consumerTransferRecord.setUserId(userId);
		consumerTransferRecord.setDestId(destId);
		consumerTransferRecord.setAmount(amount);
		// 優惠券折扣
		consumerTransferRecord.setCouponId(discountActivityPayBO.getCouponId());
		consumerTransferRecord.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		consumerTransferRecord.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		consumerTransferRecord.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		consumerTransferRecord.setDiscount(discount);
		consumerTransferRecord.setCompanyBearMoney(companyBearMoney);
		consumerTransferRecord.setMerchantBearMoney(merchantBearMoney);
		consumerTransferRecord.setUserPayAfterDiscount(userPayAfterDiscount);
		consumerTransferRecord.setMerchantMoneyAfterDiscount(merchantMoneyAfterDiscount);
		consumerTransferRecord.setMerchantDiscountId(discountActivityPayBO.getMerchantDiscountId());

		// PT活动
		consumerTransferRecord.setPtDiscountMoney(ptDiscountMoney);
		consumerTransferRecord.setPtCompanyBearMoney(ptCompanyBearMoney);
		consumerTransferRecord.setPtMerchantBearMoney(ptMerchantBearMoney);
		consumerTransferRecord.setRealMoney(realMoney);
		consumerTransferRecord.setMerchantRealMoney(merchantRealMoney);
		consumerTransferRecord.setPtDiscountId(discountActivityPayBO.getPtDiscountId());

		LocalDateTime now = LocalDateTime.now();
		consumerTransferRecord.setCreateTime(now);
		consumerTransferRecord.setUpdateTime(now);
		consumerTransferRecord.setPayType(PayType.PGP.getCode());
		consumerTransferRecord.setAssociateId(fromWalletHis.getId().toString());
		consumerTransferRecord.setOrderStatus(OrderStatus.Normal.getCode());
		if (isBusiness) {
			consumerTransferRecord.setOrderType(1);
		} else {
			consumerTransferRecord.setOrderType(0);
		}
		consumerTransferRecordService.save(consumerTransferRecord);

		Long transactionId = consumerTransferRecord.getId();

		if (companyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
			WalletHistory bearMoneyHistory = new WalletHistory();
			bearMoneyHistory.setAmount(companyBearMoney);
			bearMoneyHistory.setDestId(user.getId());
			bearMoneyHistory.setDestType(IMConstants.MSG_FROM_P2P);
			bearMoneyHistory.setMoneyDirect(1);
			bearMoneyHistory.setMoneyType(MoneyTypeEnum.公司承担折扣金额.getCode());
			bearMoneyHistory.setOccurTime(System.currentTimeMillis());
			bearMoneyHistory.setUserId(destId);
			bearMoneyHistory.setContent(MoneyTypeEnum.公司承担折扣金额.getValue());
			String fromRemark = "訂單金額: %s, 折扣金額: %s";
			bearMoneyHistory.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(discount)));
			bearMoneyHistory.setExtendData(transactionId.toString());
			bearMoneyHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
			walletHistoryService.save(bearMoneyHistory);
		}
		if (ptCompanyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
			WalletHistory bearMoneyHistory = new WalletHistory();
			bearMoneyHistory.setAmount(ptCompanyBearMoney);
			bearMoneyHistory.setDestId(user.getId());
			bearMoneyHistory.setDestType(IMConstants.MSG_FROM_P2P);
			bearMoneyHistory.setMoneyDirect(1);
			bearMoneyHistory.setMoneyType(MoneyTypeEnum.PT公司承擔金額.getCode());
			bearMoneyHistory.setOccurTime(System.currentTimeMillis());
			bearMoneyHistory.setUserId(destId);
			bearMoneyHistory.setContent(MoneyTypeEnum.PT公司承擔金額.getValue());
			String fromRemark = "訂單金額: %s, 折扣活動後訂單金額: %s, PT折扣金額: %s";
			bearMoneyHistory.setRemark(String.format(fromRemark,MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(userPayAfterDiscount), MoneyFormatUtils.toString(ptDiscountMoney)));
			bearMoneyHistory.setExtendData(transactionId.toString());
			bearMoneyHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
			walletHistoryService.save(bearMoneyHistory);
		}
		if (Func.isNotBlank(couponId)) {
			couponClient.updateUserCouponStatus(userId, couponId, CouponStatus.USED.getCode(), OrderType.QRCode.getCode(), transactionId.toString());
		}
		// 通知收款人，已到账
		String name = user.getNickName();
		String businessId = "";

		Business userBusiness = PGTalkUserCache.getBusiness(user.getId());
		if (Func.isNotEmpty(userBusiness)) {
			name = userBusiness.getNickName();
			businessId = userBusiness.getId().toString();
		}
		ImMessage msg = msgFactory.receiveMoneyNotice(user.getId(), destId, merchantRealMoney, user, name, businessId);
		producerManger.sendForwardAndStoreMsg(msg, destId);

		//消費滿額贈送
		ConsumerPresentationRecordActivity activity = new ConsumerPresentationRecordActivity();
		activity.setUserId(userId);
		activity.setDestId(destId);
		activity.setRealMoney(consumerTransferRecord.getRealMoney());
		fanoutSender.sendConsumerMsg(activity);

		return Result.createSimpleSuccess(TipConstant.PAY_SUCCESS);
	}

	// 付款人PT交易流水
	private void saveFromPtWalletHistoryAndUpdateWallet (BigDecimal amount, BigDecimal userPayAfterDiscount,BigDecimal ptDiscountMoney,Long userId, Long destId, String content) {
		// 付款人，保存到交易记录
		WalletHistory fromWalletHis = new WalletHistory();
		fromWalletHis.setAmount(ptDiscountMoney);
		fromWalletHis.setDestId(destId);
		fromWalletHis.setDestType(IMConstants.MSG_FROM_P2P);
		fromWalletHis.setMoneyDirect(-1);
		fromWalletHis.setMoneyType(MoneyTypeEnum.掃碼付PT數量給商家.getCode());
		fromWalletHis.setOccurTime(System.currentTimeMillis());
		fromWalletHis.setUserId(userId);
		fromWalletHis.setContent(content);
		String fromRemark = "訂單金額: %s,商家優惠折扣後金額: %s,PT折扣金額: %s";
		fromWalletHis.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount),MoneyFormatUtils.toString(userPayAfterDiscount),MoneyFormatUtils.toString(ptDiscountMoney)));
		fromWalletHis.setWalletType(WalletAccountEnum.PT账户.getCode());
		walletHistoryService.save(fromWalletHis);
		// 付款人，更新wallet
		walletService.updateWallet(userId, ptDiscountMoney, -1, WalletAccountEnum.PT账户);
	}

	@Override
	public R discountDeals(DiscountDealsTransactionDTO dto) {

		Long userId = dto.getUserId();

		Long businessId = dto.getBusinessId();

		DiscountActivityPayBO discountActivityPayBO = dto.getDiscountActivityPayBO();

		String transactionId = dto.getTransactionId();

		BigDecimal amount = discountActivityPayBO.getAmount();

		BigDecimal discountMoney = discountActivityPayBO.getDiscountMoney();

		BigDecimal merchantBearMoney = discountActivityPayBO.getMerchantBearMoney();

		BigDecimal companyBearMoney = discountActivityPayBO.getCompanyBearMoney();

		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();

		BigDecimal merchantMoneyAfterDiscount = discountActivityPayBO.getMerchantMoneyAfterDiscount();

		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();

		BigDecimal ptMerchantBearMoney = discountActivityPayBO.getPtMerchantBearMoney();

		BigDecimal ptCompanyBearMoney = discountActivityPayBO.getPtCompanyBearMoney();

		// 用户实际到账金额
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();

		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = merchantMoneyAfterDiscount.subtract(ptMerchantBearMoney);

		// 商家账户
		walletService.updateWallet(businessId, merchantRealMoney, 1, WalletAccountEnum.商家账户);

		// 收款人，保存到交易记录
		WalletHistory walletHis = new WalletHistory();
		walletHis.setAmount(realMoney);
		walletHis.setDestId(userId);
		walletHis.setDestType(IMConstants.MSG_FROM_P2P);
		walletHis.setMoneyDirect(1);
		walletHis.setMoneyType(dto.getMoneyType().getCode());
		walletHis.setOccurTime(System.currentTimeMillis());
		walletHis.setUserId(businessId);
		walletHis.setContent(dto.getMoneyType().getValue());
		String businessRemark = "訂單金額: %s, 商家提供優惠金額: %s, PT活動商家優惠金額: %s";
		walletHis.setRemark(String.format(businessRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(merchantBearMoney), MoneyFormatUtils.toString(ptMerchantBearMoney)));
		walletHis.setWalletType(WalletAccountEnum.商家账户.getCode());
		walletHistoryService.save(walletHis);

		if (companyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
			WalletHistory bearMoneyHistory = new WalletHistory();
			bearMoneyHistory.setAmount(companyBearMoney);
			bearMoneyHistory.setDestId(userId);
			bearMoneyHistory.setDestType(IMConstants.MSG_FROM_P2P);
			bearMoneyHistory.setMoneyDirect(1);
			bearMoneyHistory.setMoneyType(MoneyTypeEnum.公司承担折扣金额.getCode());
			bearMoneyHistory.setOccurTime(System.currentTimeMillis());
			bearMoneyHistory.setUserId(businessId);
			bearMoneyHistory.setContent(MoneyTypeEnum.公司承担折扣金额.getValue());
			String fromRemark = "訂單金額: %s, 折扣金額: %s";
			bearMoneyHistory.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(discountMoney)));
			bearMoneyHistory.setExtendData(transactionId);
			bearMoneyHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
			walletHistoryService.save(bearMoneyHistory);
		}
		if (ptCompanyBearMoney.compareTo(BigDecimal.ZERO) > 0) {
			WalletHistory bearMoneyHistory = new WalletHistory();
			bearMoneyHistory.setAmount(ptCompanyBearMoney);
			bearMoneyHistory.setDestId(userId);
			bearMoneyHistory.setDestType(IMConstants.MSG_FROM_P2P);
			bearMoneyHistory.setMoneyDirect(1);
			bearMoneyHistory.setMoneyType(MoneyTypeEnum.PT公司承擔金額.getCode());
			bearMoneyHistory.setOccurTime(System.currentTimeMillis());
			bearMoneyHistory.setUserId(businessId);
			bearMoneyHistory.setContent(MoneyTypeEnum.PT公司承擔金額.getValue());
			String fromRemark = "訂單金額: %s, 折扣活動後訂單金額: %s, PT折扣金額: %s";
			bearMoneyHistory.setRemark(String.format(fromRemark,MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(userPayAfterDiscount), MoneyFormatUtils.toString(ptDiscountMoney)));
			bearMoneyHistory.setExtendData(transactionId);
			bearMoneyHistory.setWalletType(WalletAccountEnum.商家账户.getCode());
			walletHistoryService.save(bearMoneyHistory);
		}

		return R.status(true);
	}
}
