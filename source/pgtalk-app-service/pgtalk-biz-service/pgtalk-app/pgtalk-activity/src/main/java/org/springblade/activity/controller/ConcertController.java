package org.springblade.activity.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springblade.activity.model.dto.ConcertEmailVerifyDTO;
import org.springblade.activity.model.dto.ConcertPayOrderDTO;
import org.springblade.activity.model.dto.ConcertTicketOrderDTO;
import org.springblade.activity.model.vo.*;
import org.springblade.activity.service.*;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.activity.vo.ConcertPayOrderResultVO;
import org.springblade.im.activity.vo.ConcertScheduleInfoVO;
import org.springblade.im.activity.vo.UserConcertTicketInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 演唱會
 *
 * @author Tyd
 * @date 2022/02/09 13:49
 */
@Api(tags = "演唱會")
@RestController
@RequestMapping(value = "/concert")
public class ConcertController {

	@Autowired
	private IConcertActivityService concertActivityService;
	@Autowired
	private IConcertTicketService concertTicketService;
	@Autowired
	private IConcertOrderService concertOrderService;
	@Autowired
	private IConcertScheduleService concertScheduleService;
	@Autowired
	private IConcertRefundOrderService concertRefundOrderService;

	@ApiOperation("演唱會")
	@GetMapping("/list")
	public Result<PgPage<ConcertActivityListVO>> list(PageDTO pageDTO) {
		return Result.data(concertActivityService.getConcertActivityList(pageDTO));
	}

	@ApiOperation("活動詳情")
	@GetMapping("/detail")
	public Result<ConcertActivityDetailVO> detail(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long activityId) {
		return Result.data(concertActivityService.detail(loginUserId, activityId));
	}

	@ApiOperation("活動門票信息")
	@GetMapping("/concertTickets")
	public Result<List<ConcertTicketInfoVO>> concertTickets(@RequestParam Long activityId, @RequestParam(defaultValue = "0") Long scheduleId) {
		return Result.data(concertTicketService.getConcertTicketList(activityId, scheduleId));
	}

	@ApiOperation("活動場次信息")
	@GetMapping("/concertSchedules")
	public Result<List<ConcertScheduleInfoVO>> concertSchedules(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long activityId) {
		return Result.data(concertScheduleService.getConcertScheduleList(loginUserId, activityId));
	}

	@ApiOperation("用戶票券")
	@GetMapping("/tickets")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ticketStatus", value = "門票狀態 0 待使用 1 已使用/已過期 2 待付款 3 待審核 4 已取消", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "pageNo", value = "頁碼", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "pageSize", value = "条数", paramType = "query", dataType = "integer"),
	})
	public Result<PgPage<UserConcertTicketInfoVO>> tickets(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer ticketStatus, PageDTO pageDTO) {
		return Result.data(concertOrderService.getUserConcertTicketInfoList(loginUserId, ticketStatus, pageDTO));
	}

	@ApiOperation("用戶票券詳情")
	@GetMapping("/ticket/{orderNo}")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "orderNo", value = "訂單號", paramType = "path", dataType = "string"),
	})
	public Result<UserConcertTicketInfoVO> ticketDetail(@ApiIgnore @LoginUser Long loginUserId, @PathVariable String orderNo) {
		return Result.data(concertOrderService.getUserConcertTicketInfoDetail(loginUserId, orderNo));
	}

	@ApiOperation("發送郵箱驗證碼")
	@PostMapping("/sendEmailVerificationCode")
	public Result<Boolean> sendEmailVerificationCode(@RequestBody ConcertEmailVerifyDTO dto) {
		return Result.data(concertActivityService.sendEmailVerificationCode(dto.getActivityId(), dto.getMail()));
	}

	@ApiOperation("下單")
	@PostMapping("/placeOrder")
	public Result<ConcertPlaceOrderResultVO> placeOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ConcertTicketOrderDTO dto) {
		return concertOrderService.placeOrder(loginUserId, dto);
	}

	@ApiOperation(value = "取消訂單", notes = "傳訂單號")
	@PostMapping("/cancelOrder")
	public Result cancelOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ConcertPayOrderDTO dto) {
		return concertOrderService.cancelOrder(loginUserId, dto.getOrderNo());
	}

	@ApiOperation(value = "支付訂單")
	@PostMapping("/payOrder")
	@RedisLock(value = "ConcertPayOrderLock:", param = "#loginUserId")
	public Result<ConcertPayOrderResultVO> payOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ConcertPayOrderDTO dto) {
		return concertOrderService.payOrder(loginUserId, dto);
	}

	@ApiOperation(value = "校驗學生會會員", notes = "傳活動ID，門票ID以及郵箱")
	@PostMapping("/checkStudentUnionMember")
	public Result<Boolean> checkStudentUnionMember(@RequestBody ConcertTicketOrderDTO dto) {
		return Result.data(concertTicketService.checkStudentUnionMember(dto));
	}

	@ApiOperation(value = "檢票", notes = "傳訂單號")
	@PostMapping("/wicket")
	public Result<Boolean> wicket(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ConcertPayOrderDTO dto) {
		return concertOrderService.wicket(loginUserId, dto.getOrderNo());
	}

	@ApiOperation("檢票獲取詳情")
	@GetMapping("/wicket/{orderNo}")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "orderNo", value = "訂單號", paramType = "path", dataType = "string"),
	})
	public Result<UserConcertTicketInfoVO> wicket(@ApiIgnore @LoginUser Long loginUserId,@PathVariable String orderNo) {
		return concertOrderService.getWicketTicketDetail(loginUserId, orderNo);
	}

	@ApiOperation(value = "未付款訂單", notes = "傳訂單號")
	@GetMapping("/getUnpaidOrder")
	public Result<ConcertPlaceOrderResultVO> getUnpaidOrder(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(concertOrderService.getUnpaidOrder(loginUserId));
	}

	@ApiOperation(value = "退票詳情", notes = "傳訂單號")
	@GetMapping("/refund/detail/{orderNo}")
	public Result<ConcertRefundVO> refundDetail(@ApiIgnore @LoginUser Long loginUserId,@PathVariable String orderNo) {
		return concertRefundOrderService.calculateRefund(loginUserId, orderNo);
	}

	@ApiOperation(value = "退票", notes = "傳訂單號")
	@GetMapping("/refund/{orderNo}")
	@RedisLock(value = "ConcertRefundTicketOrderLock:", param = "#orderNo")
	public Result refundTicketOrder(@ApiIgnore @LoginUser Long loginUserId, @PathVariable String orderNo) {
		return concertRefundOrderService.refundTicketOrder(loginUserId, orderNo);
	}
}
