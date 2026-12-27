package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.user.entity.ImUser;

import java.io.Serializable;
import java.util.List;

/**
 * app用户
 *
 * @author Tyd
 * @date 2020/09/09 15:15
 */
@Data
@ApiModel(description = "用户信息")
public class AppUserInfo implements Serializable {

	/**
	 * 用户基础信息
	 */
	@ApiModelProperty(value = "用户")
	private ImUser user;

	@ApiModelProperty(value = "角色ID")
	private String roleId;
	/**
	 * 角色集合
	 */
	@ApiModelProperty(value = "角色集合")
	private List<String> roles;
}
