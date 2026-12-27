package org.springblade.finance.model.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author Tyd
 * @date 2020/07/29 18:28
 */
@Getter
@Setter
public class TxBankResponse {
    private String TransactionNo;
    private String TDATE;
    private String SIGN;
    private String AMT;
    private String TRNACTNO;
    private String TXNCODE;
    private String SDATE;
    private String TIME;
    private String OUTBANK;
    private String OUTACTNO;
}
