package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 演唱會訂單
 *
 * @author Tyd
 * @date 2022/02/09 17:54
 */
@Data
public class ConcertTicketOrderDTO implements Serializable {

	@ApiModelProperty(value = "活動ID")
	private Long activityId;

	@ApiModelProperty(value = "場次ID")
	private Long scheduleId = 0L;

	@ApiModelProperty(value = "門票ID")
	private Long ticketId;

	@ApiModelProperty(value = "姓名")
	private String fullName;

	@ApiModelProperty(value = "身份號碼")
	private String idNumber;

	@ApiModelProperty(value = "手機號")
	private String phone;

	@ApiModelProperty(value = "郵箱")
	private String mail;

	@ApiModelProperty(value = "郵箱碼")
	private String mailVerifyCode;

	@ApiModelProperty("證件正面照")
	private String frontUrl;

	@ApiModelProperty("背面照")
	private String behindUrl;

	@ApiModelProperty(value = "是否購買陪同票 0 否 1 是")
	private Integer accompany = 0;
}
