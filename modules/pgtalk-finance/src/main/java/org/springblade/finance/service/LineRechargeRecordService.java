package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.finance.model.dto.LinePaymentDTO;
import org.springblade.finance.model.dto.LineRechargeBillDTO;
import org.springblade.finance.model.dto.LineRechargeDTO;
import org.springblade.finance.model.vo.ImLineRechargeRecordVo;
import org.springblade.finance.model.vo.ZxBarCodeVO;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.entity.TransferBank;

import java.math.BigDecimal;

public interface LineRechargeRecordService extends IService<LineRechargeRecord> {
    /**
     * 是否允許匯款
     *
     * @return
     */
    boolean receiveFlag();

    /**
     * 汇款信息
     *
     * @return
     */
    ImLineRechargeRecordVo receiveInfo(ImLineRechargeRecordVo lineRechargeRecordVo);

	Long getUnpaidRechargeRecordId(Long userId, String remittanceType);

	/**
     * 保存數據
     *
     * @param lineRechargeDTO
     * @param loginUserId
     * @return
     */
    Result saveLineRechargeRecord(LineRechargeDTO lineRechargeDTO, Long loginUserId);

	ImLineRechargeRecordVo buildLineRechargeInfo(LineRechargeDTO lineRechargeDTO, TransferBank bank, BigDecimal money, String flowNo);

	ZxBarCodeVO processBarcode(String flowNo);

	LineRechargeRecord getLineRechargeByFlowNo(String flowNo, Integer payStatus);

    /**
     * 汇款记录
     * @param userId
     * @param pageNo
     * @return
     */
    Result getLineRechargeRecordList(long userId, int pageNo);

    Result viewCouponCode(Long userId, Long remittanceId);

    Result uploadBill(Long loginUserId, LineRechargeBillDTO dto);

	@RedisLock(value = "ConfirmPaymentLock:", param = "#dto.remittanceId")
	Result confirmPayment(Long loginUserId, LineRechargeBillDTO dto);

	@RedisLock(value = "RemittanceCancelOrderLock:", param = "#dto.remittanceId")
	Result cancelOrder(Long loginUserId, LineRechargeBillDTO dto);

    Result generateLinePayOrder(Long userId, LinePaymentDTO dto);

	Result linePayCallback(String orderId, String transactionId, boolean isEntity);

    BigDecimal getMobilePaymentUsedLimit(String type);

    Result checkMonthLimit(LineRechargeDTO dto);

    void processRemittanceAfter(Integer moneyType, String source, String orderRemark, LineRechargeRecord record);

	/**
	 * 根據時間查詢用戶該時間段消費
	 */
	BigDecimal getListByUserId(long userId ,long rechargeId,long startTime, long endTime);
}
