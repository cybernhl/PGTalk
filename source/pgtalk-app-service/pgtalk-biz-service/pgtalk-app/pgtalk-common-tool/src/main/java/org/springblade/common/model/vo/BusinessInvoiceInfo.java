package org.springblade.common.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家發票信息
 *
 * @author Tyd
 * @date 2022/03/31 15:29
 */
@Data
public class BusinessInvoiceInfo implements Serializable {

	/**
	 * 統一編號
	 */
	@ApiModelProperty(value = "統一編號")
	private String customerIdentifier;
	/**
	 * 抬頭
	 */
	@ApiModelProperty(value = "抬頭")
	private String customerName;
	/**
	 * 公司地址
	 */
	@ApiModelProperty(value = "公司地址")
	private String customerAddress;
	/**
	 * 發票接收郵箱
	 */
	@ApiModelProperty(value = "發票接收郵箱")
	private String customerEmail;
}
