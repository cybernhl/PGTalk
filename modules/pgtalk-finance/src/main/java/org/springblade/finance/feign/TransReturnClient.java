package org.springblade.finance.feign;

import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.finance.service.ConsumerTransferRecordService;
import org.springblade.finance.service.TransformAaService;
import org.springblade.finance.service.TransformService;
import org.springblade.im.finance.feign.ITransReturnClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author Tyd
 * @date 2021/04/28 16:51
 */
@ApiIgnore()
@RestController
public class TransReturnClient implements ITransReturnClient {

	@Autowired
	private TransformAaService transformAaService;
	@Autowired
	private TransformService transformService;
	@Autowired
	private ConsumerTransferRecordService consumerTransferRecordService;

	@Override
	public R aaTransReturn() {
		transformAaService.aaTransReturnThread();
		return R.status(true);
	}

	@Override
	@RedisLock("ReturnTransfer")
	public R transReturn() {
		transformService.updateCheckAndReturnTrans();
		return R.status(true);
	}

	@Override
	public R<Long> qrCodeCreditCardPaySuccess(Long userId, Long destId, String extendData, String associateId) {
		return consumerTransferRecordService.qrCodeCreditCardPaySuccess(userId, destId, extendData, associateId);
	}

	@Override
	public Integer getConsumerPresentation(Long userId, Long destId, String startTime, String endTime) {
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		LocalDateTime start = LocalDateTime.parse(startTime, fmt);
		LocalDateTime end = LocalDateTime.parse(endTime, fmt);
		Integer consumerPresentation = consumerTransferRecordService.getConsumerPresentation(userId, destId, start, end);
		return consumerPresentation;
	}
}
