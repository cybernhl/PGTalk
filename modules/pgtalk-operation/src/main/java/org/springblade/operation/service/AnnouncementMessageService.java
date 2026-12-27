package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.MongoPage;
import org.springblade.im.operation.entity.AnnouncementMessage;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-07
 */
public interface AnnouncementMessageService extends IService<AnnouncementMessage> {

    /**
     * 公告通知消息列表
     *
     * @param userId    登录用户
     * @param current 当前页码
     * @param size    每页条数
     */
    MongoPage getList(Long userId, int announcementType, int current, int size);

	AnnouncementMessage getLastAnnouncement(int announcementType);
}
