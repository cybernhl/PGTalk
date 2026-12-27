/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.ReligiousBlessingOrder;

/**
 * 宗教祈福訂單视图实体类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "ReligiousBlessingOrderVO对象", description = "宗教祈福訂單")
public class ReligiousBlessingOrderVO extends ReligiousBlessingOrder {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("點燈狀態 0 未點燈 1 部分點燈 2 全部點燈")
	private Integer finishStatus;

}
