package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.entity.TransferBank;
import org.springblade.im.finance.vo.TransferBankVO;

import java.util.Map;

/**
 * <p>
 * 汇款银行卡管理 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-28
 */
public interface TransferBankService extends IService<TransferBank> {

	Result<PgPage<Map<String,Object>>> getTransferBankList(Long userId, Integer bankType, int pageNo, int pageSize);

    Result<PgPage<TransferBankVO>> payTypeList(Long userId, Integer bankType, int pageNo, int pageSize);

    Result getMaxRemittanceLimit();
}
