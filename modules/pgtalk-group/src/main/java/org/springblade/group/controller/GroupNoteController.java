package org.springblade.group.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.group.service.GroupMemberService;
import org.springblade.group.service.GroupNoteService;
import org.springblade.im.common.tool.consant.TipConstant;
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

import java.io.IOException;
import java.util.HashMap;

/**
 * 群公告
 *
 * @author Tyd
 * @date 2021/01/06 14:39
 */
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "群公告")

@Slf4j
public class GroupNoteController {

    @Autowired
    private GroupMemberService groupMemberService;
    @Autowired
    private GroupNoteService groupNoteService;
	@Autowired
	private IAppUserClient appUserClient;

    @Login
    @RequestMapping("/createGroupNote")
    @ApiOperation("创建群公告")
    public Result createGroupNote(@ApiIgnore @LoginUser Long loginUserId, Long groupId, String content, String title) throws IOException {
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
            if (groupNoteService.createNote(title, content, user, groupId)) {
                return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
            }
            return Result.createFail(TipConstant.ERROR);
        }
        return Result.createFail(TipConstant.NOT_IN_GROUP);
    }

    @Login
    @RequestMapping("/getNoteList")
    @ApiOperation("获取群公告")
    public Result getNoteList(@ApiIgnore @LoginUser Long loginUserId, long groupId, @RequestParam(defaultValue = "1") int pageNo) {
        GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, loginUserId);
        if (member != null) {
            int role = member.getRole() != null ? member.getRole() : 3;
            int editable = 0;
            if (role == 1 || role == 2) {
                editable = 1;
            }
            PgPage page = groupNoteService.getNoteList(loginUserId, groupId, pageNo);
            HashMap<String, Object> data = new HashMap<>();
            data.put("list", page.getList());
            data.put("pageNo", page.getPageNo());
            data.put("pageSize", page.getPageSize());
            data.put("totalCount", page.getTotalCount());
            data.put("orderBy", page.getOrderBy());
            data.put("orderType", page.getOrderType());
            data.put("totalPage", page.getTotalPage());
            data.put("editable", editable);
            return Result.createSuccessData(data);
        }
        return Result.createFail(TipConstant.NOT_IN_GROUP);
    }

    @Login
    @RequestMapping("/updateGroupNote")
    @ApiOperation("更新群公告")
    public Result updateGroupNote(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long noteId, String content, String title) {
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
            if (groupNoteService.updateGroupNote(user, noteId, content, title) > 0) {
                return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
            }
            return Result.createFail(TipConstant.PARAMS_EMPTY);
        }
        return Result.createFail(TipConstant.NOT_IN_GROUP);
    }

    @Login
    @RequestMapping("/deleteGroupNote")
    @ApiOperation("删除群公告")
    public Result deleteGroupNote(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long noteId) {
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
            if (groupNoteService.deleteGroupNote(noteId)) {
                return Result.createSimpleSuccess(TipConstant.SUCCESS);
            }
            return Result.createFail(TipConstant.ERROR);
        }
        return Result.createFail(TipConstant.NOT_IN_GROUP);
    }
}
