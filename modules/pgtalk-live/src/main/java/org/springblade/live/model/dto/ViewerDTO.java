package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 主播
 *
 * @author Tyd
 * @date 2021/01/16 17:18
 */
@Data
public class ViewerDTO implements Serializable {

    /**
     * 主播Id
     */
    @ApiModelProperty(value = "主播Id", required = true)
    private Long liveId;

	@ApiModelProperty(value = "页码", required = true)
	private Integer pageNo = 1;

	@ApiModelProperty(value = "条数", required = true)
	private Integer pageSize = Integer.MAX_VALUE;

	public int getPageNo() {
		return (this.pageNo - 1) * this.pageSize;
	}
}
