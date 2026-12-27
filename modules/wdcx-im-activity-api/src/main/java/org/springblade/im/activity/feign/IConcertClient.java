package org.springblade.im.activity.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.dto.CreditCardPaySuccessDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.vo.ConcertPayOrderResultVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ACTIVITY_NAME
)
public interface IConcertClient {

	String API_PREFIX = "/client";
	String GET_SCHOOL_CONCERT_ACTIVITY = API_PREFIX + "/get-school-concert-activity";
	String GET_SCHOOL_CONCERT_ORDER = API_PREFIX + "/get-school-concert-order";
	String SCHOOL_CONCERT_CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/school-concert-credit-card-pay-success";
	String UPDATE_SCHOOL_CONCERT_ORDER_STATUS = API_PREFIX + "/update-school-concert-order-status";
	String EXIST_SCHOOL_CONCERT_PAY_SUCCESS_ORDER = API_PREFIX + "/exist-school-concert-pay-success-order";
	String HANDLING_EXPIRED_CONCERT_TICKETS = API_PREFIX + "/handling-expired-concert-tickets";
	String GET_SCHOOL_CONCERT_SCHEDULE = API_PREFIX + "/get-school-concert-schedule";

	@GetMapping(GET_SCHOOL_CONCERT_ACTIVITY)
	R<ConcertActivity> getConcertActivity(@RequestParam Long activityId, @RequestParam(required = false) Integer status);

	@GetMapping(GET_SCHOOL_CONCERT_ORDER)
	R<ConcertOrder> getConcertOrder(@RequestParam Long userId, @RequestParam String orderNo);

	@GetMapping(EXIST_SCHOOL_CONCERT_PAY_SUCCESS_ORDER)
	R<Boolean> existConcertPaySuccessOrder(@RequestParam Long userId, @RequestParam Long activityId, @RequestParam(defaultValue = "0") Long scheduleId);

	@PostMapping(SCHOOL_CONCERT_CREDIT_CARD_PAY_SUCCESS)
	R<ConcertPayOrderResultVO> concertCreditCardPaySuccess(@RequestBody CreditCardPaySuccessDTO cardPaySuccessDTO);

	@PostMapping(UPDATE_SCHOOL_CONCERT_ORDER_STATUS)
	void updateConcertOrderStatus(@RequestParam String orderNo, @RequestParam Integer code);

	@GetMapping(HANDLING_EXPIRED_CONCERT_TICKETS)
	R handlingExpiredConcertTickets();

	@GetMapping(GET_SCHOOL_CONCERT_SCHEDULE)
	R<ConcertSchedule> getConcertSchedule(@RequestParam Long activityId,@RequestParam Long scheduleId);
}
