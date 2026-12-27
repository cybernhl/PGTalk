package org.springblade.common.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用戶信息，及設置實體類
 */
@Data
public class AppUserSettingVO implements Serializable {

	/**
	 * 是否開啓勿擾模式
	 */
	@ApiModelProperty(value = "是否開啓勿擾模式 0 关闭 1开启")
	private Integer isTurnOnDoNotDisturb;

	/**
	 * 勿擾模式規則
	 */
	@ApiModelProperty(value = "勿擾模式規則", example = "09:00-22:00")
	private String turnOnDoNotDisturbRule;

	/**
	 * 是否開啓查看粉絲列表
	 */
	@ApiModelProperty(value = "是否開啓查看粉絲列表  0 關閉 1 開啓")
	private Integer isFansShow;
}
