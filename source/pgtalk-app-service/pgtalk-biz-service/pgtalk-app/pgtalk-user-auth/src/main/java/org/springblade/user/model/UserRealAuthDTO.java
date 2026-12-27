package org.springblade.user.model;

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
	@ApiModelProperty(value = "被查驗者統號，10 碼", required = true, example = "X123456789")
	@NotNull
	@Pattern(regexp = "^.{10}$", message = "只能輸入長度為10的字符")
	private String personId;
	@NotNull
	@ApiModelProperty(value = "領補換類別代碼 (0=未領 1=領證 2=補證 3=換證)", required = true, example = "1")
	@Pattern(regexp = "^.$", message = "只能輸入長度為1的字符")
	@Size(min = 1, max = 1)
	private String applyCode;
	@NotNull
	@ApiModelProperty(value = "發證日期，民國格式 7 碼", required = true, example = "1070102")
	@Pattern(regexp = "^.{7}$", message = "只能輸入長度為7的字符")
	private String applyYyymmdd;
	@NotNull
	@ApiModelProperty(value = "發證地點行政區域代碼，5 碼", required = true, example = "65000")
	@Pattern(regexp = "^.{5}$", message = "只能輸入長度為5的字符")
	private String issueSiteId;
	@NotNull
	@ApiModelProperty(value = "姓名" ,required = true, example = "周杰倫")
	@Length(min = 1, max = 255)
	private String realName;


}
