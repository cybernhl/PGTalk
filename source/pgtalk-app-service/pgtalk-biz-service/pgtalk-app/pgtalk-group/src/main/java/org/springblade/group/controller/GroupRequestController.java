package org.springblade.group.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.group.service.IGroupRequestService;
import org.springblade.im.group.vo.GroupRequestVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 群邀請
 *
 * @author Tyd
 * @date 2021/01/06 14:39
 */
@RestController
@RequestMapping("/groupRequest")
@Api(tags = "群邀請")
@Slf4j
public class GroupRequestController {

    @Autowired
    private IGroupRequestService groupRequestService;

    @GetMapping("/list")
    @ApiOperation("群邀請")
    public Result<PgPage<GroupRequestVO>> groupRequestList(@ApiIgnore @LoginUser Long loginUserId, Long groupId, String keyword, PageDTO pageDTO)  {
        return Result.data(groupRequestService.getGroupRequestPage(loginUserId, groupId, keyword, pageDTO));
    }

	@GetMapping("/remove/{groupId}/{friendId}")
	@ApiOperation("移除群邀請")
	public Result removeGroupRequest(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long groupId, @PathVariable Long friendId)  {
		return Result.status(groupRequestService.withdrawGroupRequest(groupId, loginUserId, friendId));
	}
}
