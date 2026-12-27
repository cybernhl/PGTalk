package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 直播排行榜查询
 *
 * @author Tyd
 * @date 2020/6/9 17:09
 */
@Data
public class LeaderboardSearchDTO implements Serializable {

	@ApiModelProperty(value = "直播类型id")
	private Long liveClassifyId;

    @ApiModelProperty(value = "查询类型 1 日 2 周 3 月", example = "1")
    private Integer searchType;

	@ApiModelProperty(value = "收入支出 1 收礼 -1 送礼", example = "1")
	private Integer moneyType;

	@ApiModelProperty(value = "开始时间", hidden = true)
	private String startTime;

	@ApiModelProperty(value = "结束时间", hidden = true)
	private String endTime;

	@ApiModelProperty(value = "条数")
	private Integer pageSize;

	@ApiModelProperty(value = "用户ID", hidden = true)
	private Long userId;

	@ApiModelProperty(value = "货币类型 0 PGP 1 钻石")
	private Integer currencyType;

	@ApiModelProperty(value = "PGP 钻石比例", hidden = true)
	private BigDecimal liveScale = BigDecimal.ZERO;

	@ApiModelProperty(value = "開播優先排序")
	private boolean isOpenLivePriority;

	public LeaderboardSearchDTO(Long userId, Integer searchType, boolean isOpenLivePriority, Integer pageSize, Long liveClassifyId) {
		this.userId = userId;
		this.searchType = searchType;
		this.moneyType = 1;
		this.pageSize = pageSize;
		this.currencyType = 1;
		this.isOpenLivePriority = isOpenLivePriority;
		this.liveClassifyId = liveClassifyId;
	}
}
