package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 粉丝列表
 *
 * @author Tyd
 * @date 2021/01/20 10:37
 */
@Getter
@Setter
public class FansListDTO {

    @ApiModelProperty(value = "页码")
    private Integer pageNo;

    @ApiModelProperty(value = "条数")
    private Integer pageSize;
}
