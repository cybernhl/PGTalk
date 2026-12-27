package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PG支付解析数据DTO
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PayAnalyzeDataDTO implements Serializable {

    @ApiModelProperty("商户Id")
    private String mchId;

    @ApiModelProperty("加密数据")
    private String data;
}
