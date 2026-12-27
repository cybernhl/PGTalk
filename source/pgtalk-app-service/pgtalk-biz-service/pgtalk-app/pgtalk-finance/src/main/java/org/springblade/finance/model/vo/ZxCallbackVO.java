package org.springblade.finance.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author Tyd
 * @date 2020/07/29 18:28
 */
@Data
public class ZxCallbackVO implements Serializable {

    private String TransactionNo;
    private String body;
    private String MsgID;
}
