/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.mapper.AnnouncementMessageMapper;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.entity.AnnouncementMessage;
import org.springblade.im.operation.vo.AnnouncementMessageVO;
import org.springblade.im.service.IAnnouncementMessageService;
import org.springblade.im.service.IAnnouncementService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * 服务实现类
 *
 * @author BladeX
 * @since 2021-01-07
 */
@Slf4j
@Service
public class AnnouncementMessageServiceImpl extends ServiceImpl<AnnouncementMessageMapper, AnnouncementMessage> implements IAnnouncementMessageService {

	@Autowired
	private IAnnouncementService announcementService;
	@Autowired
	private IUserService userService;
	@Autowired
	private IAnnouncementMessageService announcementMessageService;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;

	@Override
	public IPage<AnnouncementMessageVO> selectAnnouncementMessagePage(IPage<AnnouncementMessageVO> page, AnnouncementMessageVO announcementMessage) {
		return page.setRecords(baseMapper.selectAnnouncementMessagePage(page, announcementMessage));
	}

	@Override
	public List<AnnouncementMessage> selectByAnnouncementId(Long announcementId, Boolean isDelete) {
		return baseMapper.selectList(new QueryWrapper<>(new AnnouncementMessage().setAnnouncementId(announcementId).setIsDelete(isDelete)));
	}

	public long chooseUser(int type) {
		AnnouncementType announcementType = AnnouncementType.acquireByCode(type);
		switch (announcementType) {
			case 系統公告:
				return IMConstants.SYSTEM_ANNOUNCEMENT_ID;
			case 商家公告:
				return IMConstants.BUSINESS_ANNOUNCEMENT_ID;
			case PG新聞:
				return IMConstants.NEWS_ANNOUNCEMENT_ID;
			case 熱門訊息:
				return IMConstants.HOT_NEWS_ANNOUNCEMENT_ID;
			case PGTV公告:
				return IMConstants.MOVIE_ANNOUNCEMENT_ID;
			default:
				return IMConstants.OFFICIAL_ID;
		}
	}

	@Override
	public R doSendMsg(Long announcementId, boolean publishFlag, Boolean isOfficial) {
		boolean success = false;
		Announcement announcement = announcementService.getById(announcementId);
		if (publishFlag) {
			String imageInfo = getImageInfoByUrl(announcement.getCover());
			final JSONObject content = new JSONObject();
			content.put("announcementId", announcement.getId());
			content.put("title", announcement.getTitle());
			content.put("subTitle", announcement.getSubTitle());
			content.put("content", announcement.getContent());
			content.put("cover", announcement.getCover());
			content.put("type", announcement.getType());
			content.put("isUrl", announcement.getIsUrl());
			content.put("outerLink", announcement.getOuterLink());
			content.put("announcementType", announcement.getType());
			content.put("jumpType", announcement.getJumpType());
			content.put("carryToken", announcement.getCarryToken());
			if (Func.isNotBlank(imageInfo)) {
				String[] split = Func.split(imageInfo, "*");
				content.put("height", split[1]);
				content.put("width", split[0]);
			}
			int fromType;
			if (isOfficial) {
				fromType = IMConstants.MSG_FROM_OFFICIAL;
			} else {
				fromType = IMConstants.MSG_FROM_ANNOUNCEMENT;
			}
			ImUser user = userService.getById(chooseUser(announcement.getType()));
			announcement.setSendTime(new Date());
			AnnouncementMessage announcementMessage = new AnnouncementMessage()
				.setAnnouncementId(announcement.getId())
				.setAnnouncementType(announcement.getType())
				.setFromId(user.getId())
				.setFromName(user.getName())
				.setImageIconUrl(user.getHeadUrl())
				.setFromType(fromType)
				.setSendTime(announcement.getSendTime().getTime())
				.setMsgId(UUID.randomUUID().toString())
				.setIsDelete(false)
				.setContent(content.toJSONString());
			announcementMessageService.save(announcementMessage);

			stringRedisTemplate.convertAndSend(IMConstants.CHANNEL_ANNOUNCEMENT_MESSAGE, JSONObject.toJSONString(announcementMessage));
			announcement.setStatus(1);
			announcement.setPublishFlag(1);
			success = announcementService.updateById(announcement);
		} else {
			List<AnnouncementMessage> announcementMessageList = announcementMessageService.selectByAnnouncementId(announcement.getId(), false);
			for (AnnouncementMessage announcementMessage : announcementMessageList) {
				announcementMessage.setIsDelete(true);
				announcementMessageService.updateById(announcementMessage);
			}
			if (announcementMessageList.size() > 0) {
				stringRedisTemplate.convertAndSend(IMConstants.CHANNEL_ANNOUNCEMENT_MESSAGE, JSONObject.toJSONString(announcementMessageList.get(0)));
			}
			announcement.setStatus(0);
			announcement.setPublishFlag(0);
			success = announcementService.updateById(announcement);
		}
		return R.status(success);
	}

	public String getImageInfoByUrl(String urlStr){
		try{
			URL url = new URL(urlStr);
			URLConnection urlConnection = url.openConnection();
			int length = urlConnection.getContentLength();
			if(length == -1){
				log.error("image not exist");
				return "";
			}else{
				try(ImageInputStream in = ImageIO.createImageInputStream(urlConnection.getInputStream())){
					final Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
					if (readers.hasNext()) {
						ImageReader reader = readers.next();
						try {
							reader.setInput(in);
							return reader.getWidth(0) + "*" + reader.getHeight(0);
						} finally {
							reader.dispose();
						}
					}
				}
			}

		}catch (MalformedURLException e){
			log.info("url not right " + e.getMessage(), e);
		}catch (IOException e){
			log.info("IOException " + e.getMessage(), e);
		}
		return "";
	}
}
