package org.springblade.im.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 附近商家搜索
 *
 * @author Tyd
 * @date 2020/12/23 14:49
 */
@ApiModel
@Data
public class NearbyBusinessSearchDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty(value = "经度", example = "121.510066")
    private Double longitude = 0D;

    @ApiModelProperty(value = "纬度", example = "25.025354")
    private Double latitude = 0D;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageNo = 1;

	@ApiModelProperty(value = "每頁數量", example = "10")
	private Integer pageSize = 10;

    @ApiModelProperty("是否全部商家")
    private Boolean isAll;

    @ApiModelProperty("国家")
    private String country;

    @ApiModelProperty("市")
    private String province;

    @ApiModelProperty("区")
    private String district;

    @ApiModelProperty("商家类型")
    private String type;
}
