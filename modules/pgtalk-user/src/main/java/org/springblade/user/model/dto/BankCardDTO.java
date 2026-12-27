package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 银行卡DTO
 *
 * @author Tyd
 * @date 2020/12/03 10:58
 */
@ApiModel
@Data
public class BankCardDTO implements Serializable {


    /**
     * 主鍵
     */
    @ApiModelProperty("主鍵")
    private Long id;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long userId;

    /**
     * 银行卡号
     */
    @ApiModelProperty("银行卡号")
    private String cardNo;

    /**
     * 银行名称
     */
    @ApiModelProperty("银行名称")
    private String bankName;

    /**
     * 户名
     */
    @ApiModelProperty("户名")
    private String account;

    /**
     * 开户行名称
     */
    @ApiModelProperty("开户行名称")
    private String bankBranchName;

    /**
     * 银行卡图片
     */
    @ApiModelProperty("银行卡图片")
    private String bankUrl;
}
