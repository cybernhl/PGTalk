package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.feign.ILineRechargeClient;
import org.springblade.im.service.ILineRechargeRecordService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 匯款
 *
 * @author Tyd
 * @date 2020/11/05 14:21
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class LineRechargeClient implements ILineRechargeClient {

	private ILineRechargeRecordService lineRechargeRecordService;

	@Override
	public R cancelRemittanceOrder() {
		return lineRechargeRecordService.cancelRemittanceOrder();
	}

	@Override
	public R cancelExpiredRemittanceOrder(String remittanceType, Integer minute) {
		return lineRechargeRecordService.cancelRemittanceOrder(remittanceType, minute);
	}
}
