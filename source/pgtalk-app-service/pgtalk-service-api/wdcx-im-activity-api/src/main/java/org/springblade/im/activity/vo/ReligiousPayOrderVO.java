package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 宗教祈福支付結果
 *
 * @author Tyd
 * @date 2022/01/06 11:17
 */
@Data
@Accessors(chain = true)
public class ReligiousPayOrderVO implements Serializable {

	@ApiModelProperty(value = "寺廟ID")
	private Long templeId;

	@ApiModelProperty(value = "訂單編號")
	private String orderNo;

	@ApiModelProperty(value = "點燈背景圖")
	private String lightUpBackGroundImg;

	@ApiModelProperty(value = "點燈完成圖")
	private String lightUpFinishImg;

	@ApiModelProperty(value = "提醒說明事項")
	private String reminderDesc;
}
