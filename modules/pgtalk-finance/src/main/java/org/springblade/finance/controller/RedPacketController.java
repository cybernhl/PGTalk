package org.springblade.finance.controller;

import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.enums.DestTypeEnums;
import org.springblade.finance.model.constants.FinaceConstants;
import org.springblade.finance.service.RedpacketHistoryService;
import org.springblade.finance.service.RedpacketService;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.Redpacket;
import org.springblade.im.finance.entity.RedpacketHistory;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 红包
 *
 * @author Tyd
 * @date 2021/01/06 15:24
 */
@RestController
@RequestMapping(value = "/chat", method = {RequestMethod.GET, RequestMethod.POST})
@Api(tags = "红包")

@Slf4j
public class RedPacketController {

    @Autowired
    private RedpacketService redpacketService;
    @Autowired
    private IGroupClient groupClient;
    @Autowired
    private RedpacketHistoryService redpacketHistoryService;
    @Autowired
    private MessageFactory msgFactory;
    @Autowired
    private IAppUserClient appUserClient;
    @Autowired
    private ProducerManger producerManger;

    /**
     * 群主获取群组未领取的红包信息 chat/getGroupRedPacket
     *
     * @param groupId 群组Id
     * @param userId  用户Id
     * @param pageNo  分页
     */
    @Login
    @RequestMapping("/getGroupRedPacket")
    @ApiOperation("群主获取群组未领取的红包信息")
    public Result getGroupRedPacket(@RequestParam(defaultValue = "0") long groupId, @RequestParam(defaultValue = "0") long userId, @RequestParam(defaultValue = "1") Integer pageNo) {
        if (userId > 0 && groupId > 0) {
			R<GroupMember> groupMemberR = groupClient.getAcceptGroupMemberFromDatabase(groupId, userId);
			GroupMember member = groupMemberR.getData();
            if (groupMemberR.isSuccess() && member.getRole() != null && member.getRole() == 1) {
                return Result.createSuccessData(redpacketService.getGroupRedPacket(userId, groupId, pageNo));
            }
        }
        return Result.createFail(TipConstant.ERROR);

    }

