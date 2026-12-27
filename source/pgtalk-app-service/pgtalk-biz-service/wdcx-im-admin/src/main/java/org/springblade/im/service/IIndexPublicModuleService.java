package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.excel.IndexPublicModuleExcelVo;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springblade.im.operation.vo.IndexPublicModuleVO;

import java.util.List;

public interface IIndexPublicModuleService extends IService<IndexPublicModule> {

	IPage<IndexPublicModuleVO> selectIndexPublicModulePage(IPage<IndexPublicModuleVO> page, IndexPublicModuleVO indexPublicModule);

	List<IndexPublicModuleExcelVo> exportIndexPublicModule(IndexPublicModule indexPublicModule);

}
