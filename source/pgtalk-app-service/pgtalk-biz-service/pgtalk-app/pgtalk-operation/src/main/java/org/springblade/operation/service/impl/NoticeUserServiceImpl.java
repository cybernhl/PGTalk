package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.NoticeUserMapper;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.entity.AnnouncementRead;
import org.springblade.im.operation.entity.NoticeUser;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.operation.service.AnnouncementService;
import org.springblade.operation.service.IAnnouncementReadService;
import org.springblade.operation.service.NoticeUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 公告-用户已读标记表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Slf4j
@Service
public class NoticeUserServiceImpl extends ServiceImpl<NoticeUserMapper, NoticeUser> implements NoticeUserService {

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private BatchInsertTask batchInsertTask;

	@Autowired
	private IAnnouncementReadService announcementReadService;

    public NoticeUser noticeUser(Long userId, Long anId) {
        return this.lambdaQuery().eq(NoticeUser::getUserId, userId).eq(NoticeUser::getNoticeId, anId).last("Limit 1").one();
    }

    /**
     * 一键已读
     *
     * @author Tyd
     * @date 2020/4/11 9:43
     */
    @Override
    public void markRead(Long userId, Integer type) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		String registerTime = DateUtils.formatDateTime(DateUtils.minusDays(new Date(user.getCreateTime()), 3));
        List<Announcement> list = announcementService.lambdaQuery()
			.select(Announcement::getId)
			.eq(Announcement::getPublishFlag, 1)
			.eq(Announcement::getIsOfficial, 0)
			.eq(Announcement::getStatus, 1)
			.gt(Announcement::getSendTime, registerTime)
			.list();
        List<NoticeUser> noticeUserList = this.lambdaQuery().select(NoticeUser::getNoticeId).eq(NoticeUser::getUserId, userId).list();
        Set<Long> anIds = list.stream().map(Announcement::getId).collect(Collectors.toSet());
        Set<Long> reads = noticeUserList.stream().map(NoticeUser::getNoticeId).collect(Collectors.toSet());
        anIds.removeAll(reads);
        if (anIds.size() > 0) {
            try {
                batchInsertTask.batchInsert(userId, Lists.newArrayList(anIds), 500);
            } catch (InterruptedException e) {
                log.error("一键已读异常:" + e.getMessage(), e);
            }
        }
    }

	@Override
	public boolean removeReadRecord(Long userId) {
		return this.remove(Wrappers.<NoticeUser>lambdaQuery().eq(NoticeUser::getUserId, userId));
	}

    /**
     * 已读
     *
     * @author Tyd
     * @date 2020/4/11 9:43
     */
    @Override
	@RedisLock(value = "AnnouncementReadLock:", param = "#userId")
    public void markRead(Long userId, Long anId) {
		AnnouncementRead announcementReadRecord = announcementReadService.getAnnouncementReadRecord(userId);
		if (Func.isNotEmpty(announcementReadRecord)) {
			if (announcementReadRecord.getAnnouncementId() > anId) {
				return;
			}
		}
		NoticeUser noticeUser = noticeUser(userId, anId);
		if (Objects.isNull(noticeUser)) {
            noticeUser = new NoticeUser();
            noticeUser.setNoticeId(anId);
            noticeUser.setReadFlag(1);
            noticeUser.setUserId(userId);
            noticeUser.setCreateTime(LocalDateTime.now());
            noticeUser.setUpdateTime(LocalDateTime.now());
            this.save(noticeUser);
        }
    }
}
