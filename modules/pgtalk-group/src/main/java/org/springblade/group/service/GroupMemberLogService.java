package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.group.entity.GroupMemberLog;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface GroupMemberLogService extends IService<GroupMemberLog> {

    void createGroupMemberLog(Long userId, Long groupId, Long operatorId, Integer opeType, Integer subType);
}
