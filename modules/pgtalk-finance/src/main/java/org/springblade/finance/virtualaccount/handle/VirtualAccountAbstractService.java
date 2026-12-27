package org.springblade.finance.virtualaccount.handle;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.IsEnable;
import org.springblade.finance.service.LineRechargeRecordService;
import org.springblade.finance.service.TransferBankService;
import org.springblade.finance.virtualaccount.IVirtualAccountService;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.entity.TransferBank;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 虚拟银行
 *
 * @author Tyd
 * @date 2021/04/20 16:12
 */
@Slf4j
public abstract class VirtualAccountAbstractService implements IVirtualAccountService {

    @Autowired
    private LineRechargeRecordService lineRechargeRecordService;

    @Autowired
    private TransferBankService transferBankService;

    /**
     * 处理汇款
     * @param account
     * @param record
     */
    public void processRemittance(String account, LineRechargeRecord record) {
        TransferBank bank = transferBankService.getById(record.getBankId());
        if (Objects.isNull(bank)) {
            lineRechargeRecordService.updateById(record);
            return;
        }
        if (IsEnable.isEnable(bank.getRealAuth())) {
            // 需要实名认证不自动上分
            lineRechargeRecordService.updateById(record);
        } else {
            // 非实名认证自动上分
			lineRechargeRecordService.processRemittanceAfter(MoneyTypeEnum.CZ.getCode(), "hk", "ATM汇款儲值", record);
        }
    }

	/**
	 * 汇款自动上分
	 *
	 * @param record
	 */
	protected void processRemittanceAfter(LineRechargeRecord record) {
		// 非实名认证自动上分
		lineRechargeRecordService.processRemittanceAfter(MoneyTypeEnum.CZ.getCode(), "hk", "ATM汇款儲值", record);
	}
}
