package org.springblade.finance.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 墨攻
 *
 * @author Tyd
 * @date 2020/12/17 10:31
 */
@Data
public class MohistResultVO implements Serializable {


    /**
     * StoreSernum : AAA
     * PlatForm : mohist
     * Barcode : AAA96758568968477884624
     * TrMoney : 17944
     * SeMoney : 0
     * StMoney : 0
     * PayStyle : a
     * CardBIN :
     * CardLast4 :
     * Authentication :
     * Method : Save
     * ResponseTime : 2019-01-31 12:12:52
     * StatusCode : 0000
     * StatusDesc : 儲值成功
     */

    private String StoreSernum;
    private String PlatForm;
    private String Barcode;
    private String TrMoney;
    private String SeMoney;
    private String StMoney;
    private String PayStyle;
    private String CardBIN;
    private String CardLast4;
    private String Authentication;
    private String Method;
    private String ResponseTime;
    private String StatusCode;
    private String StatusDesc;

    public boolean isOk() {
        return "0000".equals(this.StatusCode);
    }
}
