package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springblade.im.operation.vo.IndexPublicModuleVO;
import org.springblade.im.service.IIndexPublicModuleService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * 首頁內容配置 控制器
 *
 * @author BladeX
 * @since 2022-03-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/indexPublicModule")
@Api(value = "首頁內容配置", tags = "首頁內容配置接口")
public class IndexPublicModuleController extends BladeController {

	private final IIndexPublicModuleService indexPublicModuleService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入indexPublicModule")
	public R<IndexPublicModule> detail(IndexPublicModule indexPublicModule) {
		IndexPublicModule detail = indexPublicModuleService.getOne(Condition.getQueryWrapper(indexPublicModule));
		return R.data(detail);
	}

	/**
	 * 分页 首頁內容配置
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入indexPublicModule")
	public R<IPage<IndexPublicModule>> list(IndexPublicModule indexPublicModule, Query query) {
		IPage<IndexPublicModule> pages = indexPublicModuleService.page(Condition.getPage(query), Condition.getQueryWrapper(indexPublicModule));
		return R.data(pages);
	}

	/**
	 * 自定义分页 首頁內容配置
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入indexPublicModule")
	public R<IPage<IndexPublicModuleVO>> page(IndexPublicModuleVO indexPublicModule, Query query) {
		IPage<IndexPublicModuleVO> pages = indexPublicModuleService.selectIndexPublicModulePage(Condition.getPage(query), indexPublicModule);
		return R.data(pages);
	}

	/**
	 * 新增 首頁內容配置
	 */
	@ApiLog("新增 直播內容配置")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入indexPublicModule")
	public R save(@Valid @RequestBody IndexPublicModule indexPublicModule) {
		return R.status(indexPublicModuleService.save(indexPublicModule));
	}

	/**
	 * 修改 首頁內容配置
	 */
	@CacheEvict(cacheNames = "IndexPublicModuleCache", key = "#indexPublicModule.modelType")
	@ApiLog("修改 直播內容配置")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入indexPublicModule")
	public R update(@Valid @RequestBody IndexPublicModule indexPublicModule) {
		return R.status(indexPublicModuleService.updateById(indexPublicModule));
	}

	/**
	 * 新增或修改 首頁內容配置
	 */
	@CacheEvict(cacheNames = "IndexPublicModuleCache", key = "#indexPublicModule.modelType")
	@ApiLog("新增或修改 頁內容配置")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入indexPublicModule")
	public R submit(@Valid @RequestBody IndexPublicModule indexPublicModule) {
		if (indexPublicModule.getId() == null){
			indexPublicModule.setCreateTime(LocalDateTime.now());
			indexPublicModule.setUpdateTime(LocalDateTime.now());
			indexPublicModule.setOperator(AuthUtil.getUserName());
		}else {
			indexPublicModule.setUpdateTime(LocalDateTime.now());
			indexPublicModule.setOperator(AuthUtil.getUserName());
		}
		return R.status(indexPublicModuleService.saveOrUpdate(indexPublicModule));
	}

}
