package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.BusinessCategoryMapper;
import org.springblade.im.user.entity.BusinessCategory;
import org.springblade.user.model.vo.BusinessCategoryInfoVO;
import org.springblade.user.service.BusinessCategoryService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusinessCategoryServiceImpl extends ServiceImpl<BusinessCategoryMapper, BusinessCategory> implements BusinessCategoryService {

	@Override
	@Cacheable(cacheNames = "BusinessCategoryCache#86400", key = "'list'")
	public List<BusinessCategoryInfoVO> getBusinessCategoryList() {
		return this.lambdaQuery()
			.eq(BusinessCategory::getIsDeleted,0)
			.orderByAsc(BusinessCategory::getSort)
			.orderByDesc(BusinessCategory::getCreateTime)
			.list().stream().map(item -> {
				BusinessCategoryInfoVO businessCategoryInfoVO = new BusinessCategoryInfoVO();
				businessCategoryInfoVO.setCateId(item.getId());
				businessCategoryInfoVO.setCateName(item.getCateName());
				return businessCategoryInfoVO;
			}).collect(Collectors.toList());
	}
}
