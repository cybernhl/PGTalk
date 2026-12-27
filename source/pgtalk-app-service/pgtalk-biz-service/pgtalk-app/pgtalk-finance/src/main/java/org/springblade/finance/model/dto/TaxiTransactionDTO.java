package org.springblade.finance.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 的士交易
 *
 * @author Tyd
 * @date 2021/02/01 14:29
 */
@Data
public class TaxiTransactionDTO implements Serializable {

    private String TRANSACTION_NO;
    private Integer RESULT;
    private Integer PAY_TYPE;
    private Integer AMOUNT;
    private String MEM_NO;
    private String ACCOUNT;
    private String TIME_STAMP;
    private String CODE;
    private String MESSAGE;
    private String Reserve1;
    private String CS;
    private String NOTIFICATION_MODE;
    private String JobID;
    private String Caller;
}
