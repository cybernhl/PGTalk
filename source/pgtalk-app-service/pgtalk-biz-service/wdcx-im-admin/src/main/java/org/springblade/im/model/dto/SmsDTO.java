package org.springblade.im.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/09/24 9:57
 */
@Data
@ApiModel(value = "SmsDTO对象", description = "发送短信")
public class SmsDTO {

	@ApiModelProperty("短信名称")
	private String name;

	@ApiModelProperty("csv文件地址")
	private String fileUrl;

	@ApiModelProperty(value = "用户id", notes = "逗号分隔", example = "24603,12912")
	private String userIds;

	@ApiModelProperty(value = "短信內容")
	private String smsContent;
}
