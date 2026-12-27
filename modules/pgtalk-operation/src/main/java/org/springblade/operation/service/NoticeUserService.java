package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.NoticeUser;

/**
 * <p>
 * 公告-用户已读标记表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface NoticeUserService extends IService<NoticeUser> {

    void markRead(Long userId, Integer type);

	boolean removeReadRecord(Long userId);

	void markRead(Long userId, Long anId);
}
