package org.springblade.third.model.lalamove.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 站点信息
 *
 * @author Tyd
 * @date 2021/09/17 16:29
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class Deliveries implements Serializable {
	@ApiModelProperty("位置")
	private String position;
	@ApiModelProperty("姓名")
	private String name;
	@ApiModelProperty("联系电话")
	private String phone;
	@ApiModelProperty("纬度")
	private String latitude;
	@ApiModelProperty("经度")
	private String longitude;
	@ApiModelProperty("详细地址")
	private String address;
	@ApiModelProperty("收货备注")
	private String remarks;
}
