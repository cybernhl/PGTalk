package org.springblade.im.operation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首頁公共模塊配置实体类
 *
 * @author BladeX
 */
@Data
@TableName("im_index_public_model")
@ApiModel(value = "IndexPublicModule对象", description = "首頁公共模塊配置")
public class IndexPublicModule implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 模塊類型 2 正在熱播 3 熱門直播主 9 線下商家
	 */
	@ApiModelProperty(value = "模塊類型 2 正在熱播 3 熱門直播主 9 線下商家  10 綫上商家")
	private Integer modelType;
	/**
	 * 模塊類型為 2 、3 時
	 * 內容排序 0 自定義 1 鑽石 2 成就值
	 * 模塊類型為 9 時
	 * 內容排序 1 全部商家活動  2 指定商家活動
	 */
	@ApiModelProperty(value = "模塊類型為 2 、3 時\n" +
		"內容排序 0 自定義 1 鑽石 2 成就值\n" +
		"模塊類型為 9 時\n" +
		"內容排序 1 全部商家活動  2 指定商家活動 ")
	private Integer contentSorting;
	/**
	 * 模塊類型為 2 、3 時
	 * 查詢類型 1 日 2 周 3 月
	 * 模塊類型為 9 時
	 * 查詢類型為多個商家活動，用逗號分隔
	 */
	@ApiModelProperty(value = "模塊類型為 2 、3 時\n" +
		"查詢類型 1 日 2 周 3 月\n" +
		"模塊類型為 9 時\n" +
		"查詢類型為多個商家活動，用逗號分隔")
	private String searchType;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	private LocalDateTime updateTime;
}
