package org.springblade.operation.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.operation.entity.AreaInfo;
import org.springblade.im.operation.feign.IAreaClient;
import org.springblade.operation.service.IAreaInfoService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 群组
 *
 * @author Tyd
 * @date 2021/06/09 16:04
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class AreaClient implements IAreaClient {

	private final IAreaInfoService areaInfoService;

	@Override
	public R<List<AreaInfo>> getAreaInfoList() {
		return R.data(areaInfoService.getAreaInfoList());
	}
}
