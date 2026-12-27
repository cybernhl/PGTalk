package org.springblade.third.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 通用请求实体类
 *
 * @author Tyd
 * @date 2019/5/13 19:12
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class CommonRequestDTO implements Serializable {


    @ApiModelProperty(value = "第三方应用的平台ID")
    @JsonProperty("App_Id")
    private String app_Id;

    @ApiModelProperty(value = "数据体")
    @JsonProperty("Input_Data")
    private String input_Data;

    @ApiModelProperty(value = "随机正整数")
    private String nonce;

    @ApiModelProperty(value = "时间戳")
    private String timestamp;

    @ApiModelProperty(value = "签名")
    private String signature;

    @ApiModelProperty(value = "用戶ID")
    private String uid;


}
