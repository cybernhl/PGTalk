package org.springblade.finance.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 水位
 *
 * @author Tyd
 * @date 2020/12/16 16:56
 */
@Data
public class MohistDTO implements Serializable {
    private String StoreSernum;
    private String PlatForm;
    private String WorkID;
    private String UID;
    private String PID;
    private String PayStyle;
    private String Barcode;
    private String TrMoney;
    private String Method;
    private String Version;
    private String Virtual;
    private String AccountID;
}
