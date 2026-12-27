package org.springblade.activity.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 祈福列表
 *
 * @author Tyd
 * @date 2022/01/07 15:57
 */
@Data
public class ReligiousBlessingRecordListVO implements Serializable {

	@ApiModelProperty(value = "記錄ID")
	private Long recordId;

	@ApiModelProperty(value = "燈名")
	private String lightName;

	@ApiModelProperty(value = "祈福者姓名")
	private String blessingName;

	@ApiModelProperty(value = "下單時間")
	private LocalDateTime createTime;

}
