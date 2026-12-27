package org.springblade.im.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 实名认证DTO
 *
 * @author Tyd
 * @date 2020/6/9 10:24
 */
@ApiModel
@Data
public class RealAuthDTO implements Serializable {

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
}
