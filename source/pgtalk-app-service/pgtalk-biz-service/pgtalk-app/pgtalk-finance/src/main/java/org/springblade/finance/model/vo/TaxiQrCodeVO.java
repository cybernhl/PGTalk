package org.springblade.finance.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 巴士二維碼
 *
 * @author Tyd
 * @date 2021/02/01 15:29
 */
@Data
public class TaxiQrCodeVO implements Serializable {

    /**
     * 企业识别码
     */
    private String CompanyID;

    /**
     * 流水号
     */
    private String sn;

    /**
     * 金额
     */
    private BigDecimal payment;

    /**
     * 任务编号
     */
    private String mission;

    /**
     * 队员编号
     */
    private String team_number;

}
