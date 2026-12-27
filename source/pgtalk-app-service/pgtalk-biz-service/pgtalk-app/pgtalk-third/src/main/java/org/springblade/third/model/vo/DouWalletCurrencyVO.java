package org.springblade.third.model.vo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 币别vo
 *
 * @author Tyd
 * @date 2021/03/04 9:58
 */
@Data
public class DouWalletCurrencyVO implements Serializable {

    @JSONField(name = "currency_id")
    private String currencyId;

    private String name;

    @JSONField(name = "convert_rate")
    private BigDecimal convertRate;

    @JSONField(name = "rate_set_time")
    private String rateSetTime;
}
