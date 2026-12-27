package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首頁公共配置類
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class IndexPublicModuleExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 模塊類型 2 正在熱播 3 熱門直播主
	 */
	@ExcelProperty(value = "模塊類型 2 正在熱播 3 熱門直播主")
	private Integer modelType;
	/**
	 * 內容排序 0 自定義 1 鑽石 2 成就值
	 */
	@ExcelProperty(value = "內容排序 0 自定義 1 鑽石 2 成就值")
	private Integer contentSorting;
	/**
	 * 查詢類型 1 日 2 周 3 月
	 */
	@ExcelProperty(value = "查詢類型 1 日 2 周 3 月")
	private String searchType;
	/**
	 * 操作人
	 */
	@ExcelProperty(value = "操作人")
	private String operator;
	/**
	 * 創建時間
	 */
	@ExcelProperty(value = "創建時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ExcelProperty(value = "更新時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;
}
