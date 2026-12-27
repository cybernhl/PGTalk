package org.springblade.im.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.excel.IndexQuickFeaturesCategoryExcelVo;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;
import org.springblade.im.operation.vo.IndexQuickFeaturesCategoryVO;

import java.util.List;

/**
 * 首頁快捷功能分類表
 */
public interface IIndexQuickFeaturesCategoryService extends IService<IndexQuickFeaturesCategory> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param indexQuickFeatures
	 * @return
	 */
	IPage<IndexQuickFeaturesCategoryVO> selectIndexQuickFeaturesCategoryPage(IPage<IndexQuickFeaturesCategoryVO> page, IndexQuickFeaturesCategoryVO indexQuickFeatures);

	/**
	 * 导出
	 *
	 * @param indexQuickFeatures
	 * @return
	 */
	List<IndexQuickFeaturesCategoryExcelVo> exportIndexQuickFeaturesCategory(IndexQuickFeaturesCategory indexQuickFeatures);
}
