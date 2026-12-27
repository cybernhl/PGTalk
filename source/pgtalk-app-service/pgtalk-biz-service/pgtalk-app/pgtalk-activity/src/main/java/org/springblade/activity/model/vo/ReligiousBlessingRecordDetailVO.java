package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 祈福詳情
 *
 * @author Tyd
 * @date 2022/01/07 15:57
 */
@Data
public class ReligiousBlessingRecordDetailVO implements Serializable {

	@ApiModelProperty(value = "祈福者姓名")
	private String blessingName;

	@ApiModelProperty(value = "祈福者地址")
	private String blessingAddress;

	@ApiModelProperty(value = "祈福者性別 1 男 2 女")
	private Integer blessingSex;

	@ApiModelProperty(value = "祈福者電話")
	private String blessingPhone;

	@ApiModelProperty(value = "祈福者生日")
	private String blessingBirthday;

	@ApiModelProperty(value = "時辰")
	private String blessingTime;

	@ApiModelProperty(value = "價格")
	private BigDecimal price;

	@ApiModelProperty(value = "是否點燈 0 否 1 是")
	private Integer lightUp;

	@ApiModelProperty(value = "燈位圖")
	private String lightUpImg;

	@ApiModelProperty(value = "感謝圖")
	private String thankImg;

	@ApiModelProperty(value = "燈位")
	private String lightUpPlace;

	@ApiModelProperty(value = "到期時間")
	private LocalDate expiredTime;

	@ApiModelProperty(value = "處理中圖示")
	private String processingImg;

}
