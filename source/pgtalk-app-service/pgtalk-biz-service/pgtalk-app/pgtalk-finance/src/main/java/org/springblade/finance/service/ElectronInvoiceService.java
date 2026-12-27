package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.entity.ElectronInvoice;

import java.math.BigDecimal;

/**
 * <p>
 * 電子發票信息記錄 服务类
 * </p>
 *
 * @author azx
 * @since 2021-04-09
 */
public interface ElectronInvoiceService extends IService<ElectronInvoice> {

	Result createInvoice(Long userId, String transactionId, Integer bizType, BigDecimal amount);

	Result liveCreateInvoiceByDiamondPurchaseRecord(DiamondPurchaseRecord diamondPurchaseRecord);

	void invoiceVoid(Long userId, String rechargeId, Integer bizType, String reason);
}
