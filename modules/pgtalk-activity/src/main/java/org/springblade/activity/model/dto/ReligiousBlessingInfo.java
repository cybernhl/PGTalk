package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 祈福信息
 *
 * @author Tyd
 * @date 2022/01/06 15:06
 */
@Data
public class ReligiousBlessingInfo implements Serializable {

	/**
	 * 祈福者ID
	 */
	@ApiModelProperty(value = "祈福者ID")
	private Long blessingId;

	/**
	 * 祈福者姓名
	 */
	@ApiModelProperty(value = "祈福者姓名")
	private String blessingName;
	/**
	 * 祈福者地址
	 */
	@ApiModelProperty(value = "祈福者地址")
	private String blessingAddress;
	/**
	 * 祈福者電話
	 */
	@ApiModelProperty(value = "祈福者電話")
	private String blessingPhone;
	/**
	 * 祈福者性別 1 男 2 女
	 */
	@ApiModelProperty(value = "祈福者性別 1 男 2 女")
	private Integer blessingSex;
	/**
	 * 祈福者生日
	 */
	@ApiModelProperty(value = "祈福者生日")
	private String blessingBirthday;
	/**
	 * 時辰
	 */
	@ApiModelProperty(value = "時辰")
	private String blessingTime;

}
