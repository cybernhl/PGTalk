package org.springblade.operation.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.MongoPage;
import org.springblade.common.utils.Result;
import org.springblade.operation.service.AnnouncementMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author azx
 * @since 2021-01-07
 */
@Api(tags = "公告通知")
@RestController
@RequestMapping("/announcementMessage")
public class AnnouncementMessageController {

    @Autowired
    private AnnouncementMessageService announcementMessageService;

    @Login
    @ApiOperation("获取云端消息列表")
    @GetMapping("list")
    public Result<MongoPage> list(@ApiIgnore @LoginUser Long loginUserId,  @RequestParam(defaultValue = "4") int announcementType, @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "20") int pageSize) {
        MongoPage mongoPage = announcementMessageService.getList(loginUserId, announcementType, pageNo, pageSize);
        return Result.createSuccessData(mongoPage);
    }

}
