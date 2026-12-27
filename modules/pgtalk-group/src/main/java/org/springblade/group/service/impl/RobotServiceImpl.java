package org.springblade.group.service.impl;

import com.alibaba.fastjson.JSON;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.group.cache.GroupMemberCacheManager;
import org.springblade.group.cache.RobotCacheManager;
import org.springblade.group.service.GroupMemberService;
import org.springblade.group.service.GroupService;
import org.springblade.group.service.RobotService;
import org.springblade.group.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.group.entity.Group;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;

/**
 * 机器人
 *
 * @author Tyd
 * @date 2020/12/03 20:33
 */
@Service
public class RobotServiceImpl implements RobotService {

    @Autowired
    private MessageFactory factory;

    @Autowired
    private GroupService groupService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private GroupMemberService groupMemberService;


    @Autowired
    private GroupMemberCacheManager groupMemberCacheManager;

    @Autowired
    private RobotCacheManager robotCacheManager;

    @Override
	public Result openRobot(Long groupId, Long userId) throws IOException {
        GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
        if (member != null && member.getRole() == 1) {
            //查询群组信息
            Group group = groupService.getById(groupId);
            if (group != null) {
                Long memberId = Func.toLong(ParamCache.getValue(SysConfigEnum.机器人ID.getCode()), 0);
                if (memberId == 0) {
                    return Result.createFail(TipConstant.ROBOT_OPEN_FAIL);
                }
                ImUser robotUser = PGTalkUserCache.getImUser(memberId);
                if (robotUser == null) {
                    return Result.createFail(TipConstant.ROBOT_OPEN_FAIL);
                }
                if (group.getRobot() == 0) {
                    //更新群组
                    group.setRobot(1);
                    groupService.updateById(group);
                    //群组成员中删除机器人
                    groupMemberService.deleteGroupMember(groupId,memberId);
                    //将机器人加入群组成员
                    GroupMember groupMember = new GroupMember();
                    groupMember.setCreateTime(System.currentTimeMillis());
                    groupMember.setCreatorId(userId);
                    groupMember.setUserId(memberId);
                    groupMember.setRole(3);
                    groupMember.setIsAccept(1);
                    groupMember.setGroupId(groupId);
                    groupMember.setReceiveTip(1);
                    groupMemberService.save(groupMember);
                    //更新缓存
                    groupMemberService.addGroupMemberCache(groupId, groupMember, 0);
                    groupMemberService.updateGroupHeadDelay(groupId);
                    robotCacheManager.cleanRobotCache(groupId,1);
                    ImUser imUser = PGTalkUserCache.getImUser(memberId);
                    ImMessage message = factory.joinedGroupNotice(memberId, groupId,imUser);
                    message.setMessageType(IMConstants.MESSAGE_ROBOT_OPEN);
                    //通知群成员，开启了群聊机器人
                    producerManger.sendForwardAndStoreMsg(message, groupId, IMConstants.MSG_FROM_GROUP);
                    return Result.createSimpleSuccess(TipConstant.ROBOT_OPEN_SUCCESS);
                } else {
                    return Result.createFail(TipConstant.ROBOT_IS_OPEN);
                }
            } else {
                return Result.createFail(TipConstant.SEARCH_FAIL);
            }
        } else {
            return Result.createFail(TipConstant.ROBOT_OPEN_NO_AUTH);
        }
    }

    @Override
	public Result closeRobot(Long groupId, Long userId) throws IOException {
        //查询用户是否是群主
        GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
        if (member != null && member.getRole() == 1) {
            //查询群组信息
            Group group = groupService.getById(groupId);
            if (group.getRobot() == 1) {
                //更新群组
                group.setRobot(0);
                group.setIsset(0);
                group.setWelcome("");
                groupService.updateById(group);
                Long memberId = Func.toLong(ParamCache.getValue(SysConfigEnum.机器人ID.getCode()), 0);
                if (memberId == 0) {
                    return Result.createSimpleSuccess(TipConstant.ROBOT_CLOSE_FAIL);
                }
                groupMemberService.deleteGroupMember(groupId,memberId);
                // 更新缓存
                groupMemberCacheManager.removeGroupMemberCache(groupId, memberId);
                groupMemberService.updateGroupHeadDelay(groupId);
                robotCacheManager.cleanRobotCache(groupId,0);
                //发送消息内容
                HashMap<String, Object> content = new HashMap<>();
                content.put("groupId", groupId);
                content.put("memberId", memberId);
                content.put("userId", userId);
                //通知群成员，关闭了群聊机器人
                ImUser user = PGTalkUserCache.getImUser(memberId);
                ImMessage msg = factory.modifyGroupNoticeCommon(memberId, groupId, JSON.toJSONString(content), IMConstants.MESSAGE_ROBOT_CLOSE,user);
                producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
                return Result.createSimpleSuccess(TipConstant.ROBOT_CLOSE_SUCCESS);
            } else {
                return Result.createFail(TipConstant.ROBOT_IS_CLOSE);
            }
        } else {
            return Result.createFail(TipConstant.ROBOT_CLOSE_NO_AUTH);
        }
    }


    @Override
	public Result setWelcome(Long groupId, Long userId, String welcome) {
        GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
        if (member != null && member.getRole() == 1) {
            try {
                Group group = groupService.getById(groupId);
                group.setIsset(1);
                group.setWelcome(welcome);
                groupService.updateById(group);
                return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
            } catch (Exception e) {
                return Result.createFail(TipConstant.ERROR);
            }
        } else {
            return Result.createFail(TipConstant.NOT_ALLOW);
        }
    }

    @Override
	public Result cancelWelcome(Long groupId, Long userId) {
        GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
        if (member != null && member.getRole() == 1) {
            try {
                Group group = groupService.getById(groupId);
                group.setIsset(0);
                group.setWelcome("");
                groupService.updateById(group);
                return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
            } catch (Exception e) {
                return Result.createFail(TipConstant.ERROR);
            }
        } else {
            return Result.createFail(TipConstant.NOT_ALLOW);
        }
    }
}
