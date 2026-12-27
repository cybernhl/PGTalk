package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 祈福訂單
 *
 * @author Tyd
 * @date 2022/01/06 14:45
 */
@Data
public class BlessingOrderDTO implements Serializable {

	@ApiModelProperty("祈福者詳情")
	private List<ReligiousBlessingInfo> records;

	@ApiModelProperty(value = "寺廟ID")
	private Long templeId;

}
