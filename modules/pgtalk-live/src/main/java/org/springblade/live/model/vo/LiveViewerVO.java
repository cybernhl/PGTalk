package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.im.live.dto.LiveUserInfo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 直播間觀眾列表
 *
 * @author Tyd
 * @date 2022/04/29 11:42
 */
@Data
@Accessors(chain = true)
public class LiveViewerVO implements Serializable {

	@ApiModelProperty("在線觀眾總數")
	private Long viewerTotal = 0L;

	@ApiModelProperty("小幫手")
	private List<LiveUserInfo> helpers = new ArrayList<>();

	@ApiModelProperty("觀眾")
	private List<LiveUserInfo> viewers = new ArrayList<>();
}
