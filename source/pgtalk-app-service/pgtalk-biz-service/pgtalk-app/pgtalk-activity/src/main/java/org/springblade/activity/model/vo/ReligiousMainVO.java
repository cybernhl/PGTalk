package org.springblade.activity.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 宗教祈福入口
 *
 * @author Tyd
 * @date 2022/01/06 11:17
 */
@Data
@Accessors(chain = true)
public class ReligiousMainVO implements Serializable {

	@ApiModelProperty(value = "寺廟ID")
	private Long templeId;

	@ApiModelProperty(value = "是否開啟宗教祈福")
	private boolean isEnableReligiousBlessing;

	@ApiModelProperty(value = "首頁主圖")
	private String frontMainImg;

	@ApiModelProperty(value = "首頁Banner")
	private String frontBanner;

	@ApiModelProperty(value = "協議")
	private String protocol;

	@ApiModelProperty("是否存在未過期燈火")
	private boolean notExpiredLightUp;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("價格")
	private BigDecimal price;
}
