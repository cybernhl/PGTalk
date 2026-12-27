package org.springblade.activity.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.activity.model.dto.BlessingOrderDTO;
import org.springblade.activity.model.dto.BlessingPayOrderDTO;
import org.springblade.activity.model.vo.BlessingOrderResultVO;
import org.springblade.activity.model.vo.ReligiousBlessingRecordDetailVO;
import org.springblade.activity.model.vo.ReligiousBlessingRecordListVO;
import org.springblade.activity.model.vo.ReligiousMainVO;
import org.springblade.activity.service.IReligiousBlessingConfigService;
import org.springblade.activity.service.IReligiousBlessingOrderService;
import org.springblade.activity.service.IReligiousBlessingRecordService;
import org.springblade.activity.service.IReligiousBlessingUserService;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.entity.ReligiousBlessingUser;
import org.springblade.im.activity.vo.ReligiousPayOrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宗教祈福
 *
 * @author Tyd
 * @date 2022/01/06 11:40
 */
@Api(tags = "宗教祈福")
@RestController
@RequestMapping("/religiousBlessing")
public class ReligiousBlessingController {

	@Autowired
	private IReligiousBlessingConfigService religiousBlessingConfigService;

	@Autowired
	private IReligiousBlessingOrderService religiousBlessingOrderService;

	@Autowired
	private IReligiousBlessingRecordService religiousBlessingRecordService;

	@Autowired
	private IReligiousBlessingUserService religiousBlessingUserService;

	@ApiOperation("宗教祈福入口")
	@GetMapping("/getMain")
	public Result<ReligiousMainVO> getMain(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(required = false) Long templeId) {
		return Result.data(religiousBlessingConfigService.getMain(loginUserId, templeId));
	}

	@ApiOperation("廟宇列表")
	@GetMapping("/templeList")
	public Result<List<ReligiousBlessingConfig>> getTempleList() {
		return Result.data(religiousBlessingConfigService.getTempleList());
	}

	@ApiOperation("生成訂單")
	@PostMapping("/buildOrder")
	public Result<BlessingOrderResultVO> buildOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody BlessingOrderDTO blessingOrderDTO) {
		return religiousBlessingOrderService.buildOrder(loginUserId, blessingOrderDTO);
	}

	@ApiOperation("取消訂單")
	@PostMapping("/cancelOrder")
	public Result cancelOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody BlessingPayOrderDTO blessingPayOrderDTO) {
		return religiousBlessingOrderService.cancelOrder(loginUserId, blessingPayOrderDTO);
	}

	@ApiOperation("支付訂單")
	@PostMapping("/payOrder")
	@RedisLock(value = "ReligiousBlessingOrderLock:", param = "#loginUserId")
	public Result<ReligiousPayOrderVO> payOrder(@ApiIgnore @LoginUser Long loginUserId, @RequestBody BlessingPayOrderDTO blessingPayOrderDTO) {
		return religiousBlessingOrderService.payOrder(loginUserId, blessingPayOrderDTO);
	}

	@ApiOperation("點燈記錄")
	@GetMapping("/recordList")
	public Result<PgPage<ReligiousBlessingRecordListVO>> recordList(@ApiIgnore @LoginUser Long loginUserId, Long templeId, PageDTO pageDTO) {
		return Result.data(religiousBlessingRecordService.getReligiousBlessingRecordList(loginUserId, templeId, pageDTO));
	}

	@ApiOperation("點燈詳情")
	@GetMapping("/recordDetail")
	public Result<ReligiousBlessingRecordDetailVO> detail(@ApiIgnore @LoginUser Long loginUserId, @RequestParam String recordId) {
		return religiousBlessingRecordService.detail(loginUserId, Func.toLong(recordId));
	}

	@ApiOperation("祈福者列表")
	@GetMapping("/userList")
	public Result<List<ReligiousBlessingUser>> userList(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(religiousBlessingUserService.getBlessedList(loginUserId));
	}

	@ApiOperation("新增/更新祈福者")
	@PostMapping("/submitUser")
	public Result submitUser(@RequestBody ReligiousBlessingUser blessingUser) {
		LocalDateTime now = LocalDateTime.now();
		if (Func.isEmpty(blessingUser.getId())) {
			blessingUser.setCreateTime(now);
		}
		blessingUser.setUpdateTime(now);
		return Result.status(religiousBlessingUserService.saveOrUpdate(blessingUser));
	}

	@ApiOperation("移除祈福者")
	@PostMapping("/removeUser")
	public Result removeUser(@RequestParam String blessingUserId) {
		return Result.status(religiousBlessingUserService.removeById(blessingUserId));
	}
}
