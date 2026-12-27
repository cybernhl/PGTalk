package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PG支付域名校验DTO
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PayDomainDTO implements Serializable {

    @ApiModelProperty("商户Id")
    private String mchId;

    @ApiModelProperty("域名")
    private String domain;
}
