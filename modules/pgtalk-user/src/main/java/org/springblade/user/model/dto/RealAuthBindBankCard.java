package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.user.dto.RealAuthDTO;

import java.io.Serializable;

/**
 * 实名认证绑定银行卡接口
 *
 * @author Tyd
 * @date 2020/11/02 20:12
 */
@ApiModel
@Data
public class RealAuthBindBankCard implements Serializable {

    @ApiModelProperty("实名认证")
    private RealAuthDTO realAuthDTO;

    @ApiModelProperty("银行卡")
    private BankCardDTO userBankCard;
}
