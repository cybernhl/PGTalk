package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author Tyd
 * @date 2021/03/18 16:42
 */
@Data
@Accessors(chain = true)
public class VoiceChatSubscribe {

    private long userId;
    private String headUrl;
    private String nickName;
    private String sign;
	@ApiModelProperty(value = "官方账号标识 0 否 1 是")
	private Integer isOfficialStar;
}
