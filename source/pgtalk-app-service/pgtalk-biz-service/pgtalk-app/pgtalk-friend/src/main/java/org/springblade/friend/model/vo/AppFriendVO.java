package org.springblade.friend.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.user.entity.UserSetting;

import java.io.Serializable;

/**
 * 用户实体
 *
 * @author Tyd
 * @date 2021/04/23 20:15
 */
@Data
public class AppFriendVO implements Serializable {

	@ApiModelProperty(value = "主键")
	private Long id;

	@ApiModelProperty(value = "姓名")
	private String name;

	@ApiModelProperty(value = "昵称")
	private String nickName;

	@ApiModelProperty(value = "电话")
	private String extendData;

	@ApiModelProperty(value = "邮箱")
	private String mail;

	@ApiModelProperty(value = "性别0女1男")
	private String sex;

	@ApiModelProperty(value = "生日")
	private Long birthday;

	@ApiModelProperty(value = "签名")
	private String sign;

	@ApiModelProperty(value = "头像class或者url")
	private String headUrl;

	@ApiModelProperty(value = "朋友圈背景")
	private String feedBackImage;

	@ApiModelProperty(value = "用户设置")
	private UserSetting userSetting;

	@ApiModelProperty(value = "是否星标好友")
	private Integer isStar;

	@ApiModelProperty(value = "是否设置免打扰")
	private Integer receiveTip;

	@ApiModelProperty(value = "我的朋友圈对好友权限 0 不可看 1可看")
	private Integer feedPrivUser;

	@ApiModelProperty(value = "好友的朋友圈 1看 0 不看")
	private Integer feedPrivFriend;

	@ApiModelProperty(value = "是否黑名单 0 不是黑名单 1 黑名单")
	private Integer isBlack;

	@ApiModelProperty(value = "阅后即焚开启状态 0 未开启  1 开启")
	private Integer snapchat;

	@ApiModelProperty(value = "截屏通知开启状态 0 关闭 1 开启")
	private Integer screen;

	@ApiModelProperty(value = "备注名称")
	private String remark;

	@ApiModelProperty(value = "好友截屏通知开启状态 0 关闭 1 开启")
	private Integer fscreen;

	@ApiModelProperty(value = "用户标记")
	private String marks;

	private String IMNo;

	@ApiModelProperty(value = "好友状态 0 非好友 1 我申請加對方為好友 2 已是好友 3 對方申請加我為好友")
	private Integer friendStatus;

	@ApiModelProperty(value = "官方账号标识 0 否 1 是")
	private Integer isOfficialStar;
}
