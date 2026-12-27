package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家詳情
 *
 * @author Tyd
 * @date 2022/02/18 17:00
 */
@Data
public class BusinessDetailVO implements Serializable {

	@ApiModelProperty(value = "用户id")
	private Long userId;

	@ApiModelProperty(value = "商家昵称")
	private String nickName;

	@ApiModelProperty(value = "商家头像")
	private String avatar;

	@ApiModelProperty(value = "地区")
	private String countryName;

	@ApiModelProperty(value = "省")
	private String provinceName;

	@ApiModelProperty(value = "市")
	private String districtName;

	@ApiModelProperty(value = "地址")
	private String address;

	@ApiModelProperty(value = "類型")
	private String type;

	@ApiModelProperty(value = "緯度")
	private String latitude;

	@ApiModelProperty(value = "經度")
	private String longitude;
}
