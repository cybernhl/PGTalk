package org.springblade.im.feed.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author azx
 * @date 2021/03/18 14:21
 */
@Data
@Accessors(chain = true)
public class FeedSubscribe implements Serializable {
    private long userId;
    private String headUrl;
    private String nickName;
    private String sign;
	/**
	 * 是否追踪：0： 否， 1： 已追踪 2: 自己的life或者好友
	 */
	private int subscribeStatus;

	@ApiModelProperty(value = "官方账号标识 0 否 1 是")
	private Integer isOfficialStar;
}
