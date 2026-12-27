package org.springblade.feed.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * life搜索
 *
 * @author Tyd
 * @date 2021/04/15 14:11
 */
@Data
public class LifeSearchDTO implements Serializable {

    @ApiModelProperty("搜索关键字")
    private String keyword;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageNo;

    @ApiModelProperty(value = "每页显示条数", example = "20")
    private Integer pageSize;
}
