package org.springblade.creditcard.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.creditcard.dto.SinopacActiveRequestStatusDTO;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardPayFactory;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.creditcard.vo.SinopacCreditCardCallbackVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;

/**
 * 资金
 *
 * @author Tyd
 * @date 2021/06/09 15:26
 */
@Slf4j
@ApiIgnore()
@RestController
@AllArgsConstructor
public class CreditCardApiClient implements ICreditCardApiClient {


	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;

	@Autowired
	private ICreditCardConsumerDetailRecordService cardConsumerDetailRecordService;

	@Autowired
	private CreditCardPayFactory creditCardPayFactory;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<String> saveOrUpdateCreditCardConsumerRecord(CreditCardConsumerRecord creditCardConsumerRecord) {
		creditCardConsumerRecordService.saveOrUpdate(creditCardConsumerRecord);
		return R.data(creditCardConsumerRecord.getId());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R updateCreditCardConsumerRecordStatus(Long userId, String orderNo, Integer orderType, Integer status, String remark) {
		return R.status(creditCardConsumerRecordService.lambdaUpdate()
			.eq(CreditCardConsumerRecord::getOrderNo, orderNo)
			.eq(CreditCardConsumerRecord::getUserId, userId)
			.eq(CreditCardConsumerRecord::getOrderType, orderType)
			.set(CreditCardConsumerRecord::getPayStatus, status)
			.set(CreditCardConsumerRecord::getPayStatusDesc, remark)
			.set(CreditCardConsumerRecord::getUpdateTime, LocalDateTime.now()).update());
	}

	@Override
	public R<CreditCardConsumerRecord> getCreditCardConsumerRecord(String associateId, Integer orderType) {
		return R.data(creditCardConsumerRecordService.getCreditCardConsumerRecord(associateId, orderType));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R saveOrUpdateCreditCardConsumerDetailRecord(CreditCardConsumerDetailRecord creditCardConsumerDetailRecord) {
		return R.status(cardConsumerDetailRecordService.saveOrUpdate(creditCardConsumerDetailRecord));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R sinopacRefund(String associateId, Integer orderType) {
		Result refund = creditCardConsumerRecordService.sinopacRefund(associateId, orderType);
		if (refund.isSuccess()) {
			return R.status(true);
		}
		return R.fail(refund.getMsg());
	}

	@Override
	public R sinopacActiveRequestStatus(SinopacActiveRequestStatusDTO dto) {
		SinopacCreditCardCallbackVO sinopacCreditCardCallbackVO = dto.getCreditCardCallbackVO();
		CreditCardCallbackVO creditCardCallbackVO = BeanUtil.copy(sinopacCreditCardCallbackVO, CreditCardCallbackVO.class);
		Result<CreditCardCallbackVO> data = Result.data(dto.getCode(), creditCardCallbackVO, dto.getMsg());
		Result callback = creditCardPayFactory.getCreditCardPayService(dto.getOrderType()).callback(dto.getCreditCardType(), data);
		if (callback.isSuccess()) {
			return R.success("執行成功");
		}
		return R.fail(callback.getMsg());
	}
}
