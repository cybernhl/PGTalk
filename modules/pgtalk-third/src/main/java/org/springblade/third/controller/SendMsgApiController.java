package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.third.model.dto.ChatMessageDTO;
import org.springblade.third.service.SendMsgApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 消息发送Api
 *
 * @author Tyd
 * @date 2020/08/10 17:18
 */
@Api(tags = "消息发送")
@Controller
@RequestMapping("/sendMsgApi")
public class SendMsgApiController {

    @Autowired
    private SendMsgApiService sendMsgApiService;

    @ApiOperation("发送消息")
    @PostMapping("/sendMsg")
    @ResponseBody
    public ApiResult sendMsg(@RequestBody ChatMessageDTO message) {
        return sendMsgApiService.forwardMessage(message);
    }

    @ApiOperation("发送语音拒绝消息")
    @PostMapping("/sendVoiceRejectionMsg")
    @ResponseBody
    public Result sendVoiceRejectionMsg(@RequestBody ChatMessageDTO message) {
        return sendMsgApiService.sendVoiceRejectionMsg(message);
    }

    @ApiOperation("是否接听")
    @PostMapping("/ifReceive")
    @ResponseBody
    public Result<Integer> ifReceive(@RequestBody ChatMessageDTO message) {
        return sendMsgApiService.ifReceive(message.getFromId(), message.getDestId(), message.getFromType());
    }
}
