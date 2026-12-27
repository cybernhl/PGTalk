package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 币种类型
 *
 * @author LGQ
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum CurrencyTypeEnum {

    HKT("HKT", "HKT"),
    VTT("VTT", "VTT"),
    NTD("NTD", "NTD");

    private String code;
    private String value;

}
