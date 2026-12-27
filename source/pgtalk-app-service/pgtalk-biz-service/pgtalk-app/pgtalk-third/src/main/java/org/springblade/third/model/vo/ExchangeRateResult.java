package org.springblade.third.model.vo;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 返回结果集
 *
 * @author Tyd
 * @date 2019/6/10 14:11
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@XStreamAlias("ExchangeRateResult")
public class ExchangeRateResult implements Serializable {

    @XStreamAsAttribute
    private String ResultCode;

    @XStreamAlias("RateList")
    private List<ExchangeRate> RateList;

    @Data
    @NoArgsConstructor
    @Accessors(chain = true)
    @XStreamAlias("ExchangeRate")
    public class ExchangeRate {

        @XStreamAsAttribute
        private String CurrencyType;

        @XStreamAsAttribute
        private BigDecimal RateIn;

        @XStreamAsAttribute
        private BigDecimal RateOut;

        @XStreamAsAttribute
        private String UpdateDate;
    }

}
