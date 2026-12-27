package org.springblade.activity.feign;

import lombok.AllArgsConstructor;
import org.springblade.activity.service.IConcertActivityService;
import org.springblade.activity.service.IConcertScheduleService;
import org.springblade.activity.service.IConcertTicketService;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.vo.ConcertPayOrderResultVO;
import org.springblade.activity.service.IConcertOrderService;
import org.springblade.im.activity.dto.CreditCardPaySuccessDTO;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.feign.IConcertClient;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.enums.PayModelEnums;
import org.springblade.im.third.enums.PayStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;

/**
 * 演唱會
 *
 * @author Tyd
 * @date 2022/02/10 17:15
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class ConcertClient implements IConcertClient {

	@Autowired
	private IConcertOrderService concertOrderService;
	@Autowired
	private IConcertActivityService concertActivityService;
	@Autowired
	private IConcertTicketService concertTicketService;
	@Autowired
	private IConcertScheduleService concertScheduleService;

	@Override
	public R<ConcertActivity> getConcertActivity(Long activityId, Integer status) {
		ConcertActivity concertActivity = concertActivityService.getConcertActivity(activityId, status);
		if (Func.isEmpty(concertActivity)) {
			return R.fail(TipConstant.NOT_OPEN);
		}
		return R.data(concertActivity);
	}

	@Override
	public R<ConcertOrder> getConcertOrder(Long userId, String orderNo) {
		ConcertOrder concertOrder = concertOrderService.getConcertOrder(userId, orderNo);
		if (Func.isEmpty(concertOrder)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(concertOrder);
	}

	@Override
	public R<Boolean> existConcertPaySuccessOrder(Long userId, Long activityId, Long scheduleId) {
		return R.data(concertOrderService.existConcertOrder(userId, activityId, scheduleId, PayStatus.SUCCESS));
	}


	@Override
	public R<ConcertPayOrderResultVO> concertCreditCardPaySuccess(CreditCardPaySuccessDTO cardPaySuccessDTO) {
		R<ConcertPayOrderResultVO> concertPayOrderResultVOR = concertOrderService.concertCreditCardPaySuccess(cardPaySuccessDTO);
		if (concertPayOrderResultVOR.isSuccess()) {
			return R.data(concertPayOrderResultVOR.getData());
		}
		return R.fail(concertPayOrderResultVOR.getMsg());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateConcertOrderStatus(String orderNo, Integer code) {
		ConcertOrder concertOrder = concertOrderService.getConcertOrder(null, orderNo);
		if (Func.isEmpty(concertOrder)) {
			return;
		}
		PayStatus payStatus;
		if (code == 501) {
			payStatus = PayStatus.CANCEL;
		} else {
			payStatus = PayStatus.ERROR;
		}
		concertOrder.setPayType(PayModelEnums.信用卡.getValue());
		concertOrder.setPayStatus(payStatus.getCode());
		concertOrder.setUpdateTime(LocalDateTime.now());
		boolean update = concertOrderService.updateById(concertOrder);
		if (update) {
			concertTicketService.updateConcertTicketStock(concertOrder.getActivityId(), concertOrder.getTicketId(), true);
		}
	}

	@Override
	public R handlingExpiredConcertTickets() {
		concertOrderService.handlingExpiredConcertTickets();
		return R.status(true);
	}

	@Override
	public R<ConcertSchedule> getConcertSchedule(Long activityId, Long scheduleId) {
		ConcertSchedule concertSchedule = concertScheduleService.getConcertSchedule(activityId, scheduleId);
		if (Func.isEmpty(concertSchedule)) {
			return R.fail(TipConstant.ACTIVITY_IS_OVER);
		}
		return R.data(concertSchedule);
	}
}
