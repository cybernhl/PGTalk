package org.springblade.operation.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 模块
 *
 * @author Tyd
 * @date 2021/12/20 14:34
 */
@Data
public class AppModuleVO implements Serializable {

	/**
	 * 標題
	 */
	@ApiModelProperty(value = "標題")
	private String title;
	/**
	 * 圖標
	 */
	@ApiModelProperty(value = "圖標")
	private String icon;
	/**
	 * 應用類型 0 app 1 h5
	 */
	@ApiModelProperty(value = "應用類型 0 app 1 h5")
	private Integer applicationType;
	/**
	 * 安卓地址
	 */
	@ApiModelProperty(value = "安卓地址")
	private String androidUrl;
	/**
	 * 蘋果地址
	 */
	@ApiModelProperty(value = "蘋果地址")
	private String iosUrl;
	/**
	 * 模塊類型 1 电影
	 */
	@ApiModelProperty(value = "模塊類型 1 电影")
	private Integer moduleType;

	/**
	 * json 扩展字段（影片類目ID）
	 */
	@ApiModelProperty(value = "json 扩展字段（影片類目ID）")
	private String extendData;

}
