package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.finance.model.dto.*;
import org.springblade.finance.model.vo.ExchangeVO;
import org.springblade.finance.model.vo.PiPayOrderInfoVO;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.entity.ExtendData;

import java.math.BigDecimal;
import java.rmi.ServerException;
import java.time.LocalDateTime;

public interface IDiamondPurchaseRecordService extends IService<DiamondPurchaseRecord> {

	/**
	 * 购买记录
	 * @param loginUserId
	 * @param pageNo
	 * @param pageSize
	 * @return
	 */
	PgPage<DiamondPurchaseRecord> getRecordList(Long loginUserId, Integer pageNo, Integer pageSize, Integer descType);

	DiamondPurchaseRecord getRecordByTransactionId(String transactionId);

	/**
	 * 创建内购订单
	 * @param longUserId
	 * @param orderDTO
	 * @return
	 */
	Result<String> buildPurchaseOrder(Long longUserId, PurchaseOrderDTO orderDTO) throws ServerException;

	Result applePayCallBack(ApplePayDTO applePay, Long loginUserId);

	Result<ExchangeVO> exchange(Long loginUserId, Long id, String payPwd, Integer exchangeType);

	Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType);

	Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType, boolean isSend, String remittanceType, ExtendData receiveData);

	Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType, boolean isSend);

	Long saveRecords(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId, String orderNo, Integer payModel, Integer exchangeType, String remittanceType, ExtendData receiveData);

	boolean saveConsumeRecords(Long loginUserId, Integer consumeCount, int fromMoneyType, String content);

	boolean updateRecord(DiamondPurchaseRecord record);

	Result saveLineRechargeRecord(DiamondPurchaseDTO diamondPurchaseDTO, Long loginUserId);

    Result generateLinePayOrder(Long userId, LinePaymentDTO dto);

	Result linePayCallback(String orderId, String transactionId);

	Result generatePiPayOrder(Long userId, LinePaymentDTO dto);

	String piPayCallback(String notifyType, PiPayOrderInfoVO piPayOrderInfoVO);

	/**
	 * 贈送記錄
	 * @param userId
	 * @return
	 */
	Long saveActivityRecords(Long userId, String recordId, BigDecimal amount, Long flowId, Integer payModel, String content, String remark);

	BigDecimal countCurrentRechargeMoney(Long userId, Long activityId, LocalDateTime startTime, LocalDateTime endTime);

	Long getUnpaidConvenienceStoreRechargeRecordId(Long userId, String remittanceType);

	Result uploadBill(Long loginUserId, LineRechargeBillDTO dto);

	Result cancelOrder(Long loginUserId, Long orderId);

	Result viewCouponCode(Long userId, Long orderId);
}
