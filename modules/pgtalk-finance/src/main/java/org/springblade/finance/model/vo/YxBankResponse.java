package org.springblade.finance.model.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author Tyd
 * @date 2020/07/29 18:28
 */
@Getter
@Setter
public class YxBankResponse {
    private String seq;
    private String amt;
    private String ctl;
    private String tdate;
    private String ttime;
    private String bkid;
    private String stan;
    private String obkid;
    private String oacno;
    private String tell;
    private String oname;
}
