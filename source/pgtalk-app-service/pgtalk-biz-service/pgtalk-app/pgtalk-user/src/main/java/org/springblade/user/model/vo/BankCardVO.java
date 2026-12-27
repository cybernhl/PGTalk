package org.springblade.user.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 银行卡
 *
 * @author Tyd
 * @date 2020/11/02 16:28
 */
@Data
public class BankCardVO implements Serializable {

    @ApiModelProperty("用户id")
    private Long userId;
    @ApiModelProperty("银行卡号")
    private String cardNo;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty("户名")
    private String account;
    @ApiModelProperty("支行名称")
    private String bankBranchName;
    @ApiModelProperty("银行卡图片")
    private String bankUrl;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("状态 0 审核中 1 成功 2 失败")
    private Integer status;
}
