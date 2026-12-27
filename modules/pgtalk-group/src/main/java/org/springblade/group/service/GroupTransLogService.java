package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.group.entity.GroupTransLog;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface GroupTransLogService extends IService<GroupTransLog> {

    List<GroupTransLog> getGroupTransLog(Long groupId, Long userId, Long destId);

    int updateGroupTransLog(int status, long userId, long destId, long groupId);
}
