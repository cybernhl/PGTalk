package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.group.entity.GroupBlacklist;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author azx
 * @since 2021-02-19
 */
public interface GroupBlacklistService extends IService<GroupBlacklist> {

    /**
     * 添加黑名单
     *
     * @param groupId 群组id
     * @param userId  用户id
     */
    boolean saveBlacklist(long groupId, long userId);

    /**
     * 移除黑名单
     *
     * @param groupId 群组id
     * @param userId  用户id
     */
    boolean removeBlacklist(long groupId, long userId);

    /**
     * 获取群组黑名单
     *
     * @param userId 用户id
     */
    PgPage<Map<String,Object>> getGroupBlacklist(long userId, PageDTO pageDTO);

    GroupBlacklist getGroupBlacklist(long groupId, long userId);

	List<Long> getGroupBlackList(long groupId, List<Long> userIds);
}
