package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.excel.BusinessCategoryExcelVo;
import org.springblade.im.user.entity.BusinessCategory;
import org.springblade.im.user.vo.BusinessCategoryVO;

import java.util.List;

/**
 * 商家分類表Mapper
 */
public interface BusinessCategoryMapper extends BaseMapper<BusinessCategory> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<BusinessCategoryVO> selectBusinessCategoryPage(@Param("page") IPage page,BusinessCategoryVO businessCategoryVO);

	/**
	 * 導出
	 *
	 * @param wrapper
	 * @return
	 */
	List<BusinessCategoryExcelVo> exportBusinessCategory(@Param(Constants.WRAPPER) Wrapper<BusinessCategory> wrapper);
}
