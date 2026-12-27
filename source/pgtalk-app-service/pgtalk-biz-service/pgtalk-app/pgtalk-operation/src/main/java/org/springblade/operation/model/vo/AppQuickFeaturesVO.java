package org.springblade.operation.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.operation.entity.IndexQuickFeatures;

import java.io.Serializable;
import java.util.List;

/**
 * 快捷功能
 *
 * @author Tyd
 * @date 2021/12/20 14:38
 */
@Data
public class AppQuickFeaturesVO implements Serializable {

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
	 * 是否開放 0 不開放 1 開放
	 */
	@ApiModelProperty(value = "是否開放 0 不開放 1 開放")
	private Integer open;
	/**
	 * 開放提示
	 */
	@ApiModelProperty(value = "開放提示")
	private String openRemind;
	/**
	 * 打開方式 0 内部 1 外部
	 */
	@ApiModelProperty(value = "打開方式 0 内部 1 外部")
	private Integer openType;
	/**
	 * 是否攜帶token 0 否 1 是
	 */
	@ApiModelProperty(value = "是否攜帶token 0 否 1 是")
	private Integer carryToken;
	/**
	 * 安卓下載地址
	 */
	@ApiModelProperty(value = "安卓下載地址")
	private String androidDownloadUrl;
	/**
	 * 蘋果下載地址
	 */
	@ApiModelProperty(value = "蘋果下載地址")
	private String iosDownloadUrl;

	@ApiModelProperty(value = "前端是否跳轉提示 0 否 1 是")
	private Integer isShowJumpTips;

	@ApiModelProperty(value = "跳轉提示")
	private String jumpTips;

	@ApiModelProperty(value = "0 導航頁面  1 全部服務")
	private Integer displayLocation;

	@ApiModelProperty(value = "例：1 熱門服務  2 飲食服務 3 購物服務")
	private Integer allServicesId;
}
