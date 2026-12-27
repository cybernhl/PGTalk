package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.IndexQuickFeaturesCategoryExcelVo;
import org.springblade.im.mapper.IndexQuickFeaturesCategoryMapper;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;
import org.springblade.im.operation.vo.IndexQuickFeaturesCategoryVO;
import org.springblade.im.service.IIndexQuickFeaturesCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 首頁快捷功能分類表實現類
 */
@Service
public class IndexQuickFeaturesCategoryServiceImpl extends ServiceImpl<IndexQuickFeaturesCategoryMapper, IndexQuickFeaturesCategory> implements IIndexQuickFeaturesCategoryService {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param indexQuickFeatures
	 * @return
	 */
	@Override
	public IPage<IndexQuickFeaturesCategoryVO> selectIndexQuickFeaturesCategoryPage(IPage<IndexQuickFeaturesCategoryVO> page, IndexQuickFeaturesCategoryVO indexQuickFeatures) {
		return page.setRecords(baseMapper.selectIndexQuickFeaturesCategoryPage(page, indexQuickFeatures));
	}

	/**
	 * 导出
	 *
	 * @param indexQuickFeatures
	 * @return
	 */
	@Override
	public List<IndexQuickFeaturesCategoryExcelVo> exportIndexQuickFeaturesCategory(IndexQuickFeaturesCategory indexQuickFeatures) {
		return baseMapper.exportIndexQuickFeaturesCategory(Condition.getQueryWrapper(indexQuickFeatures));
	}
}
