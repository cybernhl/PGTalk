package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.LiveRecordDTO;
import org.springblade.live.service.LiveConsumptionRecordService;
import org.springblade.live.service.VoiceChatRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * 声聊收益记录
 *
 * @author Tyd
 * @date 2021/03/29 18:29
 */
@RestController
@RequestMapping("/voiceChatRecord")

@Api(tags = "声聊收益记录")
public class VoiceChatRecordController {

    @Autowired
    private VoiceChatRecordService liveRoomRecordService;
    @Autowired
    private LiveConsumptionRecordService liveConsumptionRecordService;

    @ApiOperation("获取声聊收益记录")
    @Login
    @GetMapping("getVoiceChatRecordGroup")
    public Result<List<Map<String, Object>>> getVoiceChatRecordGroup(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
        List<Map<String, Object>> groupList = liveRoomRecordService.getVoiceChatRecordGroup(loginUserId, pageDTO);
        return Result.createSuccessData(groupList);
    }

    @ApiOperation("获取声聊收益记录明细")
    @Login
    @GetMapping("getVoiceChatConsumptionRecord")
    public Result<List<LiveConsumptionRecordVO>> getLiveRoomRecordDetail(LiveRecordDTO liveRecordDTO) {
        List<LiveConsumptionRecordVO> consumptionRecords = liveConsumptionRecordService.getConsumptionRecord(liveRecordDTO);
        return Result.createSuccessData(consumptionRecords);
    }

	@Login
	@ApiOperation("排行榜")
	@PostMapping("/leaderboard")
	@ResponseBody
	public Result<List<LeaderboardVO>> leaderboard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody LeaderboardSearchDTO dto) {
		dto.setUserId(loginUserId);
		return liveRoomRecordService.voiceChatLeaderboard(dto);
	}

	@Login
	@ApiOperation("个人排行榜")
	@PostMapping("/myLeaderboard")
	@ResponseBody
	public Result<List<LeaderboardVO>> myLeaderboard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody PageDTO dto) {
		return liveRoomRecordService.myLeaderboard(loginUserId, dto);
	}
}
