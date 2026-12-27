package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/07/13 11:25
 */
@Data
@ApiModel(value = "自动身份验证表单参数")
public class UserRealAuthDTO {
	@ApiModelProperty(value = "被查驗者統號，10 碼", required = true, example = "X123456789")
	private String personId;
	@ApiModelProperty(value = "領補換類別代碼 (0=未領 1=領證 2=補證 3=換證)", required = true, example = "1")
	private String applyCode;
	@ApiModelProperty(value = "發證日期，民國格式 7 碼", required = true, example = "1070102")
	private String applyYyymmdd;
	@ApiModelProperty(value = "/發證地點行政區域代碼，5 碼", required = true, example = "65000")
	private String issueSiteId;
	@ApiModelProperty(value = "姓名")
	private String realName;


}
