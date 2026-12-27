package org.springblade.feed.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * Life黑名單
 *
 * @author Tyd
 * @date 2022/01/21 17:50
 */
@Data
public class LifeBlackDTO implements Serializable {

	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID", hidden = true)
	private Long userId;
	/**
	 * 關聯ID
	 */
	@ApiModelProperty(value = "關聯ID")
	private Long associateId;
	/**
	 * 關聯類型 0 動態 1 用戶
	 */
	@ApiModelProperty(value = "關聯類型 0 動態 1 用戶")
	private Integer associateType;
}
