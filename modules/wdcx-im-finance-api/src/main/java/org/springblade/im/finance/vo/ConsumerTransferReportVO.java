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
package org.springblade.im.finance.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 消费转账记录视图实体类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Data
@ApiModel(value = "ConsumerTransferReportVO对象", description = " 商家營業額報表")
public class ConsumerTransferReportVO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("店家ID")
	private Long id;

	@ApiModelProperty("用戶ID")
	private Long userId;

	@ApiModelProperty("店家名稱")
	private String nickName;

	@ApiModelProperty("交易开始時間")
	private String begTime;

	@ApiModelProperty("交易结束時間")
	private String endTime;

	@ApiModelProperty("總交易金額（PGP）")
	private BigDecimal totalMoney;

	@ApiModelProperty("地区")
	private String district;

	@ApiModelProperty("省份")
	private String province;

	@ApiModelProperty("区县")
	private String city;

}
