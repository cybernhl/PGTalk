package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 推荐活动查询
 *
 * @author Tyd
 * @date 2020/6/9 17:09
 */
@Data
public class RecommendActivitySearchDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty(value = "查询类型 0 全部 1 今日 2 昨日 3 前三日 4 上周 5 本月 6 上个月 7 其他(此选项为选择时间区间)", example = "0")
    private Integer searchType;

    @ApiModelProperty(value = "开始时间", example = "2020-10-01")
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "2020-10-10")
    private String endTime;
}
