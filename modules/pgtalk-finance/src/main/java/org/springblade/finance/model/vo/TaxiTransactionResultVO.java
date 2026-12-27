package org.springblade.finance.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 的士交易响应
 *
 * @author Tyd
 * @date 2021/02/02 10:36
 */
@Data
public class TaxiTransactionResultVO implements Serializable {

    private Integer RESULT;

    private String REASON;

    private String CS;

    private String ID;
}
