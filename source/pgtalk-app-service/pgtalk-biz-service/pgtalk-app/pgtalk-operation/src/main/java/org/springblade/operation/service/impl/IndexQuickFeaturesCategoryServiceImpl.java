package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.IndexQuickFeaturesCategoryMapper;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;
import org.springblade.operation.service.IndexQuickFeaturesCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IndexQuickFeaturesCategoryServiceImpl extends ServiceImpl<IndexQuickFeaturesCategoryMapper, IndexQuickFeaturesCategory> implements IndexQuickFeaturesCategoryService {

	@Override
	public List<IndexQuickFeaturesCategory> getFeaturesCategoryList() {
		return this.lambdaQuery().orderByAsc(IndexQuickFeaturesCategory::getSort).orderByDesc(IndexQuickFeaturesCategory::getCreateTime).list();
	}
}
