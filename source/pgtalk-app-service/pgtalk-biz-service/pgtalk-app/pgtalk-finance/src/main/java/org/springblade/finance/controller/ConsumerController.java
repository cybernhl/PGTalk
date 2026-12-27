package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.finance.model.dto.ConsumptionRefundDTO;
import org.springblade.finance.service.ConsumerRefundRecordService;
import org.springblade.finance.service.ConsumerTransferRecordService;
import org.springblade.im.finance.vo.ConsumerTransferRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 消费
 *
 * @author Tyd
 * @date 2021/03/19 16:46
 */
@Slf4j
@RestController
@RequestMapping("/consumer")

@Api(tags = "消费相关")
public class ConsumerController {

    @Autowired
    private ConsumerTransferRecordService consumerTransferRecordService;

    @Autowired
    private ConsumerRefundRecordService consumerRefundRecordService;

    @Login
    @GetMapping("/consumerRecord")
    @ResponseBody
    @ApiOperation("消费历史")
    public Result<PgPage<ConsumerTransferRecordVO>> consumerRecord(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") Integer pageNo) {
        return consumerTransferRecordService.getConsumerTransferRecordList(loginUserId, pageNo);
    }

    @Login
    @PostMapping("/consumerRefund")
    @ResponseBody
    @ApiOperation("消费退款")
    public Result consumerRefund(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ConsumptionRefundDTO dto) {
        return consumerTransferRecordService.consumptionRefund(loginUserId, dto);
    }

    @Login
    @GetMapping("/consumerRefundRecord")
    @ResponseBody
    @ApiOperation("退款记录")
    public Result<PgPage<Map<String,Object>>> consumerRefundRecord(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") Integer pageNo) {
        return consumerRefundRecordService.getConsumerRefundRecordList(loginUserId, pageNo);
    }

}
