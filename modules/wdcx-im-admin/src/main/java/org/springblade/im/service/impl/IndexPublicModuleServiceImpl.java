package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.IndexPublicModuleExcelVo;
import org.springblade.im.mapper.IndexPublicModuleMapper;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springblade.im.operation.vo.IndexPublicModuleVO;
import org.springblade.im.service.IIndexPublicModuleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IndexPublicModuleServiceImpl extends ServiceImpl<IndexPublicModuleMapper, IndexPublicModule> implements IIndexPublicModuleService {

	@Override
	public IPage<IndexPublicModuleVO> selectIndexPublicModulePage(IPage<IndexPublicModuleVO> page, IndexPublicModuleVO indexPublicModule) {
		return page.setRecords(baseMapper.selectIndexPublicModulePage(page, indexPublicModule));
	}

	@Override
	public List<IndexPublicModuleExcelVo> exportIndexPublicModule(IndexPublicModule indexPublicModule) {
		return baseMapper.exportIndexPublicModule(Condition.getQueryWrapper(indexPublicModule));
	}
}
