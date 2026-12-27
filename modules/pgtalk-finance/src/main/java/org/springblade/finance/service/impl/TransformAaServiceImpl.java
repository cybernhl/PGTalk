package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.cache.TransformAaCacheManager;
import org.springblade.finance.service.TransformAaRecordService;
import org.springblade.finance.service.TransformAaService;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.finance.service.WalletService;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.TransformAa;
import org.springblade.im.finance.entity.TransformAaRecord;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.mapper.TransformAaMapper;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
public class TransformAaServiceImpl extends ServiceImpl<TransformAaMapper, TransformAa> implements TransformAaService {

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
    private TransformAaRecordService transformAaRecordService;
    @Autowired
    private TransformAaCacheManager transformAaCacheManager;
	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final int AA_TRANSFORM_TIME_OUT=1000*24*60*60;//	1000*24*60*60

    @Override
    public Result aaTrans(long userId, int destType, long destId, String msg, BigDecimal totalAmount, int counts) {
        if (userId > 0 && destId > 0 && counts > 0) {
            int max = 50;
            if (counts > max) {
                return Result.createFail(TipConstant.TRANSFORM_AA_MAX + max);
            }
            double min = 0.01;
            if (totalAmount.doubleValue() < min * counts) {
                return Result.createFail(TipConstant.TRANSFORM_AA_MIN + min);
            }
            if (StringUtils.isBlank(msg)) {
                msg = "有福同享，有賬同當";
            }
            totalAmount = MoneyFormatUtils.moneyFormatToBigDecimal(totalAmount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
            if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.createFail(TipConstant.MONEY_INCORRECT);
            }
            BigDecimal amount = MoneyFormatUtils.div(totalAmount, new BigDecimal(counts), MoneyFormatUtils.MONEY_PRECISION, BigDecimal.ROUND_UP);
            TransformAa transformAA = new TransformAa();
            transformAA.setDestId(destId);
            transformAA.setDestType(destType);
            transformAA.setUserId(userId);
            transformAA.setTotalAmount(totalAmount);
            transformAA.setMsg(msg);
            transformAA.setStatus(0);
            transformAA.setCreateTime(System.currentTimeMillis());
            transformAA.setUpdateTime(System.currentTimeMillis());
            transformAA.setCounts(counts);
            this.save(transformAA);
            int row = 0;
            if (counts > 0) {
                for (int i = 0; i < counts - 1; i++) {
                    transformAaCacheManager.lpush(transformAA.getId(), amount);
                    row++;
                }
            }
            if (row == counts - 1) {
                Map data = new HashMap<>();
                data.put("totalAmt", totalAmount);
                data.put("msg", msg);
                data.put("counts", counts);
                data.put("amt", amount.doubleValue());
                data.put("transId", transformAA.getId());
                return Result.createSuccessData(data);
            } else {
                this.removeById(transformAA);
                transformAaCacheManager.deleteTransAA(transformAA.getId());
                return Result.createFail(TipConstant.CREATE_ERROR);
            }
        }
        return Result.createFail(TipConstant.CREATE_ERROR);
    }

