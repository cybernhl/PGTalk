package org.springblade.im.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.excel.BusinessCategoryExcelVo;
import org.springblade.im.user.entity.BusinessCategory;
import org.springblade.im.user.vo.BusinessCategoryVO;

import java.util.List;

/**
 * 商家分類表
 *
 */
public interface IBusinessCategoryService extends IService<BusinessCategory> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	IPage<BusinessCategoryVO> selectBusinessCategoryPage(IPage<BusinessCategoryVO> page, BusinessCategoryVO businessCategoryVO);

	/**
	 * 导出
	 *
	 * @return
	 */
	List<BusinessCategoryExcelVo> exportBusinessCategory(BusinessCategory businessCategory);
}
