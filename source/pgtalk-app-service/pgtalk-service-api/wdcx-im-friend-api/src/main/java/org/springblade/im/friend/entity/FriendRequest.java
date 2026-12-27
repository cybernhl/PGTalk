package org.springblade.im.friend.entity;

/**
 * @author Tyd
 * @date 2021/05/14 18:44
 */

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体类
 *
 * @author BladeX
 * @since 2021-05-14
 */
@Data
@TableName("im_friend_request")
@ApiModel(value = "FriendRequest对象", description = "FriendRequest对象")
public class FriendRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@ApiModelProperty("用戶ID")
	private Long userId;
	@ApiModelProperty("好友ID")
	private Long friendId;
	@ApiModelProperty("申請備註")
	private String applyRemark;
	@ApiModelProperty("申請狀態 0 邀請中 1 已同意 2 已拒絕")
	private Integer applyStatus;
	@ApiModelProperty("申請時間")
	private LocalDateTime createTime;
	@ApiModelProperty("更新時間")
	private LocalDateTime updateTime;


}