    @Override
    @Transactional
	@RedisLock(value = "TransAALock:", param = "#transId")
    public Result aaTransPay(ImUser user, long destId, long transId, String payPwd) {
		Long userId = user.getId();
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		if (userId <= 0 || destId <= 0 || transId <= 0) {
			return Result.createFail(TipConstant.PARAMS_INCORRECT);
		}
		TransformAa transformAA = getById(transId);
		if (transformAA.getStatus() == 1) {
			return Result.createFail(TipConstant.TRANSFORM_AA_FINISHED);
		}
		if (transformAA.getStatus() == 2) {
			return Result.createFail(TipConstant.TRANSFORM_AA_EXPIRED);
		}
		TransformAaRecord rec = transformAaRecordService.getTransformAaRecord(user.getId(), transId);
		if (rec != null) {
			return Result.createFail(TipConstant.IS_PAY_TRANSFORM_AA);
		}
		BigDecimal amount = MoneyFormatUtils.div(transformAA.getTotalAmount(), new BigDecimal(transformAA.getCounts()), MoneyFormatUtils.MONEY_PRECISION, BigDecimal.ROUND_UP);
		if (!walletService.validateBalance(userId, amount)) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		//查詢兩個用戶是否存在
		ImUser fromUser = PGTalkUserCache.getImUser(destId);
		if (Func.isEmpty(fromUser)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		byte[] redis = transformAaCacheManager.lpop((transformAA.getId()));
		if (redis != null) {
			// 开始付款转账
			boolean result;
			try {
				result = aaTransRun(user, transId, destId, amount, user, fromUser);
				if (result) {
					if (transformAaCacheManager.llength(transformAA.getId()) == 0) {
						transformAA.setStatus(1);
						transformAA.setUpdateTime(System.currentTimeMillis());
						save(transformAA);
					}
					return Result.createSimpleSuccess(TipConstant.PAY_SUCCESS);
				} else {
					transformAaCacheManager.lpush(transformAA.getId(), amount);
					return Result.createFail(TipConstant.PAY_ERROR);
				}
			} catch (Exception e) {
				transformAaCacheManager.lpush(transformAA.getId(), amount);
				return Result.createFail(TipConstant.PAY_ERROR);
			}
		}
		return Result.createFail(TipConstant.TRANSFORM_AA_FINISHED);
	}

    @Transactional(rollbackFor = Exception.class)
    public boolean aaTransRun(ImUser user, Long transId, long destId, BigDecimal amount, ImUser destUser, ImUser fromUser) {
        TransformAaRecord record = new TransformAaRecord();
        record.setAmount(amount);
        record.setCreateTime(System.currentTimeMillis());
        record.setDestId(transId);
        record.setUserId(user.getId());
        transformAaRecordService.save(record);

        // 付款人，保存到交易记录
        WalletHistory fromWalletHis = new WalletHistory();
        fromWalletHis.setAmount(amount);
        fromWalletHis.setDestId(destId);
        fromWalletHis.setDestType(IMConstants.MSG_FROM_P2P);
        fromWalletHis.setMoneyDirect(-1);
        fromWalletHis.setMoneyType(MoneyTypeEnum.AAFK.getCode());
        fromWalletHis.setOccurTime(System.currentTimeMillis());
        fromWalletHis.setUserId(user.getId());
        fromWalletHis.setContent(destUser.getName());
        fromWalletHis.setRemark(destUser.getName());
        fromWalletHis.setExtendData(record.getId().toString());
        walletHistoryService.save(fromWalletHis);

        // 付款人，更新wallet
        walletService.updateWallet(user.getId(), amount, -1, WalletAccountEnum.普通账户);

        // 收款人，保存到交易记录
        WalletHistory walletHis = new WalletHistory();
        walletHis.setAmount(amount);
        walletHis.setDestId(user.getId());
        walletHis.setDestType(IMConstants.MSG_FROM_P2P);
        walletHis.setMoneyDirect(1);
        walletHis.setMoneyType(MoneyTypeEnum.AASK.getCode());
        walletHis.setOccurTime(System.currentTimeMillis());
        walletHis.setUserId(destId);
        walletHis.setContent(fromUser.getName());
        walletHis.setRemark(fromUser.getName());
        walletHis.setExtendData(record.getId().toString());
        walletHistoryService.save(walletHis);
        // 收款人，更新wallet
        walletService.updateWallet(destId, amount, 1,WalletAccountEnum.普通账户);

        // 通知收款人，已到账
        try {
            // 通知收款人，已到账
            String name = user.getNickName();
            String businessId = "";
			Business business = PGTalkUserCache.getBusiness(user.getId());
			if (Func.isNotEmpty(business)) {
				name = business.getNickName();
                businessId = business.getId().toString();
            }
            ImMessage msg = msgFactory.receiveMoneyNotice(user.getId(), destId, amount, user, name, businessId);
            producerManger.sendForwardAndStoreMsg(msg, destId);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return false;
        }
        return true;
    }

    @Override
    public Result aaTransDetail(long userId, long transId) {
        TransformAa transformAA = getById(transId);
        if (transformAA == null) {
            return Result.createFail(TipConstant.ERROR);
        }
        TransformAaRecord record = transformAaRecordService.getTransformAaRecord(userId, transId);
        List<Map<String, Object>> records = transformAaRecordService.transformAaRecordDetail(transId);
        Map<String,Object> map = new HashMap<>();
        map.put("transInfo", transformAA);
        map.put("records", records);
        map.put("isPayed", record != null ? 1 : 0);
        return Result.createSuccessData(map);
    }

    /**
     * AA收款 过期线程
     * 设置状态
     * 释放内存
     */
    @Override
    @Transactional
    public void aaTransReturnThread() {
        List<TransformAa> transAAList = baseMapper.selectList(new QueryWrapper<>(new TransformAa().setStatus(0)));
        if (transAAList != null) {
            for (TransformAa trans : transAAList) {
				processAATransReturn(trans);
            }
        }
    }

    @RedisLock(value = "TransAALock:", param = "#trans.id")
    public void processAATransReturn(TransformAa trans) {
		long sendTime = trans.getCreateTime();
		long id = trans.getId();

		// 测试时为1分钟
		if (System.currentTimeMillis() - sendTime > AA_TRANSFORM_TIME_OUT) {
			// 更新AA转账状态
			trans.setUpdateTime(System.currentTimeMillis());
			trans.setStatus(2);
			save(trans);
			// 释放内存
			bladeStringRedis.del(("TransAA_" + id));
		}
    }

}
