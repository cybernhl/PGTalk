package org.springblade.creditcard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.SinopacOrderVO;
import org.springblade.creditcard.props.SinopacCreditCardConfig;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.CreditCardConsumerRecordMapper;
import org.springblade.im.third.enums.PayStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * <p>
 * 信用卡消费记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-02-22
 */
@Service
public class CreditCardConsumerRecordServiceImpl extends ServiceImpl<CreditCardConsumerRecordMapper, CreditCardConsumerRecord> implements CreditCardConsumerRecordService {

	@Autowired
	private SinopacCreditCardConfig sinopacCreditCardConfig;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;

	@Override
	public CreditCardConsumerRecord getCreditCardConsumerRecord(String orderNo, String creditCardType, Integer payStatus) {
		return this.lambdaQuery().eq(CreditCardConsumerRecord::getOrderNo, orderNo)
			.eq(CreditCardConsumerRecord::getCreditCardType, creditCardType)
			.eq(Func.isNotEmpty(payStatus), CreditCardConsumerRecord::getPayStatus, payStatus)
			.one();
	}

	@Override
	public CreditCardConsumerRecord getCreditCardConsumerRecord(String associateId, Integer orderType) {
		return this.lambdaQuery().eq(CreditCardConsumerRecord::getAssociateId, associateId)
			.eq(CreditCardConsumerRecord::getOrderType, orderType)
			.eq(CreditCardConsumerRecord::getPayStatus, PayStatus.SUCCESS.getCode())
			.one();
	}

    @Override
    public void saveCreditCardConsumerRecord(String transactionId, String associateId, Long userId, Long destId, String creditCardType, BigDecimal amount, Integer orderType, String remark, String extendData) {
        CreditCardConsumerRecord creditCardConsumerRecord = new CreditCardConsumerRecord();
        creditCardConsumerRecord.setOrderNo(transactionId);
        creditCardConsumerRecord.setAssociateId(associateId);
        creditCardConsumerRecord.setOrderType(orderType);
        creditCardConsumerRecord.setUserId(userId);
        creditCardConsumerRecord.setDestId(destId);
        creditCardConsumerRecord.setAmount(amount);
		creditCardConsumerRecord.setTransactionId(transactionId);
        creditCardConsumerRecord.setTransactionDesc(remark);
		creditCardConsumerRecord.setCreditCardType(creditCardType);
        creditCardConsumerRecord.setPayStatus(PayStatus.NO_PAY.getCode());
		creditCardConsumerRecord.setExtendData(extendData);
        LocalDateTime now = LocalDateTime.now();
        creditCardConsumerRecord.setCreateTime(now);
        creditCardConsumerRecord.setUpdateTime(now);
        save(creditCardConsumerRecord);
    }

	@Override
	public Result sinopacRefund(String associateId, Integer orderType) {
		CreditCardConsumerRecord creditCardConsumerRecord = this.getCreditCardConsumerRecord(associateId, orderType);
		if (Func.isEmpty(creditCardConsumerRecord)) {
			return Result.createFail(TipConstant.ERROR);
		}
		return sinopacRefund(creditCardConsumerRecord);
	}

	/**
	 * 永丰信用卡退款
	 * @param creditCardConsumerRecord
	 * @return
	 */
	public Result sinopacRefund(CreditCardConsumerRecord creditCardConsumerRecord) {
		// 信用卡授权记录
		CreditCardConsumerDetailRecord consumerDetailRecord = creditCardConsumerDetailRecordService.getCreditCardConsumerDetailRecord(creditCardConsumerRecord.getId(), 1);
		if (Func.isEmpty(consumerDetailRecord)) {
			return Result.createFail(TipConstant.ERROR);
		}

		Result<SinopacOrderVO> result = sinopacCreditCardConfig.queryOrder(new CreditCardAuthDTO().setTransactionId(creditCardConsumerRecord.getOrderNo()));
		if (!result.isSuccess()) {
			return Result.createFail(TipConstant.ERROR);
		}

		SinopacOrderVO sinopacOrderVO = result.getData();
		if (!sinopacOrderVO.isSuccess()) {
			return Result.createFail(sinopacOrderVO.getResponseMsg());
		}
		LocalDateTime now = LocalDateTime.now();
		if (sinopacOrderVO.isAuthSuccess()) {
			// 若是交易为第二天0点前退款 可直接退款
			LocalDateTime dateTime = LocalDateTime.of(creditCardConsumerRecord.getPayTime().toLocalDate(), LocalTime.MIN).plusDays(1);
			if (now.isBefore(dateTime)) {
				// 调用信用卡API退款
				Result refund = sinopacCreditCardConfig
					.cancelCreditCardAuth(new CreditCardAuthDTO()
						.setAmount(creditCardConsumerRecord.getAmount()).setTransactionId(creditCardConsumerRecord.getOrderNo()).setApproveCode(creditCardConsumerRecord.getAuthCode()));
				if (!refund.isSuccess()) {
					return refund;
				}
				// 信用卡取消授权
				consumerDetailRecord.setUpdateTime(now);
				consumerDetailRecord.setTradeType(0);
				creditCardConsumerDetailRecordService.updateById(consumerDetailRecord);

				creditCardConsumerRecord.setPayStatus(PayStatus.CANCEL.getCode());
				creditCardConsumerRecord.setPayStatusDesc("信用卡退款");
				creditCardConsumerRecord.setOrderStatus(2);
				creditCardConsumerRecord.setUpdateTime(now);
				this.updateById(creditCardConsumerRecord);
			} else {
				creditCardConsumerRecord.setOrderStatus(1);
				creditCardConsumerRecord.setUpdateTime(now);
				this.updateById(creditCardConsumerRecord);
			}
		}

		// 结算完成 可直接执行退款
		if (sinopacOrderVO.isSettlementProcessSuccess()) {
			Result refund = sinopacCreditCardConfig
				.refund(new CreditCardAuthDTO()
					.setAmount(creditCardConsumerRecord.getAmount()).setTransactionId(creditCardConsumerRecord.getOrderNo()).setApproveCode(creditCardConsumerRecord.getAuthCode()));
			if (!refund.isSuccess()) {
				return refund;
			}
			// 保存退款记录
			CreditCardConsumerDetailRecord refundRecord = new CreditCardConsumerDetailRecord();
			BeanUtil.copy(consumerDetailRecord, refundRecord);
			refundRecord.setId(null);
			refundRecord.setTradeType(3);
			refundRecord.setCreateTime(now);
			refundRecord.setUpdateTime(now);
			creditCardConsumerDetailRecordService.save(refundRecord);

			// 若是0点
			creditCardConsumerRecord.setPayStatus(PayStatus.CANCEL.getCode());
			creditCardConsumerRecord.setPayStatusDesc("信用卡退款退款");
			creditCardConsumerRecord.setOrderStatus(2);
			creditCardConsumerRecord.setUpdateTime(now);
			this.updateById(creditCardConsumerRecord);
		}
		return Result.status(true);
	}
}
