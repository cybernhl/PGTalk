package org.springblade.group.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.group.service.GroupMemberService;
import org.springblade.group.service.GroupService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.group.entity.Group;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 群成员
 *
 * @author Tyd
 * @date 2021/01/06 14:41
 */
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "群成员管理")

@Slf4j
public class GroupMemberController {

    @Autowired
    private GroupService groupService;
    @Autowired
    private GroupMemberService groupMemberService;
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private IFriendClient friendClient;

    @Login
    @RequestMapping("/getGroupMember")
    @ApiOperation("获取群组成员")
    public Result getGroupMember(@RequestParam(defaultValue = "0") long groupId) {
        List<Map<String, Object>> list = groupService.getAllMember(groupId);
        return Result.createSimpleSuccess(list);
    }

	@Login
	@RequestMapping("/getGroupMemberCount")
	@ApiOperation("获取群组成员数量")
	public Result<Integer> getGroupMemberCount(@RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") String version) {
		Integer memberCount = groupService.getAllMemberSize(groupId);
		return Result.data(memberCount);
	}

	@Login
    @RequestMapping("/addGroupMember")
    @ApiOperation("添加群组成员")
    public Result addGroupMember(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId, String inviteIds) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        return groupService.sendInviteGroupMessage(inviteIds, groupId, user);
    }

    @Login
    @RequestMapping("/removeGroupMember")
    @ApiOperation("移除群成员")
    public Result removeGroupMember(@ApiIgnore @LoginUser Long loginUserId,
									@RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") String destId) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, loginUserId);
        if (member != null) {
            int role = member.getRole() != null ? member.getRole() : 3;
            if (role != 1 && role != 2) {
                return Result.createFail(TipConstant.NOT_ALLOW);
            }
            return groupMemberService.removeGroupMember(user, groupId, destId, role);
        }
        return Result.createFail(TipConstant.NOT_IN_GROUP);
    }

    @Login
    @RequestMapping("/requestGroupJoin")
    @ApiOperation("请求加入群聊")
    public Result requestGroupJoin(@ApiIgnore @LoginUser Long loginUserId,
								   @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "") String answer) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        int flag = groupService.requestGroupJoinWithQuestion(user, groupId, answer);
        if (flag != 0) {
            String result;
            switch (flag) {
                case 1:
                    result = TipConstant.VALID_INFO_EMPTY;
                    break;
                case 2:
                    result = TipConstant.ADD_GROUP_QUESTION_INCORRECT;
                    break;
                case 3:
                    result = TipConstant.NOT_ALLOWED_TO_JOIN;
                    break;
                case 4:
                    result = TipConstant.PLEASE_PAY_FIRST;
                    break;
                case 5:
                    result = TipConstant.GROUP_MEMBER_LIMIT;
                    break;
                case 6:
                    result = TipConstant.IS_GROUP_MEMBER;
                    break;
                case 7:
                    result = TipConstant.DO_NOT_APPLY_AGAIN;
                    break;
                default:
                    result = TipConstant.NETWORK_BUSY;
                    break;
            }
            return Result.createSimpleSuccess(-flag, result);
        } else {
            return Result.createSimpleSuccess(TipConstant.SUCCESS);
        }
    }

    @Login
    @RequestMapping("/payForGroupJoin")
    @ApiOperation("支付-加群")
    public Result payForGroupJoin(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId,
								  @RequestParam(defaultValue = "") String pwd) {
        Group group = groupService.getById(groupId);
        if (group == null) {
            return Result.createFail(TipConstant.GROUP_NOT_EXIT);
        }
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        return groupService.payForGroupJoin(user, groupId, pwd);
    }

    /**
     * 更新群成员信息
     *
     * @param userId  操作者
     * @param groupId 群组id
     * @param destId  更新用户
     * @param type    更新类型 1 加群验证 2 禁言 3 扩展字段 4 记录加群方式
     * @param ope     更新内容 {0:拒绝加群，1:同意加群},{禁言时间：单位秒 例：600->十分钟}
     * @param ext     群成员扩展字段 type 4 记录加群方式内容
     */
    @Login
    @RequestMapping("/updateGroupMember")
    @ApiOperation("更新群成员信息")
    public Result updateGroupMember(@RequestParam(defaultValue = "0") long userId, @RequestParam(defaultValue = "0") long groupId,
									@RequestParam(defaultValue = "0") long destId, @RequestParam(defaultValue = "0") int type,
									@RequestParam(defaultValue = "0") int ope, @RequestParam(defaultValue = "") String ext) {
        return groupMemberService.updateGroupMember(userId, groupId, destId, type, ope, ext);
    }

    @Login
    @RequestMapping("/updateGroupMemberMark")
    @ApiOperation("修改成员备注")
    public Result updateGroupMemberMark(long userId, @RequestParam(defaultValue = "0") long groupId, String markName) {
        if (groupMemberService.updateGroupMemberMark(userId, groupId, markName) > 0) {
            return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
        }
        return Result.createFail(TipConstant.PARAMS_EMPTY);
    }

    /**
     * 查询退群成员列表 chat/getGroupMemberOut
     *
     * @param userId  用户ID
     * @param groupId 群组Id
     * @param pageNo  分页
     */
    @Login
    @RequestMapping("/getGroupMemberOut")
    @ApiOperation("查询退群成员列表")
    public Result getGroupMemberOut(@RequestParam(defaultValue = "0") long userId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "1") Integer pageNo) {
        if (userId > 0) {
            return Result.createSuccessData(groupMemberService.getGroupMemberOut(groupId, pageNo));
        }
        return Result.createFail(TipConstant.ERROR);
    }

    /**
     * 查询用户群资料
     *
     * @param groupId 群组id
     * @param loginUserId    当前用户id
     * @param destId  查询用户id
     */
    @Login
    @RequestMapping("/getGroupMemberById")
    @ApiOperation("查询用户群资料")
    public Result getGroupMemberById(@ApiIgnore @LoginUser Long loginUserId, long destId, long groupId) {
        if (loginUserId > 0 && destId > 0 && groupId > 0) {
			ImUser user = PGTalkUserCache.getImUser(destId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			HashMap<String, Object> data = new HashMap<>(JSON.parseObject(JSON.toJSONString(user, SerializerFeature.WriteNullStringAsEmpty)));
            data.put("pwd", "");
            data.put("longitude", "");
            data.put("latitude", "");
            data.remove("salt", "");
            data.put("IMNo", "");
            data.putAll(friendClient.getFeedAuth(loginUserId, destId).getData());
            data.put("groupInfo", groupMemberService.getGroupMember(groupId, destId));
            return Result.createSuccessData(data);
        }
        return Result.createFail(TipConstant.PARAMS_EMPTY);
    }
}
