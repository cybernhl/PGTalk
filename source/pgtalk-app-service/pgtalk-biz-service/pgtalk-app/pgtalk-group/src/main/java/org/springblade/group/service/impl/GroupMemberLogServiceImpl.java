package org.springblade.group.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.group.entity.GroupMemberLog;
import org.springblade.im.mapper.GroupMemberLogMapper;
import org.springblade.group.service.GroupMemberLogService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class GroupMemberLogServiceImpl extends ServiceImpl<GroupMemberLogMapper, GroupMemberLog> implements GroupMemberLogService {

    /**
     * 创建用户群组日志
     *
     * @param userId
     * @param groupId
     * @param operatorId 操作者ID
     * @param opeType    日志类型 0 加入群组 1 退出群组
     * @param subType    子类型 ( 加入群的方式 0 邀请入群  1 群号搜索  2 扫码加群) (退出群组方式 0 主动退出 1 被踢出 2 群组解散)
     */
    @Override
    public void createGroupMemberLog(Long userId, Long groupId, Long operatorId, Integer opeType, Integer subType) {
        GroupMemberLog memberLog = new GroupMemberLog();
        memberLog.setCreateTime(System.currentTimeMillis());
        memberLog.setGroupId(groupId);
        memberLog.setOperatorId(operatorId);
        memberLog.setOpeType(opeType);
        memberLog.setSubType(subType);
        memberLog.setUserId(userId);
        save(memberLog);
    }
}
