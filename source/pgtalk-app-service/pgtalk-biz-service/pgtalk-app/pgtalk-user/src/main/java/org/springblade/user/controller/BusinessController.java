package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.user.model.dto.AvailableBusinessDTO;
import org.springblade.im.user.vo.BusinessDetailVO;
import org.springblade.user.service.BusinessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Objects;

/**
 * 商家
 *
 * @author Tyd
 * @date 2021/06/10 10:24
 */
@Api(tags = "商家")
@RequestMapping(value = "/business")
@RestController
public class BusinessController {

	@Autowired
	private BusinessService businessService;


	/**
	 * 是否商家
	 *
	 * @param loginUserId
	 * @return
	 */
	@ApiOperation("是否商家")
	@Login
	@GetMapping("/isBusiness")
	@ResponseBody
	public Result<Boolean> isBusiness(@ApiIgnore @LoginUser Long loginUserId) {
		Business business = businessService.getBusinessByUserId(loginUserId, IsEnable.enabled.getCode());
		return Result.createSuccessData(!Objects.isNull(business));
	}

	@ApiOperation("商家详情")
	@Login
	@GetMapping("/businessDetail")
	@ResponseBody
	public Result businessDetail(Long userId) {
		return businessService.businessDetail(userId);
	}

	@ApiOperation("商家修改详情")
	@Login
	@PostMapping("/businessUpdate")
	@ResponseBody
	public Result businessUpdate(@ApiIgnore @LoginUser Long loginUserId, String introduce, String images, String contact) {
		return businessService.businessUpdate(loginUserId, introduce, images, contact);
	}

	@ApiOperation("適用店家")
	@PostMapping("/availableBusiness")
	public Result<List<BusinessDetailVO>> availableBusiness(@RequestBody AvailableBusinessDTO dto) {
		return Result.data(businessService.availableBusiness(dto.getUserIds()));
	}

	@ApiOperation(value = "首頁店家", notes = "傳參longitude,latitude,type,pageNo,pageSize")
	@GetMapping("/getIndexBusinessList")
	public Result<PgPage<BusinessDetailVO>> getIndexBusinessList(NearbyBusinessSearchDTO nearbyBusinessSearchDTO) {
		return Result.data(businessService.getIndexBusinessList(nearbyBusinessSearchDTO));
	}

	@ApiOperation(value = "附近商家地圖", notes = "傳參longitude,latitude")
	@GetMapping("/nearbyBusinessMap")
	public Result<List<BusinessDetailVO>> nearbyBusinessMap(NearbyBusinessSearchDTO nearbyBusinessSearchDTO) {
		return Result.data(businessService.nearbyBusinessMap(nearbyBusinessSearchDTO.getLatitude(), nearbyBusinessSearchDTO.getLongitude()));
	}
}
