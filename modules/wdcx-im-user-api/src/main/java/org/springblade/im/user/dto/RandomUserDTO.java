package org.springblade.im.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class RandomUserDTO implements Serializable {

	@ApiModelProperty("用戶ID下限")
	private Long minUserId;

	@ApiModelProperty("用戶ID上限")
	private Long maxUserId;

	@ApiModelProperty("數量")
	private Integer limit;

	@ApiModelProperty("過濾用戶ID")
	private List<Long> filterUserIds = new ArrayList<>();
}
