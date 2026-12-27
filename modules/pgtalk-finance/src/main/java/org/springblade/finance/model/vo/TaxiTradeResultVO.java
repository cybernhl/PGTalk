package org.springblade.finance.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 的士交易响应
 *
 * @author Tyd
 * @date 2021/02/02 10:36
 */
@Data
public class TaxiTradeResultVO implements Serializable {

    private String rmsg;

    private String S;

    private String rd;

    private String cs;

    private List<TaxiTradeDataVO> TransData;
}
