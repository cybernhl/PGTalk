package org.springblade.im.friend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class FriendRequestVO implements Serializable {

	@ApiModelProperty("用戶ID")
	private Long userId;

	@ApiModelProperty("暱稱")
	private String nickName;

	@ApiModelProperty("頭像")
	private String headUrl;

	@ApiModelProperty(value = "官方账号标識")
	private Integer isOfficialStar;

	@ApiModelProperty("申請備註")
	private String applyRemark;

	@ApiModelProperty("申請備註")
	private Integer applyStatus;

	@ApiModelProperty("申請時間")
	private String createTime;
}
