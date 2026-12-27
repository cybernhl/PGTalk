package org.springblade.group.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.group.service.GroupBlacklistService;
import org.springblade.group.service.GroupConfigService;
import org.springblade.group.service.GroupMemberService;
import org.springblade.group.service.GroupService;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.group.entity.Group;
import org.springblade.im.group.entity.GroupConfig;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 群组
 *
 * @author azx
 * @date 2021/01/06 14:07
 */
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "群组管理")

@Slf4j
public class GroupController {

	@Autowired
	private GroupService groupService;
	@Autowired
	private GroupMemberService groupMemberService;
	@Autowired
	private GroupConfigService groupConfigService;
	@Autowired
	private GroupBlacklistService groupBlacklistService;

	@ApiOperation("创建群组")
	@Login
	@RequestMapping("/createGroup")
	public Result createGroup(String name, @ApiIgnore @LoginUser Long loginUserId, String ids, String headUrl) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return groupService.createGroup(user, name, ids, headUrl);
	}

	@Login
	@RequestMapping("/queryGroup")
	@ApiOperation("查询群组")
	public Result queryGroup(String groupName) {
		List<Group> list = groupService.getGroupByIdOrName(groupName);
		return Result.createSimpleSuccess(list);
	}

	@Login
	@RequestMapping("/getGroupById")
	@ApiOperation("獲取群組信息")
	public Result getGroupById(@RequestParam(defaultValue = "0") long groupId, long userId) {
		if (groupId > 0 && userId > 0) {
			Map<String, Object> result = groupService.getGroupInfo(userId, groupId);
			if (result == null) {
				return Result.createFail(TipConstant.GROUP_NOT_EXIT);
			}
			return Result.createSuccessData(result);
		}
		return Result.createFail(TipConstant.PARAMS_INCORRECT);
	}

	@Login
	@RequestMapping("/quitGroup")
	@ApiOperation("退群")
	public Result quitGroup(@RequestParam(defaultValue = "0") long groupId, @RequestParam(value = "black", defaultValue = "0") Integer black, @ApiIgnore @LoginUser Long loginUserId) {
		if (groupId > 0 && loginUserId > 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			return groupService.updateQuitGroup(groupId, user, black);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/updateGroup")
	@ApiOperation("更新群组")
	public Result updateGroup(long userId, @RequestParam(defaultValue = "0") long groupId, String name) {
		if (groupService.updateGroup(userId, groupId, name)) {
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		}
		return Result.createFail(TipConstant.PARAMS_EMPTY);
	}

	@Login
	@RequestMapping("/dismissGroup")
	@ApiOperation("解散群组")
	public Result dismissGroup(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId) {
		if (loginUserId > 0 && groupId > 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			return groupService.dismissGroup(user, groupId);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/transGroup")
	@ApiOperation("转让群组")
	public Result transGroup(@ApiIgnore @LoginUser Long loginUserId,
							 @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long destId) {
		if (loginUserId > 0 && groupId > 0 && destId > 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			return groupService.transGroupRequest(user, groupId, destId);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/transGroupConfirm")
	@ApiOperation("同意转让群组")
	public Result transGroupConfirm(long userId,
									@RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long destId,
									@RequestParam(defaultValue = "2") int accept) {
		if (userId > 0 && groupId > 0) {
			return groupService.transGroupConfirm(userId, groupId, accept);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/setGroupAdmin")
	@ApiOperation("设置群管理员")
	public Result setGroupAdmin(@ApiIgnore @LoginUser Long loginUserId,
								@RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long destId,
								@RequestParam(defaultValue = "1") int isSet) {
		if (loginUserId > 0 && groupId > 0) {
			return groupService.setGroupAdmin(loginUserId, groupId, destId, isSet);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/updateGroupDesc")
	@ApiOperation("更新群介绍")
	public Result updateGroupDesc(@ApiIgnore @LoginUser Long loginUserId,
								  @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "") String descriptions)
	{
		if (loginUserId > 0 && groupId > 0) {
			return groupService.updateGroupDescriptions(loginUserId, groupId, descriptions);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/updateJoinstatus")
	@ApiOperation("更新加入状态")
	public Result updateJoinstatus(@ApiIgnore @LoginUser Long loginUserId,
								   @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") int status,
								   @RequestParam(defaultValue = "") String question, @RequestParam(defaultValue = "") String answer,
								   @RequestParam(defaultValue = "0.00") BigDecimal fee) {
		GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, loginUserId);
		if (member != null) {
			if (status < 0 || status > 6) {
				return Result.createFail(TipConstant.NETWORK_BUSY);
			}
			if (status == 2 && StringUtils.isBlank(question)) {
				return Result.createFail(TipConstant.CONFIGURE_CORRECT_QUESTION);
			}
			if (status == 3 && (StringUtils.isBlank(question) || StringUtils.isBlank(answer))) {
				return Result.createFail(TipConstant.CONFIGURE_CORRECT_QUESTION_ANSWER);
			}
			int role = member.getRole() != null ? member.getRole() : 3;
			if (role != 1 && role != 2) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			if (groupService.updateGroupJoinStatusFromDatabase(groupId, status, question, answer, fee) > 0) {
				return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.NOT_IN_GROUP);
	}

	@Login
	@RequestMapping("/queryGroupConfig")
	@ApiOperation("获取群组配置")
	public Result queryGroupConfig(@RequestParam(defaultValue = "0") long userId) {
		List<GroupConfig> list = groupConfigService.getGroupConfig();
		if (list == null) {
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createSimpleSuccess(list);
	}

	@Login
	@RequestMapping("/updateGroupSilence")
	@ApiOperation("更新群组禁言")
	public Result updateGroupSilence(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Long groupId, @RequestParam(defaultValue = "") String opt) {
		if (loginUserId > 0 && groupId > 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
			if (member != null) {
				int role = member.getRole() != null ? member.getRole() : 3;
				if (role != 1) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				int option = (opt.equals("1") && StringUtils.isNotBlank(opt)) ? 1 : 0;
				boolean res = groupService.updateGroupSilence(user, groupId, option);
				if (res) {
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				}
				return Result.createFail(TipConstant.ERROR);
			}
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/updateGroupMsgtop")
	@ApiOperation("更新群聊置顶")
	public Result updateGroupMsgtop(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Long groupId, @RequestParam(defaultValue = "") String opt) {
		if (loginUserId > 0 && groupId > 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
			if (member != null) {
				int role = member.getRole() != null ? member.getRole() : 3;
				if (role != 1) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				int option = ("1".equals(opt) && StringUtils.isNotBlank(opt)) ? 1 : 0;
				boolean success = groupService.updateGroupMsgTop(user, groupId, option);
				if (success) {
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				}
				return Result.createFail(TipConstant.ERROR);
			}
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/updateGroupSnapchat")
	@ApiOperation("群组阅后即焚开启状态")
	public Result updateGroupSnapchat(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long memberId, @RequestParam(defaultValue = "-1") Integer opt) {
		if (loginUserId > 0 && groupId > 0 && opt >= 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
			if (member != null) {
				int role = member.getRole() != null ? member.getRole() : 3;
				if (role == 3) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				if (opt == 0 || opt == 1) {
					boolean success = groupService.updateGroupSnapchat(user, groupId, opt);
					if (success) {
						return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
					}
				}
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.PARAMS_EMPTY);

	}

	@Login
	@RequestMapping("/updateGroupMemViewStatus")
	@ApiOperation("群组成员查看资料状态")
	public Result updateGroupMemViewStatus(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long memberId, @RequestParam(defaultValue = "-1") Integer opt) {
		if (loginUserId > 0 && groupId > 0 && opt >= 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
			if (member != null) {
				int role = member.getRole() != null ? member.getRole() : 3;
				if (role == 3) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				if (opt == 0 || opt == 1) {
					boolean success = groupService.updateGroupMemViewStatus(user, groupId, opt);
					if (success) {
						return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
					}
				}
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.ERROR);

	}

	@Login
	@RequestMapping("/updateGroupScreen")
	@ApiOperation("群组截屏通知开启状态")
	public Result updateGroupScreen(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long memberId, @RequestParam(defaultValue = "-1") Integer opt) {
		if (loginUserId > 0 && groupId > 0 && opt >= 0) {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
			if (member != null) {
				int role = member.getRole() != null ? member.getRole() : 3;
				if (role == 3) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				if (opt == 0 || opt == 1) {
					boolean res = groupService.updateGroupScreen(user, groupId, opt);
					if (res) {
						return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
					}
				}
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.ERROR);

	}

	/**
	 * 变更群成员拉人是否需要审核 chat/updateGroupInivteAuth
	 *
	 * @param loginUserId    群主或管理员ID
	 * @param groupId 群组ID
	 * @param opt     变更状态 0 关闭 1 开启
	 */
	@Login
	@RequestMapping("/updateGroupInivteAuth")
	@ApiOperation("变更群成员拉人是否需要审核")
	public Result updateGroupInivteAuth(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "-1") Integer opt) {
		if (loginUserId > 0 && groupId > 0 && opt >= 0) {
			GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
			if (member != null) {
				int role = member.getRole() != null ? member.getRole() : 3;
				if (role == 3) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				if (opt == 0 || opt == 1) {
					boolean res = groupService.updateGroupInivteAuth(loginUserId, groupId, opt);
					if (res) {
						return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
					}
				}
			}
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createFail(TipConstant.ERROR);

	}

	@Login
	@RequestMapping("/setGroupHeader")
	@ApiOperation("设置群组头像")
	public Result setGroupHeader(@ApiIgnore @LoginUser Long loginUserId,
								 long groupId, String url) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
		if (member != null) {
			int role = member.getRole() != null ? member.getRole() : 3;
			if (role != 1 && role != 2) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			groupService.updateGroupHeadFromDatabase(groupId, url);
			groupService.sendNoticeToMembers(user, groupId, url, IMConstants.MSG_TYPE_CHANGE_GROUP_HEAD);
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/getGroupBlacklist")
	@ApiOperation("获取群组黑名单")
	public Result<PgPage<Map<String,Object>>> getGroupBlacklist(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		PgPage<Map<String, Object>> pgPage = groupBlacklistService.getGroupBlacklist(loginUserId, pageDTO);
		return Result.createSuccessData(pgPage);
	}

	@Login
	@RequestMapping("/removeGroupBlacklist")
	@ApiOperation("移除群组黑名单")
	public Result getGroupBlacklist(@ApiIgnore @LoginUser Long loginUserId, @RequestParam("groupId") Long groupId) {
		if (groupId <= 0) {
			return Result.createFail(TipConstant.ERROR);
		}
		boolean success = groupBlacklistService.removeBlacklist(groupId, loginUserId);
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/getGroupList")
	@ApiOperation("获取群组列表")
	public Result getGroupList(@ApiIgnore @LoginUser Long loginUserId) {
		List<Map<String, Object>> groupList = groupMemberService.getGroupsInfo(loginUserId);
		return Result.data(groupList);
	}

	@Login
	@RequestMapping("/setIgnore")
	@ResponseBody
	@ApiOperation("消息免打扰")
	public Result setIgnore(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") int receiveTip, @RequestParam(defaultValue = "0") long destId) {
		int row = groupMemberService.updateGroupMemberReceiveTip(receiveTip, loginUserId, destId);
		if (row > 0) {
			return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@ApiOperation("加群")
	@Login
	@RequestMapping("/requestGroup")
	@ResponseBody
	@ApiImplicitParams({
		@ApiImplicitParam(name = "destId", value = "群id", example = "11111"),
	})
	public Result requestGroup(@ApiIgnore @LoginUser Long loginUserId, @RequestParam long destId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		return groupService.requestGroupJoin(user, destId);
	}

	@ApiOperation("是否開啓公開搜索")
	@Login
	@RequestMapping("/updateGroupIsPublicSearch")
	@ResponseBody
	public Result updateGroupIsPublicSearch(@ApiIgnore @LoginUser Long loginUserId,@RequestParam(defaultValue = "0") long groupId,Integer isPublicSearch){
		if (loginUserId > 0 && groupId > 0) {
			return groupService.updateGroupIsPublicSearch(loginUserId,groupId,isPublicSearch);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@RequestMapping("/getPublicGroup")
	@ApiOperation("獲取公開群組")
	public Result getPublicGroup(@ApiIgnore @LoginUser Long loginUserId,String groupName) {
		return Result.data(groupService.getPublicGroup(loginUserId,groupName));
	}
}
