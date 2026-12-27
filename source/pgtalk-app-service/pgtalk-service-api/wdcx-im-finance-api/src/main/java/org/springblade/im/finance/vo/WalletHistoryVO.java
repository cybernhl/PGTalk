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

import io.swagger.annotations.ApiModelProperty;
import org.springblade.im.finance.entity.WalletHistory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;

/**
 * 视图实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "WalletHistoryVO对象", description = "WalletHistoryVO对象")
public class WalletHistoryVO extends WalletHistory {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("交易对象名称")
	private String nickName;

	@ApiModelProperty("交易来源")
	private String destTypeStr;

	@ApiModelProperty("交易类型")
	private String moneyTypeStr;
}
