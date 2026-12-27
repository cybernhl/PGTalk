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
public class TaxiResultVO implements Serializable {

    private Integer ENCRYPTION;

    private Integer FORMAT;

    private String VAUCHER;

    private String DATA;
}
