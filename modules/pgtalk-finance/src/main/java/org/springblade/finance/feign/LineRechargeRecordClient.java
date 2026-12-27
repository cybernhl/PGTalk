package org.springblade.finance.feign;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.LineRechargeRecordService;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.enums.LineRechargeStatus;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.feign.ILineRechargeRecordClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/04/28 11:24
 */
@ApiIgnore()
@RestController
public class LineRechargeRecordClient implements ILineRechargeRecordClient {
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private LineRechargeRecordService lineRechargeRecordService;

	@Override
	public void sendRechargeNotification(Long userId, String type, BigDecimal amount) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isNotEmpty(user)) {
			ImMessage msg = msgFactory.rechargeNotice(userId, type, amount, user);
			producerManger.sendForwardAndStoreMsg(msg, userId);
		}
	}

	@Override
	public R<LineRechargeRecord> getLineRechargeByFlowNo(String flowNo, Integer payStatus) {
		LineRechargeRecord lineRechargeByFlowNo = lineRechargeRecordService.getLineRechargeByFlowNo(flowNo, payStatus);
		if (Func.isEmpty(lineRechargeByFlowNo)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(lineRechargeByFlowNo);
	}

	@Override
	public R<Long> saveLineRechargeRecord(LineRechargeRecord lineRechargeRecord) {
		boolean save = lineRechargeRecordService.save(lineRechargeRecord);
		if (save) {
			return R.data(lineRechargeRecord.getId());
		}
		return R.status(save);
	}

	@Override
	public void updateLineRechargeRecordStatus(String orderNo, Integer code) {
		lineRechargeRecordService.update(Wrappers.<LineRechargeRecord>lambdaUpdate()
			.eq(LineRechargeRecord::getFlowNo, orderNo).eq(LineRechargeRecord::getRemittanceType, "creditCard")
			.set(code == 501, LineRechargeRecord::getStatus, LineRechargeStatus.CANCEL.getCode())
			.set(code == 502, LineRechargeRecord::getStatus, LineRechargeStatus.FILE.getCode())
			.set(LineRechargeRecord::getUpdateTime, System.currentTimeMillis())
		);
	}

	@Override
	public R buyPgpCreditCardPaySuccess(LineRechargeRecord lineRechargeRecord) {
		lineRechargeRecordService.processRemittanceAfter(MoneyTypeEnum.信用卡充值.getCode(), "creditCard", MoneyTypeEnum.信用卡充值.getValue(), lineRechargeRecord);
		return R.status(true);
	}

	@Override
	public R getLineRechargeRecordList(long userId, int pageNo) {
		return R.data(lineRechargeRecordService.getLineRechargeRecordList(userId,pageNo));
	}

	@Override
	public R<BigDecimal> getListByUserId(long userId,long rechargeId, long startTime, long endTime) {
		BigDecimal count = lineRechargeRecordService.getListByUserId(userId, rechargeId, startTime, endTime);
		if (count == null){
			count = BigDecimal.valueOf(0);
		}
		return  R.data(count);
	}
}