    /**
     * 查询红包开启状态 chat/getPacketStatus
     *
     * @param loginUserId        用户ID
     * @param redpacketId 红包ID
     */
    @Login
    @RequestMapping("/getPacketStatus")
    @ApiOperation("查询红包开启状态")
    public Result getPacketStatus(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") long redpacketId) {
        if (loginUserId > 0 && redpacketId > 0) {
            return Result.createSuccessData(redpacketService.getRedPacketOpenStatus(loginUserId, redpacketId));
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/getRedPacketHistory")
    @ApiOperation("获取红包记录")
    public Result getRedPacketHistory(@ApiIgnore @LoginUser Long loginUserId, long redPacketId) {
        if (loginUserId > 0 && redPacketId > 0) {
            if (!redpacketService.checkRedPacket(redPacketId)) {
                return Result.createFail(TipConstant.RED_PACKET_NOT_EXIT);
            }
            Map<String, Object> map = redpacketHistoryService.getRedPacketHistoryInfo(redPacketId, loginUserId);
            return Result.createSuccessData(map);
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/openRedPacket")
    @ApiOperation("领取红包")
	@RedisLock(value = "OpenRedPacketLock:", param = "#loginUserId")
    public Result openRedPacket(@ApiIgnore @LoginUser Long loginUserId, long redPacketId, String msgId) throws IOException {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        Long userId = user.getId();
        int openLimit = redpacketService.checkOpenLimit(redPacketId, userId);
        if (openLimit == 1) {
            return Result.createSimpleSuccess(5, TipConstant.RED_PACKET_NOT_EXIT);
        } else if (openLimit == -1) {
            return Result.createSimpleSuccess(4, TipConstant.YOU_NOT_IN_SPECIFIED_OBJECT_CANNOT_BE_OPENED);
        }
        List<RedpacketHistory> list = redpacketHistoryService.getRedpacketHistoryList(userId, redPacketId);
        if (list != null && list.size() > 0) {
            return Result.createSimpleSuccess(2, TipConstant.YOU_HAVE_ALREADY_RECEIVED);
        }
        if (redPacketId > 0 && userId > 0) {
            Redpacket redPacket = redpacketService.getById(redPacketId);
            if (redPacket.getStatus() == 1) {
                String amount = redpacketService.updateRedPacket(redPacketId, msgId, user);
                if (amount != null) {
                    return Result.createSuccessData(amount);
                } else {
                    return Result.createSimpleSuccess(3, TipConstant.ALREADY_RECEIVED);
                }
            } else if (redPacket.getStatus() == 2) {
                return Result.createSimpleSuccess(3, TipConstant.ALREADY_RECEIVED);
            } else {
                return Result.createFail(TipConstant.RED_PACKET_EXPIRED);
            }
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/sendRedPacketNew")
    @ApiOperation("发送红包")
    public Result sendRedPacketNew(int redPacketCount,
								   @ApiIgnore @LoginUser Long loginUserId, BigDecimal redPacketAmount, int destType, long destId, int redPacketType,
								   @RequestParam(defaultValue = "恭喜发财") String redPacketContent, @RequestParam(defaultValue = "") String command,
								   @RequestParam(defaultValue = "") String limit, @RequestParam(defaultValue = "") String version, String payPwd) throws IOException {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        redPacketAmount = MoneyFormatUtils.moneyFormatToBigDecimal(redPacketAmount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
        if (BigDecimal.ZERO.compareTo(redPacketAmount) >= 0) {
            return Result.createFail(TipConstant.MONEY_INCORRECT);
        }

        Long userId = user.getId();
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}

		//判斷是否開啓個人口令紅包
		if (destType == DestTypeEnums.個人紅包.getCode() && redPacketType == FinaceConstants.RED_PACKET_TYPE_COMMAND){
			Boolean enableSelfPwdRedPacket = Func.toBoolean(ParamCache.getValue(ParamConstant.IS_ENABLE_SELF_PWD_RED_PACKET), false);
			if (!enableSelfPwdRedPacket){
				return Result.createFail(TipConstant.NO_ENABLE_PWD_RED_PACKET);
			}
		}

		//判斷是否開啓群組口令紅包
		if (destType == DestTypeEnums.群組紅包.getCode() && redPacketType == FinaceConstants.RED_PACKET_TYPE_COMMAND ){
			Boolean enableGroupsPwdRedPacket = Func.toBoolean(ParamCache.getValue(ParamConstant.IS_ENABLE_GROUPS_PWD_RED_PACKET), false);
			if (!enableGroupsPwdRedPacket){
				return Result.createFail(TipConstant.NO_ENABLE_PWD_RED_PACKET);
			}
		}

        if (redPacketType > 0 && destId > 0 && redPacketCount > 0 && redPacketCount < 20000 && userId > 0 && destType > 0) {

            if (redPacketAmount.compareTo(new BigDecimal("0.01")) < 0) {
                return Result.createFail(TipConstant.RED_PACKET_ILLEGAL);
            }

            String redPacket = ParamCache.getValue(SysConfigEnum.红包金额上限.getCode());

            BigDecimal redPacketAmountLimit = new BigDecimal("1000");

            if (Func.isNotBlank(redPacket)) {
                redPacketAmountLimit = new BigDecimal(redPacket);
            }

            if (redPacketType == FinaceConstants.RED_PACKET_TYPE_AVG) {
                if (redPacketAmount.compareTo(redPacketAmountLimit) > 0) {
                    return Result.createFailI18n(TipConstant.SINGLE_RED_PACKET_CANNOT_EXCEED, redPacketAmountLimit);
                }
            } else {

                // 计算单个红包限额
                BigDecimal divide = redPacketAmount.divide(new BigDecimal(redPacketCount), 2, BigDecimal.ROUND_DOWN);

                if (divide.compareTo(redPacketAmountLimit) > 0) {
                    return Result.createFailI18n(TipConstant.SINGLE_RED_PACKET_CANNOT_EXCEED, redPacketAmountLimit);
                }
            }

            String redPacketNumberConfig = ParamCache.getValue(SysConfigEnum.红包数量上限.getCode());
            int redPacketNumber = 200;
            if (Func.isNotBlank(redPacketNumberConfig)) {
                redPacketNumber = Integer.parseInt(redPacketNumberConfig);
            }

            if (redPacketNumber < redPacketCount) {
                return Result.createFailI18n(TipConstant.SINGLE_RED_PACKET_CANNOT_EXCEED, redPacketNumber);
            }

            long id = redpacketService.createRedPacket(redPacketCount, userId, redPacketAmount, destType, destId, redPacketType, redPacketContent, command, limit);
            if (id > 0) {
                // 创建红包实体成功 发送红包
                ImMessage msg = msgFactory.redPacketNotice(id, userId, destId, destType, redPacketContent,
                        command, redPacketType, user);
                if (StringUtils.isBlank(version)) {
                    if (destType == IMConstants.MSG_FROM_GROUP) {
                        // 通知群用户有红包
                        producerManger.sendForwardAndStoreMsg(msg, destId, IMConstants.MSG_FROM_GROUP);
                    }

                    if (destType == IMConstants.MSG_FROM_P2P) {
                        // 如果是个人之间的红包,通知好友有红包
                        producerManger.sendForwardAndStoreMsg(msg, destId);
                    }


                }
                HashMap<String, Object> res = new HashMap<>();
                res.put("id", id);
                res.put("msg", msg);
                return Result.createSuccessData(res);
            } else if (id == -1) {
                return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
            } else if (id == -2) {
                return Result.createFail(TipConstant.RED_PACKET_COUNT_AND_MONEY_INCOMPATIBLE);
            }
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/sendRedPacket")
    @ApiOperation("发红包")
    public Result sendRedPacket(int redPacketCount,
								@ApiIgnore @LoginUser Long loginUserId, BigDecimal redPacketAmount, int destType, long destId, int redPacketType, @RequestParam(defaultValue = "1") int device,
								@RequestParam(defaultValue = "恭喜发财") String redPacketContent, @RequestParam(defaultValue = "") String command, @RequestParam(defaultValue = "") String limit
            , String payPwd) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
        redPacketAmount = MoneyFormatUtils.moneyFormatToBigDecimal(redPacketAmount, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
        if (BigDecimal.ZERO.compareTo(redPacketAmount) >= 0) {
            return Result.createFail(TipConstant.MONEY_INCORRECT);
        }

        Long userId = user.getId();

		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			Result.getResponse(validatePayPwd.getCode(),  Kv.create().set("info", validatePayPwd.getMsg()));
		}

        if (redPacketType > 0 && destId > 0 && redPacketCount > 0 && redPacketCount < 20000 && userId > 0
                && destType > 0) {

            long id = redpacketService.createRedPacket(redPacketCount, userId, redPacketAmount, destType, destId,
                    redPacketType, redPacketContent, command, limit);
            if (id > 0) {
                // 创建红包实体成功 发送红包
                ImMessage msg = msgFactory.redPacketNotice(id, userId, destId, destType, redPacketContent,
                        command, redPacketType, user);
                if (destType == IMConstants.MSG_FROM_GROUP) {
                    // 通知群用户有红包
                    producerManger.sendForwardAndStoreMsg(msg, destId, IMConstants.MSG_FROM_GROUP);
                }

                if (destType == IMConstants.MSG_FROM_P2P) {
                    // 如果是个人之间的红包,通知好友有红包
                    producerManger.sendForwardAndStoreMsg(msg, destId);
                }
                return Result.createSuccessData(id);
            } else if (id == -2) {
                return Result.createFail(TipConstant.RED_PACKET_COUNT_AND_MONEY_INCOMPATIBLE);
            }
        }
        return Result.createFail(TipConstant.ERROR);
    }

    @Login
    @RequestMapping("/redPacketConfig")
    @ApiOperation("获取红包配置")
    public Result redPacketConfig() {
        Map<String, Object> result = Maps.newHashMap();
        result.put("redPacketAmountLimit", Func.toStr(ParamCache.getValue(SysConfigEnum.红包金额上限.getCode()), "1000"));
        result.put("redPacketNumber", Func.toStr(ParamCache.getValue(SysConfigEnum.红包数量上限.getCode()), "200"));
        result.put("isEnableSelfPwdRedPacket", Func.toBoolean(ParamCache.getValue(ParamConstant.IS_ENABLE_SELF_PWD_RED_PACKET), false));
        result.put("isEnableGroupsPwdRedPacket", Func.toBoolean(ParamCache.getValue(ParamConstant.IS_ENABLE_GROUPS_PWD_RED_PACKET), false));
        return Result.createSuccessData(result);
    }
}
