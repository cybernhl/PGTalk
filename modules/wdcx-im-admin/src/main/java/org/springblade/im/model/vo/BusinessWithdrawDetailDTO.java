package org.springblade.im.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 提现详情搜索
 *
 * @author Tyd
 * @date 2021/06/22 19:49
 */
@Data
public class BusinessWithdrawDetailDTO implements Serializable {

	@ApiModelProperty("代理商id")
	private Long agentId;

	@ApiModelProperty("播主id")
	private Long userId;

	@ApiModelProperty("昵称")
	private String userName;

	@ApiModelProperty("提现id")
	private String withdrawId;
}
