package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springblade.common.model.dto.PageDTO;

/**
 * @author azx
 * @date 2021/03/19 10:57
 */
@Getter
@Setter
public class VoiceChatUserPageDTO extends PageDTO {

    @ApiModelProperty(value = "类型 1：推荐Hot区 2: 推荐New区 3：发现Hot区 4: 发现New区 5: 我追踪的， 6: 追踪我的")
    private Integer type;

    @ApiModelProperty(value = "nickName")
	private String nickName;
}
