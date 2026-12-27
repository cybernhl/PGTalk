package org.springblade.finance.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 中信超商
 *
 * @author Tyd
 * @date 2021/03/27 11:32
 */
@Data
public class ZxBarCodeVO implements Serializable {

    String firstBarCode;
    String firstBarCodeBase64;
    String secondBarCode;
    String secondBarCodeBase64;
    String thirdBarCode;
    String thirdBarCodeBase64;
}
