package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;

import java.util.List;

public interface IndexQuickFeaturesCategoryService extends IService<IndexQuickFeaturesCategory> {

	List<IndexQuickFeaturesCategory> getFeaturesCategoryList();
}
