package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.common.utils.Result;

import java.util.List;

/**
 * <p>
 * 公告管理 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface AnnouncementService extends IService<Announcement> {

    Result announcementList(Long userId, int type, int pageNo);

    Result announcementNum(Long userId);

    Result<Announcement> detail(Long anId);

    Result announcementPopUps(Long userId);

    Result setPopupReminder(Long userId);


    /**
     * 未读公告
     *
     * @param userId
     * @return
     */
    List<Announcement> unreadAnnouncement(Long userId) ;
}
