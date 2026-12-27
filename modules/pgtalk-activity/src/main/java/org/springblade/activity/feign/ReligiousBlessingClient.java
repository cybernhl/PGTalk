package org.springblade.activity.feign;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import org.springblade.activity.service.IReligiousBlessingConfigService;
import org.springblade.activity.service.IReligiousBlessingOrderService;
import org.springblade.activity.service.IReligiousBlessingRecordService;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.entity.ReligiousBlessingOrder;
import org.springblade.im.activity.feign.IReligiousBlessingClient;
import org.springblade.im.activity.vo.ReligiousPayOrderVO;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.enums.LineRechargeStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;

/**
 * 宗教祈福
 *
 * @author Tyd
 * @date 2022/01/10 11:17
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class ReligiousBlessingClient implements IReligiousBlessingClient {

	@Autowired
	private IReligiousBlessingOrderService religiousBlessingOrderService;

	@Autowired
	private IReligiousBlessingRecordService religiousBlessingRecordService;

	@Autowired
	private IReligiousBlessingConfigService religiousBlessingConfigService;

	@Override
	public R<ReligiousBlessingConfig> getReligiousBlessingConfig(Long templeId) {
		return R.data(religiousBlessingConfigService.getReligiousBlessingConfig(templeId));
	}

	@Override
	public R<ReligiousBlessingOrder> getReligiousBlessingOrder(Long userId, String orderNo) {
		ReligiousBlessingOrder religiousBlessingOrder = religiousBlessingOrderService.lambdaQuery().eq(ReligiousBlessingOrder::getId, orderNo).eq(ReligiousBlessingOrder::getUserId, userId).one();
		if (Func.isEmpty(religiousBlessingOrder)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(religiousBlessingOrder);
	}

	@Override
	public void updateReligiousBlessingOrderStatus(String orderNo, Integer code) {
		boolean update = religiousBlessingOrderService.update(Wrappers.<ReligiousBlessingOrder>lambdaUpdate()
			.eq(ReligiousBlessingOrder::getId, orderNo)
			.set(code == 501, ReligiousBlessingOrder::getPayStatus, LineRechargeStatus.CANCEL.getCode())
			.set(code == 502, ReligiousBlessingOrder::getPayStatus, LineRechargeStatus.FILE.getCode())
			.set(ReligiousBlessingOrder::getUpdateTime, LocalDateTime.now())
		);
		if (update) {
			if (code == 501) {
				religiousBlessingRecordService.updateBlessingRecordPayStatus(null, orderNo, LineRechargeStatus.CANCEL.getCode());
			}
			if (code == 502) {
				religiousBlessingRecordService.updateBlessingRecordPayStatus(null, orderNo, LineRechargeStatus.FILE.getCode());
			}
		}
	}

	@Override
	public R<ReligiousPayOrderVO> religiousBlessingPaySuccess(ReligiousBlessingOrder blessingOrder) {
		return R.data(religiousBlessingOrderService.religiousBlessingPaySuccess(blessingOrder));
	}

}
