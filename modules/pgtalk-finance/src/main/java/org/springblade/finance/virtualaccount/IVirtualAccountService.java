package org.springblade.finance.virtualaccount;

import org.joda.time.DateTime;
import org.springblade.im.finance.enums.BankAccountType;
import org.springframework.transaction.annotation.Transactional;

public interface IVirtualAccountService {

    default String getOrderKey() {
        DateTime now = DateTime.now();
        return PayConfig.ORDER_CACHE_KEY + getType().name() + ":" + now.toString("YYYY-MM-dd");
    }

    /**
     * 实例所支持的状态类型
     * @return
     */
    BankAccountType getType();

    /**
     * 获取检验码
     */
    String getFinalOrderNo(String identificationCode, int payMoney);

    /**
     * 回调
     * @param params
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    Object callback(String params);
}
