package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.cache.voicechat.VoiceChatCacheManger;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.vo.VoiceChatUserAppVO;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.live.model.dto.VoiceChatSetTopDTO;
import org.springblade.live.model.dto.VoiceChatUserPageDTO;
import org.springblade.live.model.dto.VoiceTextDTO;
import org.springblade.live.model.vo.EnterVoiceRoomVO;
import org.springblade.live.model.vo.VoiceOrderInfo;
import org.springblade.live.model.vo.VoiceStartChatVO;
import org.springblade.live.service.VoiceChatRoomService;
import org.springblade.live.service.VoiceChatUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@RestController
@RequestMapping("/voiceChatRoom")

@Api(tags = "声聊聊天室")
public class VoiceChatRoomController {

    @Autowired
    private VoiceChatRoomService voiceChatRoomService;
    @Autowired
    private VoiceChatUserService voiceChatUserService;
    @Autowired
    private VoiceChatCacheManger voiceChatCacheManger;

    @Login
    @ApiOperation("声聊主播列表")
    @GetMapping("/getVoiceUserList")
    @ResponseBody
    public Result<PgPage<VoiceChatUserAppVO>> getVoiceUserList(@ApiIgnore @LoginUser Long loginUserId, VoiceChatUserPageDTO pageDTO) {
        PgPage<VoiceChatUserAppVO> page;
        if (pageDTO.getType() == 1 || pageDTO.getType() == 2) { // 推荐
            page = voiceChatUserService.getRecommendUser(pageDTO, loginUserId,pageDTO.getType(),pageDTO.getNickName());
        } else if (pageDTO.getType() == 3 || pageDTO.getType() == 4) { // 发现
            page = voiceChatUserService.getDiscoveryUser(pageDTO, loginUserId,pageDTO.getType(),pageDTO.getNickName());
        } else if (pageDTO.getType() == 5 || pageDTO.getType() == 6) { // 追踪
            page = voiceChatUserService.getSubscribeUser(pageDTO, loginUserId,pageDTO.getType(),pageDTO.getNickName());
        } else {
            page = new PgPage<>();
        }
        return Result.createSuccessData(page);
    }

	@Login
	@ApiOperation("单个声聊主播")
	@GetMapping("/getVoiceUserOne")
	@ResponseBody
    public Result<VoiceChatUserAppVO> getVoiceUserOne (@ApiIgnore @LoginUser Long loginUserId, @RequestParam("voiceUserId") Long voiceUserId) {
		VoiceChatUserAppVO voiceChatUserAppVO = voiceChatUserService.getVoiceUserOne(voiceUserId,loginUserId);
		return Result.createSuccessData(voiceChatUserAppVO);
	}

    @Login
    @ApiOperation("获取主播状态")
    @GetMapping("/getVoiceUserStatus/{userId}")
    @ResponseBody
    public Result<Integer> getVoiceUserStatus(@PathVariable Long userId) {
        VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(userId);
        return Result.createSuccessData(voiceChatUser.getChatStatus());
    }


    @ApiOperation("获取记录")
    @Login
    @GetMapping("/getRecords")
    public Result<List<VoiceChatUserAppVO>> getVoiceRecords(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
        List<VoiceChatUserAppVO> list = voiceChatRoomService.getVoiceRecords(pageDTO, loginUserId);
        return Result.createSuccessData(list);
    }

    @ApiOperation("删除聊天记录")
    @Login
    @GetMapping("/deleteRecord/{id}")
    public Result deleteRecord(@PathVariable Long id) throws IOException {
        boolean success = voiceChatRoomService.deleteRecord(id);
        if (success) {
            return Result.createSimpleSuccess(TipConstant.SUCCESS);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @ApiOperation("进入主播聊天室")
    @Login
    @GetMapping("/enterRoom/{userId}")
    public Result<EnterVoiceRoomVO> enterRoom(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long userId) {
		EnterVoiceRoomVO data = voiceChatRoomService.enterRoom(loginUserId, userId);
        return Result.createSuccessData(data);
    }

    @ApiOperation("发起音视频聊天")
    @Login
    @PostMapping("/startAudioVideoChat")
    public Result<Map<String, Object>> startAudioVideoChat(@ApiIgnore @LoginUser Long loginUserId, @RequestBody VoiceStartChatVO startChatVO) {
        Map<String, Object> map = voiceChatRoomService.startAudioVideoChat(loginUserId, startChatVO.getUserId(), startChatVO.getChatType());
        return Result.createSuccessData(map);
    }

    @ApiOperation("挂断音视频聊天")
    @Login
    @GetMapping("/stopAudioVideoChat/{orderNumber}")
	@RedisLock(value = "VoiceChat:", param = "#orderNumber")
	public Result stopAudioVideoChat(@ApiIgnore @LoginUser Long loginUserId, @PathVariable String orderNumber) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		boolean success = voiceChatRoomService.stopAudioVideoChat(user, orderNumber, null);
        if (success) {
            return Result.createSimpleSuccess(TipConstant.SUCCESS);
        }
        return Result.createSimpleSuccess(TipConstant.ERROR);

    }

    @ApiOperation("获取订单信息")
    @Login
    @PostMapping("/getOrderInfo")
    public Result<VoiceOrderInfo> getOrderInfo(@ApiIgnore @LoginUser Long loginUserId, @RequestBody VoiceStartChatVO startChatVO) {
        VoiceOrderInfo voiceOrderInfo = voiceChatRoomService.getOrderInfo(loginUserId, startChatVO.getUserId(), startChatVO.getChatType());
        return Result.createSuccessData(voiceOrderInfo);
    }

    @ApiOperation("获取订单明细")
    @Login
    @GetMapping("/getOrderDetail")
    public Result<VoiceOrderInfo> getOrderDetail(@RequestParam String orderNumber) {
        VoiceOrderInfo voiceOrderInfo = voiceChatRoomService.getOrderDetail(orderNumber);
        return Result.createSuccessData(voiceOrderInfo);
    }

    @ApiOperation("读取消息")
    @Login
    @GetMapping("/readMsg/{voiceUserId}")
    public Result<Integer> readMsg(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long voiceUserId) {
        voiceChatCacheManger.deleteSessionCount(loginUserId, voiceUserId);
        int sessionCount = voiceChatCacheManger.getSessionCount(loginUserId);
        return Result.createSuccessData(sessionCount);
    }

    @ApiOperation("发送文本消息")
    @Login
    @PostMapping("/sendVoiceText")
    public Result<Map<String, Object>> sendData (@ApiIgnore @LoginUser Long loginUserId, @RequestBody VoiceTextDTO voiceTextDTO) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        Map<String, Object> map = voiceChatRoomService.sendVoiceText(user, voiceTextDTO);
        return Result.createSuccessData(map);
    }

    @ApiOperation("获取免费通话信息")
    @Login
    @GetMapping("/getFreeVoiceInfo")
    public Result<Map<String, Object>> getFreeVoiceInfo (@ApiIgnore @LoginUser Long loginUserId) {
        Map<String, Object> map = voiceChatRoomService.getFreeVoiceInfo(loginUserId);
        return Result.createSuccessData(map);
    }

	@ApiOperation("置顶/取消置顶聊天")
	@Login
	@PostMapping("/setTop")
    public Result setTop (@ApiIgnore @LoginUser Long loginUserId, @RequestBody VoiceChatSetTopDTO voiceChatSetTopDTO) {
		boolean success = voiceChatRoomService.setTop(loginUserId,voiceChatSetTopDTO.getVoiceUserId(),voiceChatSetTopDTO.getType());
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}
}
