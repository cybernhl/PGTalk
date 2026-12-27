package org.springblade.third.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.utils.ApiResult;
import org.springblade.core.cloud.annotation.VersionMapping;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.live.dto.LivingRoomDTO;
import org.springblade.im.live.feign.ILiveClient;
import org.springblade.im.live.vo.LiveMessageInfoVO;
import org.springblade.third.common.sign.annotation.ThirdSign;
import org.springblade.third.model.dto.CommonRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 直播開放api
 *
 * @author Tyd
 * @date 2021/10/28 19:55
 */
@Api(tags = "直播開放api")
@RestController
@VersionMapping(value = "/openApi/live", urlVersion = "v1")
public class LiveOpenApiController {

	@Autowired
	private ILiveClient liveClient;

	@ThirdSign
	@ApiOperation("直播")
	@PostMapping
	public ApiResult live(@RequestBody CommonRequestDTO commonRequestDTO) {
		LivingRoomDTO livingRoomDTO = JSONObject.parseObject(commonRequestDTO.getInput_Data(), LivingRoomDTO.class);
		R<BladePage<Map<String, Object>>> liveRoomOpenApi = liveClient.getLiveRoomOpenApi(livingRoomDTO);
		if (!liveRoomOpenApi.isSuccess()) {
			return ApiResult.fail("數據獲取失敗");
		}
		return ApiResult.data(liveRoomOpenApi.getData());
	}

	@ThirdSign
	@ApiOperation("直播分類")
	@PostMapping("/classify")
	public ApiResult liveClassify(@RequestBody CommonRequestDTO commonRequestDTO) {
		R<List<Map<String, Object>>> liveClassifyType = liveClient.getLiveClassifyType();
		if (!liveClassifyType.isSuccess()) {
			return ApiResult.fail("數據獲取失敗");
		}
		return ApiResult.data(liveClassifyType.getData());
	}

	@ThirdSign
	@ApiOperation("直播留言")
	@PostMapping("liveMessage")
	public ApiResult liveMessage(@RequestBody CommonRequestDTO commonRequestDTO) {
		LiveMessageSearchDTO liveMessageSearchDTO = JSONObject.parseObject(commonRequestDTO.getInput_Data(), LiveMessageSearchDTO.class);
		R<BladePage<LiveMessageInfoVO>> liveMessageOpenApi = liveClient.getLiveMessageOpenApi(liveMessageSearchDTO);
		if (!liveMessageOpenApi.isSuccess()) {
			return ApiResult.fail("數據獲取失敗");
		}
		return ApiResult.data(liveMessageOpenApi.getData());
	}
}
