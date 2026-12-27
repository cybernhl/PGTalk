package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.announcement.AnnouncementCacheManager;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.AnnouncementMapper;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.entity.AnnouncementRead;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.operation.service.AnnouncementService;
import org.springblade.operation.service.IAnnouncementReadService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 公告管理 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Autowired
    private AnnouncementCacheManager announcementCacheManager;

	@Autowired
	private IAnnouncementReadService announcementReadService;

    /**
     * 公告列表
     *
     * @author Tyd
     * @date 2020/4/10 20:11
     */
    @Override
    public Result announcementList(Long userId, int type, int pageNo) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		String registerTime = DateUtils.formatDateTime(DateUtils.minusDays(new Date(user.getCreateTime()), 3));
		AnnouncementRead announcementReadRecord = announcementReadService.getAnnouncementReadRecord(userId);
		if (Func.isNotEmpty(announcementReadRecord)) {
			registerTime = DateUtils.formatDateTime(announcementReadRecord.getPublishTime());
		}
		com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String, Object>> mapPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo, 5);
		List<Map<String, Object>> list = baseMapper.selectAnnouncementList(userId, registerTime, type, mapPage);
        return Result.createSuccessData(PgPage.of(mapPage.setRecords(list)));
    }

    /**
     * 公告數量
     *
     * @author Tyd
     * @date 2020/4/10 20:11
     */
    @Override
    public Result announcementNum(Long userId) {
        Map<String, Object> content = Maps.newHashMap();
		ImUser user = PGTalkUserCache.getImUser(userId);
		String registerTime = DateUtils.formatDateTime(DateUtils.minusDays(new Date(user.getCreateTime()), 3));
		AnnouncementRead announcementReadRecord = announcementReadService.getAnnouncementReadRecord(userId);
		if (Func.isNotEmpty(announcementReadRecord)) {
			registerTime = DateUtils.formatDateTime(announcementReadRecord.getPublishTime());
		}
        content.put("unreadAnnouncementNum", baseMapper.selectAnnouncementNum(userId, registerTime));
        return Result.createSuccessData(content);
    }


    /**
     * 公告詳情
     *
     * @author Tyd
     * @date 2020/4/10 20:11
     */
    @Override
    public Result<Announcement> detail(Long anId) {
        return Result.createSuccessData(baseMapper.selectById(anId));
    }

    /**
     * 首页公告弹窗
     *
     * @author Tyd
     * @date 2020/6/15 10:24
     */
    @Override
    public Result announcementPopUps(Long userId) {
        // 是否公告勿扰
        boolean isEnable = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启公告勿扰.getCode()), false);
        String announcementDoNotDisturb = announcementCacheManager.getAnnouncementDoNotDisturb(userId.toString());
        List<?> list = Lists.newLinkedList();
        if (isEnable && StringUtils.isBlank(announcementDoNotDisturb)) {
            list = baseMapper.selectAnnouncementPopUps(userId);
        }
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("popUps", isEnable);
        return Result.createSuccessData(map);
    }

    /**
     * 设置今日不提醒
     *
     * @author Tyd
     * @date 2020/6/15 10:32
     */
    @Override
    public Result setPopupReminder(Long userId) {
        announcementCacheManager.setPopupReminder(userId);
        return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
    }

    /**
     * 未读公告
     *
     * @param userId
     * @return
     */
    @Override
    public List<Announcement> unreadAnnouncement(Long userId) {
        return baseMapper.selectUnreadAnnouncement(userId, null);
    }
}
