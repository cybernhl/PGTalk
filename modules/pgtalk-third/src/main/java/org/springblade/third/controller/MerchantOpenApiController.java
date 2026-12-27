package org.springblade.third.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.utils.ApiResult;
import org.springblade.core.cloud.annotation.VersionMapping;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.user.vo.AppRegionVO;
import org.springblade.third.common.sign.annotation.ThirdSign;
import org.springblade.third.model.dto.CommonRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 商家開放api
 *
 * @author Tyd
 * @date 2021/10/28 19:55
 */
@Api(tags = "商家開放api")
@RestController
@VersionMapping(value = "/openApi/merchant", urlVersion = "v1")
public class MerchantOpenApiController {

	@Autowired
	private IAppUserClient appUserClient;

	@ThirdSign
	@ApiOperation("商家")
	@PostMapping
	public ApiResult<BladePage<Map<String, Object>>> merchant(@RequestBody CommonRequestDTO commonRequestDTO) {
		NearbyBusinessSearchDTO businessSearchDTO = JSONObject.parseObject(commonRequestDTO.getInput_Data(), NearbyBusinessSearchDTO.class);
		businessSearchDTO.setIsAll(true);
		businessSearchDTO.setCountry("台灣");
		R<BladePage<Map<String, Object>>> merchantList = appUserClient.getMerchantList(businessSearchDTO);
		if (!merchantList.isSuccess()) {
			return ApiResult.fail("數據獲取失敗");
		}
		return ApiResult.data(merchantList.getData());
	}

	@ThirdSign
	@ApiOperation("商家類型")
	@PostMapping("/type")
	public ApiResult<Map<String, String>> businessType(@RequestBody CommonRequestDTO commonRequestDTO) {
		R<Map<String, String>> businessCategoryList = appUserClient.getBusinessCategoryList();
		if (businessCategoryList.isSuccess()) {
			return ApiResult.data(businessCategoryList.getData());
		}
		return ApiResult.fail(businessCategoryList.getMsg());
	}

	@ThirdSign
	@ApiOperation("地区")
	@PostMapping("/region")
	public ApiResult<List<AppRegionVO>> region(@RequestBody CommonRequestDTO commonRequestDTO) {
		R<List<AppRegionVO>> appRegion = appUserClient.appRegion();
		if (appRegion.isSuccess()) {
			return ApiResult.data(appRegion.getData());
		}
		return ApiResult.fail(appRegion.getMsg());
	}
}
