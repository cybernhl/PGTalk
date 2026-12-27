package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *
 *
 * @author LGQ
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum InvoiceReqUrlEnum {

	開立發票("/Issue", "開立發票"),
	延遲開立發票("/DelayIssue", "延遲開立發票"),
	手機條碼驗證("/CheckBarcode", "手機條碼驗證"),
	發票明細("/GetIssue", "發票明細"),
	觸發開立發票("/TriggerIssue", "觸發開立發票"),
	作廢發票("/Invalid", "作廢發票"),
	;

    private String code;
    private String value;

}
