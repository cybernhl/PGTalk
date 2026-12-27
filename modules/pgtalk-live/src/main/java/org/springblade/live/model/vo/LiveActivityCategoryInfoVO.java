package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播活動分類
 *
 * @author Tyd
 * @date 2022-12-16 16:06
 */
@Data
@AllArgsConstructor
public class LiveActivityCategoryInfoVO implements Serializable {

    @ApiModelProperty(value = "分類ID")
    private Long categoryId;
    @ApiModelProperty(value = "分類名")
    private String categoryName;
}
