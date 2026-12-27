package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.BusinessCategoryExcelVo;
import org.springblade.im.mapper.BusinessCategoryMapper;
import org.springblade.im.service.IBusinessCategoryService;
import org.springblade.im.user.entity.BusinessCategory;
import org.springblade.im.user.vo.BusinessCategoryVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商家分類表實現類
 *
 */
@Service
public class BusinessCategoryImpl extends ServiceImpl<BusinessCategoryMapper, BusinessCategory> implements IBusinessCategoryService {

	@Override
	public IPage<BusinessCategoryVO> selectBusinessCategoryPage(IPage<BusinessCategoryVO> page, BusinessCategoryVO businessCategoryVO) {
		return page.setRecords(baseMapper.selectBusinessCategoryPage(page,businessCategoryVO));
	}


	@Override
	public List<BusinessCategoryExcelVo> exportBusinessCategory(BusinessCategory businessCategory) {
		return baseMapper.exportBusinessCategory(Condition.getQueryWrapper(businessCategory));
	}
}
