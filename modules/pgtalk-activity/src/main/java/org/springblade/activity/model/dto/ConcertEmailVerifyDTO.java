package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 演唱會郵箱驗證
 *
 * @author Tyd
 * @date 2022/02/09 16:33
 */
@Data
public class ConcertEmailVerifyDTO implements Serializable {

	@ApiModelProperty("活動ID")
	private Long activityId;

	@ApiModelProperty("郵箱")
	private String mail;

}
