package org.springblade.common.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserSetting;

import java.io.Serializable;

/**
 * 用户实体
 *
 * @author Tyd
 * @date 2021/04/23 20:15
 */
@Data
public class AppUserVO implements Serializable {

	@ApiModelProperty(value = "主键")
	private Long id;

	@ApiModelProperty(value = "姓名")
	private String name;

	@ApiModelProperty(value = "昵称")
	private String nickName;

	@ApiModelProperty(value = "电话")
	private String mobile;

	@ApiModelProperty(value = "邮箱")
	private String mail;

	@ApiModelProperty(value = "性别0女1男")
	private String sex;

	@ApiModelProperty(value = "生日")
	private Long birthday;

	@ApiModelProperty(value = "签名")
	private String sign;

	@ApiModelProperty(value = "0不在线1在线")
	private Integer isOnline;

	@ApiModelProperty(value = "加好友是否要认证")
	private Integer needAuth;

	@ApiModelProperty(value = "手机号能搜索")
	private Integer searchMobile;

	@ApiModelProperty(value = "新消息通知")
	private Integer newNotification;

	@ApiModelProperty(value = "备注")
	private String detail;

	@ApiModelProperty(value = "0未认证1已认证")
	private Integer isAuth;

	@ApiModelProperty(value = "头像class或者url")
	private String headUrl;

	@ApiModelProperty(value = "推荐人")
	private Long recommandUserId;

	@ApiModelProperty(value = "朋友圈背景")
	private String feedBackImage;

	@ApiModelProperty(value = "状态")
	private Integer status;

	@ApiModelProperty(value = "是否商家 0 否 1 是")
	private Integer isBusiness;

	@ApiModelProperty(value = "手机条码")
	private String phoneCode;

	@ApiModelProperty(value = "用户设置")
	private UserSetting userSetting;

	@ApiModelProperty(value = "二维码找到我开启状态")
	private Integer searchQrcode;

	@ApiModelProperty(value = "用户戳一戳（震一震）开关 0 关闭 1开启")
	private Integer isRock;

	private Integer has_qq;
	private Integer has_wexin;
	private Integer has_weibo;
	private Integer has_jz;
	private Integer has_fbs;
	private Integer has_dw;

	private String IMNo;

	@ApiModelProperty(value = "官方账号标識")
	private Integer isOfficialStar;

	@ApiModelProperty(value = "是否開啓勿擾模式 0 关闭 1开启")
	private Integer isTurnOnDoNotDisturb;

	@ApiModelProperty(value = "勿擾模式規則", example = "09:00-22:00")
	private String turnOnDoNotDisturbRule;

	/**
	 * 是否開啓查看粉絲列表
	 */
	@ApiModelProperty(value = "是否開啓查看粉絲列表  0 關閉 1 開啓")
	private Integer isFansShow;
}
