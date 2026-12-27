package org.springblade.operation.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springblade.im.operation.feign.IndexConfigClient;
import org.springblade.operation.service.IndexPublicModuleService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 首頁
 *
 * @author Tyd
 * @date 2021/06/09 16:04
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class IIndexConfigClient implements IndexConfigClient {

	private final IndexPublicModuleService indexPublicModuleService;

	@Override
	public R<IndexPublicModule> getIndexPublicModule(Integer modelType) {
		return R.data(indexPublicModuleService.getIndexPublicModule(modelType));
	}
}
