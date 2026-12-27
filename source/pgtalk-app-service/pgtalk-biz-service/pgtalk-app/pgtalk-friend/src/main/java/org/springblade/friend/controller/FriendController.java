package org.springblade.friend.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.cache.friend.FriendManager;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.Func;
import org.springblade.friend.model.vo.AppFriendVO;
import org.springblade.friend.model.vo.RecommendFriendVo;
import org.springblade.friend.service.FriendMarkService;
import org.springblade.friend.service.FriendRequestService;
import org.springblade.friend.service.FriendService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserSetting;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 好友管理
 *
 * @author Tyd
 * @date 2021/01/06 14:58
 */
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "好友管理")

@Slf4j
public class FriendController {

	@Autowired
	private FriendService friendService;
	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private FriendMarkService friendMarkService;
	@Autowired
	private FriendManager friendManager;

	@Autowired
	private FriendRequestService friendRequestService;

	/**
	 * 变更好友阅后即焚状态 chat/updateFriendSnapchat
	 *
	 * @param destId 好友ID
	 * @param opt    操作 0 关闭 1 开启
	 * @return
	 * @throws IOException
	 */
	@Login
	@RequestMapping("/updateFriendSnapchat")
	@ApiOperation("变更好友阅后即焚状态")
	public Result updateFriendSnapchat(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long destId, @RequestParam(defaultValue = "-1") Integer opt) throws IOException {
		if (loginUserId > 0 && destId > 0 && opt >= 0) {
			if (opt == 0 || opt == 1) {
				boolean success = friendService.updateFriendSnapchat(loginUserId, destId, opt);
				if (success) {
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				}
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.ERROR);

	}

	/**
	 * 变更好友截屏通知状态 chat/updateFriendScreen
	 *
	 * @param destId 好友ID
	 * @param opt    操作 0 关闭 1 开启
	 */
	@Login
	@RequestMapping("/updateFriendScreen")
	@ApiOperation("变更好友截屏通知状态")
	public Result updateFriendScreen(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long destId, @RequestParam(defaultValue = "-1") Integer opt) throws IOException {
		if (destId > 0 && opt >= 0) {
			if (opt == 0 || opt == 1) {
				boolean success = friendService.updateFriendScreen(loginUserId, destId, opt);
				if (success) {
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				}
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/setBlock")
	@ApiOperation("屏蔽")
	public Result setBlock(long blockId, long userId) {
		friendService.updateFriendBlackFromDatabase(userId, blockId, 1);
		friendManager.updateFriendBlack(blockId, userId, true);
		return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
	}

	@Login
	@RequestMapping("/updateRemark")
	@ApiOperation("更换备注")
	public Result updateRemark(long destId, @ApiIgnore @LoginUser Long loginUserId, String remark) {
		if (destId > 0 && loginUserId > 0) {
			friendService.updateFriendRemark(loginUserId, destId, remark);
		}
		return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
	}

	@Login
	@RequestMapping("/removeBlack")
	@ApiOperation("移除黑名单")
	public Result removeBlack(long destId, @ApiIgnore @LoginUser Long loginUserId)
		throws IOException {
		if (destId > 0 && loginUserId > 0) {
			friendService.removeBlack(loginUserId, destId);
		}
		return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
	}

	@Login
	@RequestMapping("/getBlackList")
	@ApiOperation("获取黑名单列表")
	public Result getBlackList(@ApiIgnore @LoginUser Long loginUserId) {
		if (loginUserId > 0) {
			return Result.createSuccessData(friendService.getBlackListFromDatabase(loginUserId));
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/delFriend")
	@ApiOperation("删除好友")
	public Result delFriend(@ApiIgnore @LoginUser Long loginUserId, long destId)
		throws IOException {
		if (loginUserId > 0) {
			friendService.delFriend(loginUserId, destId);
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/getUserById")
	@ApiOperation("获取用户详情")
	public Result<AppFriendVO> getUserById(@ApiIgnore @LoginUser Long loginUserId, long destId, @RequestParam(defaultValue = "0") int searchType) {
		if (loginUserId > 0 && destId > 0) {
			ImUser user = PGTalkUserCache.getImUser(destId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			UserSetting userSetting = appUserClient.getUserSetting(destId).getData();
			if (searchType == 1) {//	查询类型  二维码查询
				if (userSetting.getSearchQrcode() == 0 && userSetting.getSearchQrcode() != null) {
					return Result.createFail(TipConstant.USER_HAS_NOT_OPENED_QRCODE_TO_ADD_FRIENDS);
				}
			}
			AppFriendVO friendVO = new AppFriendVO();
			BeanUtils.copyProperties(user, friendVO);
			friendVO.setIsOfficialStar(Func.isEmpty(user.getIsOfficialStar()) ? 0 : user.getIsOfficialStar());
			friendVO.setUserSetting(userSetting);
			friendVO.setExtendData(Base64Util.encode(user.getMobile()));
			friendVO.setMarks(friendMarkService.getUserMarkString(loginUserId, destId));
			Friend friend = friendService.getFriendFromDatabase(loginUserId, destId, null);
			Integer isStarFriend = friend != null && friend.getIsStarFriend() == 1 ? 1 : 0;
			friendVO.setIsStar(isStarFriend);
			Integer receiveTip = friend != null && friend.getReceiveTip() != null ? friend.getReceiveTip() : 0;
			friendVO.setReceiveTip(receiveTip);
			Integer friendStatus = friend != null && friend.getIsFriend() == 1 ? 2 : friendRequestService.getUserFriendStatus(loginUserId, destId);
			friendVO.setFriendStatus(friendStatus);
			friendService.getFeedAuth(loginUserId, destId, friendVO);
			return Result.createSuccessData(friendVO);
		}
		return Result.createFail(TipConstant.USER_NOT_EXIT);
	}

	@ApiOperation("同意好友申請請求")
	@Login
	@RequestMapping("/acceptRequest")
	public Result acceptRequest(int destType, @ApiIgnore @LoginUser Long loginUserId, long destId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "1") Integer operateType) {
		return friendService.acceptRequest(destType, loginUserId, destId, operateType);
	}

	@Login
	@RequestMapping("/getMutualFriends")
	@ApiOperation("获取相识好友")
	public Result getBlackList(@ApiIgnore @LoginUser Long loginUserId, long destId, int pageNo) {
		if (loginUserId > 0 && destId > 0) {
			return friendService.getMutualFriends(loginUserId, destId, pageNo);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/getTodayFriend")
	@ApiOperation("获取当天添加的好友")
	public Result getTodayFriend(@ApiIgnore @LoginUser Long loginUserId) {
		List<Map<String, Object>> list = friendService.getTodayFriend(loginUserId);
		return Result.createSuccessData(list);
	}

	@Login
	@RequestMapping("/getFriendList")
	@ApiOperation(("获取好友列表"))
	public Result getFriendList(@ApiIgnore @LoginUser Long loginUserId) {
		List<Map<String, Object>> friendList = friendService.getFriendList(loginUserId);
		return Result.data(friendList);
	}


	@Login
	@RequestMapping("/setIgnore")
	@ResponseBody
	@ApiOperation("消息免打扰")
	public Result setIgnore(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") int receiveTip, @RequestParam(defaultValue = "0") long destId) throws IOException {
		int row = friendService.updateFriendReceiveTip(receiveTip, loginUserId, destId);
		if (row > 0) {
			return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@ApiOperation("加好友")
	@Login
	@RequestMapping("/requestFriend")
	@ResponseBody
	@ApiImplicitParams({
		@ApiImplicitParam(name = "destId", value = "好友Id", example = "11111"),
	})
	public Result requestFriend(@ApiIgnore @LoginUser Long loginUserId, @RequestParam long destId, @RequestParam(required = false) String applyRemark) {
		// 如果 是人，
		return friendService.requestFriend(loginUserId, destId, applyRemark);
	}


	@Login
	@PostMapping("/bulkAddFriend")
	@ApiOperation("手機通訊錄添加")
	public Result bulkAddFriend(@ApiIgnore @LoginUser Long loginUserId, @RequestBody RecommendFriendVo recommendFriendVo){
		return Result.createSuccessData(friendService.bulkAddFriend(loginUserId, recommendFriendVo.getApplyRemark(), recommendFriendVo.getUserIds()));
	}
}
