package org.springblade.user.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 苹果支付
 *
 * @author Tyd
 * @date 2020/6/9 10:24
 */
@Data
public class RealAuthVO implements Serializable {

    @ApiModelProperty("用户id")
    private Long userId;
    @ApiModelProperty("姓名")
    private String realName;
    @ApiModelProperty("类型 0 身份证 1 护照")
    private Integer type;
    @ApiModelProperty("联系电话")
    private String contactNumber;
    @ApiModelProperty("证件号码")
    private String cardNo;
    @ApiModelProperty("正面照")
    private String frontUrl;
    @ApiModelProperty("背面照")
    private String behindUrl;
    @ApiModelProperty("状态 0 审核中 1 成功 2 失败 -1 未实名")
    private Integer status;
    @ApiModelProperty("失败原因")
    private String remark;

}
