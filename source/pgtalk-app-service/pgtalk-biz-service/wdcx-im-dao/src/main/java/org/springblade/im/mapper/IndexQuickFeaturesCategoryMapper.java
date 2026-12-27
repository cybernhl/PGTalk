package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.excel.IndexQuickFeaturesCategoryExcelVo;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;
import org.springblade.im.operation.vo.IndexQuickFeaturesCategoryVO;

import java.util.List;

/**
 * 首頁快捷功能分類表mapper
 */
public interface IndexQuickFeaturesCategoryMapper  extends BaseMapper<IndexQuickFeaturesCategory> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<IndexQuickFeaturesCategoryVO> selectIndexQuickFeaturesCategoryPage(IPage page, IndexQuickFeaturesCategoryVO indexQuickFeaturesCategoryVO);

	/**
	 * 导出
	 *
	 * @param wrapper
	 * @return
	 */
	List<IndexQuickFeaturesCategoryExcelVo> exportIndexQuickFeaturesCategory(@Param(Constants.WRAPPER) Wrapper<IndexQuickFeaturesCategory> wrapper);
}
