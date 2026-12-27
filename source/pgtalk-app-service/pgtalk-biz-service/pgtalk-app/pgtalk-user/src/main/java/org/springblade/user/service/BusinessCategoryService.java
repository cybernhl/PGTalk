package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.BusinessCategory;
import org.springblade.user.model.vo.BusinessCategoryInfoVO;

import java.util.List;

/**
 * 商家分類表
 */
public interface BusinessCategoryService extends IService<BusinessCategory> {

	List<BusinessCategoryInfoVO> getBusinessCategoryList();

}
