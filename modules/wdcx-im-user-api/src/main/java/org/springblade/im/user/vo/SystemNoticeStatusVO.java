package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 系統通知狀態
 *
 * @author Tyd
 * @date 2022/01/14 15:54
 */
@Data
public class SystemNoticeStatusVO implements Serializable {

	@ApiModelProperty(value = "通知類型 0 開播通知")
	private Integer noticeType;

	@ApiModelProperty(value = "是否接收通知 0 否 1 是")
	private Integer receiveTip;

}
