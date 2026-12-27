package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.IndexPublicModuleMapper;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springblade.operation.service.IndexPublicModuleService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class IndexPublicModuleServiceImpl extends ServiceImpl<IndexPublicModuleMapper,IndexPublicModule> implements IndexPublicModuleService {

	@Override
	@Cacheable(cacheNames = "IndexPublicModuleCache#86400", key = "#modelType")
	public IndexPublicModule getIndexPublicModule(Integer modelType) {
		return this.lambdaQuery().eq(IndexPublicModule::getModelType, modelType).last("Limit 1").one();
	}
}
