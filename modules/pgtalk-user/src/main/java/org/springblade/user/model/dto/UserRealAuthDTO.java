package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * @author Tyd
 * @date 2021/07/13 11:25
 */
@Data
@ApiModel(value = "自动身份验证表单参数")
public class UserRealAuthDTO {
	@NotNull
	private String personId;
	@NotNull
	@ApiModelProperty(value = "領補換類別代碼 (0=未領 1=領證 2=補證 3=換證)", required = true, example = "1")
	private String applyCode;
	@NotNull
	@ApiModelProperty(value = "發證日期，民國格式 7 碼", required = true, example = "1070102")
	private String applyYyymmdd;
	@NotNull
	@ApiModelProperty(value = "發證地點行政區域代碼，5 碼", required = true, example = "65000")
	private String issueSiteId;
	@NotNull
	@ApiModelProperty(value = "姓名" ,required = true, example = "周杰倫")
	private String realName;
	@NotNull
	private String frontUrl;   //正面照
}
