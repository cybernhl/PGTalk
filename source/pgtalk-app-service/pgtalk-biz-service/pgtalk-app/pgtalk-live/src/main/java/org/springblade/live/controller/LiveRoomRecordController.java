package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;
import org.springblade.im.live.vo.LivePlaybackRecordVO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.LiveRecordDTO;
import org.springblade.live.service.LiveConsumptionRecordService;
import org.springblade.live.service.LiveRoomRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 直播记录 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-01-20
 */
@Api(tags = "直播收益记录")
@RestController
@RequestMapping("/liveRoomRecord")

public class LiveRoomRecordController {

    @Autowired
    private LiveRoomRecordService liveRoomRecordService;
    @Autowired
    private LiveConsumptionRecordService liveConsumptionRecordService;

    @ApiOperation("获取直播收益记录")
    @Login
    @GetMapping("getLiveRoomRecordGroup")
    public Result<List<Map<String, Object>>> getLiveRoomRecordGroup(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer type, PageDTO pageDTO) {
        List<Map<String, Object>> groupList = liveRoomRecordService.getLiveRoomRecordGroup(loginUserId, type, pageDTO);
        return Result.createSuccessData(groupList);
    }

    @ApiOperation("获取直播收益记录明细")
    @Login
    @GetMapping("getLiveConsumptionRecord")
    public Result<List<LiveConsumptionRecordVO>> getLiveRoomRecordDetail(LiveRecordDTO liveRecordDTO) {
        List<LiveConsumptionRecordVO> consumptionRecords = liveConsumptionRecordService.getConsumptionRecord(liveRecordDTO);
        return Result.createSuccessData(consumptionRecords);
    }

	@ApiOperation("直播回放")
	@GetMapping("getLivePlaybackRecord")
	public Result<PgPage<LivePlaybackRecordVO>> getLivePlaybackRecord(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		return Result.createSuccessData(liveRoomRecordService.getLivePlaybackRecord(loginUserId, pageDTO));
	}
}
