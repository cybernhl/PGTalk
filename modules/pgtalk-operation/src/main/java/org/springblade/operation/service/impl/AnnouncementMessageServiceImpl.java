package org.springblade.operation.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.cache.announcement.AnnouncementCacheManager;
import org.springblade.common.model.MongoPage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.mapper.AnnouncementMessageMapper;
import org.springblade.im.operation.entity.AnnouncementMessage;
import org.springblade.mongo.model.document.MessageObject;
import org.springblade.operation.service.AnnouncementMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-07
 */
@Service
public class AnnouncementMessageServiceImpl extends ServiceImpl<AnnouncementMessageMapper, AnnouncementMessage> implements AnnouncementMessageService {

	@Autowired
	private AnnouncementCacheManager announcementCacheManager;

    @Override
    public MongoPage getList(Long userId, int announcementType, int pageNo, int pageSize) {
		boolean isOfficial = AnnouncementType.isOfficial(announcementType);
		IPage<AnnouncementMessage> page = new Page<>(pageNo, pageSize);
        page = this.baseMapper.selectPage(page, new QueryWrapper<>(new AnnouncementMessage().setAnnouncementType(announcementType).setIsDelete(false)).orderByDesc("id"));
        List<AnnouncementMessage> list = page.getRecords();
        list.sort(Comparator.comparing(AnnouncementMessage::getId));
        List<MessageObject> messageObjects = new ArrayList<>();
        for (AnnouncementMessage announcementMessage : list) {
            MessageObject messageObject = new MessageObject();
            messageObject.setBelongUserId(userId);
            messageObject.setContent(wrapContent(announcementMessage.getContent(), announcementMessage.getAnnouncementId()));
            messageObject.setFromId(announcementMessage.getFromId());
            messageObject.setFromName(announcementMessage.getFromName());
            messageObject.setImageIconUrl(announcementMessage.getImageIconUrl());
            messageObject.setMsgId(announcementMessage.getMsgId());
            messageObject.setDestId(userId);
			if (isOfficial) {
				messageObject.setFromType(IMConstants.MSG_FROM_OFFICIAL);
 			} else {
				messageObject.setFromType(IMConstants.MSG_FROM_ANNOUNCEMENT);
			}
            messageObject.setIsDelete(0);
            messageObject.setMessageType(IMConstants.MESSAGE_TYPE_NEW_ANNOUNCEMENT);
            messageObject.setSendTime(announcementMessage.getSendTime());
            messageObject.setReceiveTime(announcementMessage.getSendTime());
            messageObjects.add(messageObject);
        }
        MongoPage mongoPage = new MongoPage();
        mongoPage.setList(messageObjects);
        mongoPage.setPageNo(pageNo);
        mongoPage.setPageSize(pageSize);
        mongoPage.setTotalCount((int) page.getTotal());

		AnnouncementMessage announcementMessage = getLastAnnouncement(announcementType);
        if (announcementMessage != null) {
			if (announcementCacheManager.getAnnouncementSubscriptionStatus(userId, announcementType)) {
				if (isOfficial) {
					announcementCacheManager.addLastMsg(userId, announcementMessage.getMsgId());
					announcementCacheManager.addLastAnnouncementMsg(userId, announcementType, announcementMessage.getMsgId());
				} else {
					announcementCacheManager.addLastAnnouncementMsg(userId, announcementType, announcementMessage.getMsgId());
				}
			}
        }
        return mongoPage;
    }

	@Override
	public AnnouncementMessage getLastAnnouncement(int announcementType) {
		return this.lambdaQuery().eq(AnnouncementMessage::getAnnouncementType, announcementType).orderByDesc(AnnouncementMessage::getId).last("LIMIT 1").one();
	}

    private String wrapContent(String content, Long announcementId) {
        JSONObject jsonObject = JSONObject.parseObject(content);
        jsonObject.put("announcementId", announcementId);
        return jsonObject.toJSONString();
    }

    public static void main(String[] args) {
        List<AnnouncementMessage> list = new ArrayList<>();
        AnnouncementMessage announcementMessage1 = new AnnouncementMessage();
        announcementMessage1.setId(2L);

        AnnouncementMessage announcementMessage2 = new AnnouncementMessage();
        announcementMessage2.setId(1L);

        AnnouncementMessage announcementMessage3 = new AnnouncementMessage();
        announcementMessage3.setId(3L);
        list.add(announcementMessage1);
        list.add(announcementMessage2);
        list.add(announcementMessage3);

        list.sort(Comparator.comparing(AnnouncementMessage::getId));
        System.out.println(list);
    }
}
