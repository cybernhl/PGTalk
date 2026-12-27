package org.springblade.feed.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springblade.common.model.dto.PageDTO;

/**
 * @author Tyd
 * @date 2021/04/15 16:16
 */
@Getter
@Setter
public class RecommendUserPageDTO extends PageDTO {

    @ApiModelProperty("是否弹框 0 否 1 是")
    private int type;

    @ApiModelProperty("0： 不顯示關注 1： 顯示關注")
	private Integer showType;
}
