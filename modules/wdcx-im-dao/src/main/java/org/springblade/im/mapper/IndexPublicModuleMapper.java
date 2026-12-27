package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.excel.IndexPublicModuleExcelVo;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springblade.im.operation.vo.IndexPublicModuleVO;

import java.util.List;

public interface IndexPublicModuleMapper extends BaseMapper<IndexPublicModule> {
	/**
	 * 自定義分頁
	 * @param page
	 * @param indexPublicModule
	 * @return
	 */
	List<IndexPublicModuleVO> selectIndexPublicModulePage(IPage page, IndexPublicModuleVO indexPublicModule);

	/**
	 * 导出
	 *
	 * @param wrapper
	 * @return
	 */
	List<IndexPublicModuleExcelVo> exportIndexPublicModule(@Param(Constants.WRAPPER) Wrapper<IndexPublicModule> wrapper);
}
