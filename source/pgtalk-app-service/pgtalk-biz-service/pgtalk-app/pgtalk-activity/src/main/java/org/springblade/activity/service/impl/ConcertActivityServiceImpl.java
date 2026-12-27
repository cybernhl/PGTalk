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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.activity.enums.ConcertType;
import org.springblade.activity.model.vo.ConcertActivityDetailVO;
import org.springblade.activity.model.vo.ConcertActivityListVO;
import org.springblade.activity.service.IConcertActivityService;
import org.springblade.activity.service.IConcertOrderService;
import org.springblade.activity.service.IConcertScheduleService;
import org.springblade.common.cache.email.EmailCacheManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.*;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.vo.UserConcertTicketInfoVO;
import org.springblade.im.live.enums.AuditStatus;
import org.springblade.im.mapper.ConcertActivityMapper;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.enums.SmsType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 演唱會活動 服务实现类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Service
public class ConcertActivityServiceImpl extends ServiceImpl<ConcertActivityMapper, ConcertActivity> implements IConcertActivityService {

	@Value("${email.username}")
	private String userName;
	@Autowired
	private JavaMailSender javaMailSender;
	@Autowired
	private EmailCacheManager emailCacheManager;
	@Autowired
	private IConcertOrderService concertOrderService;
	@Autowired
	private IConcertScheduleService concertScheduleService;

	@Override
	public ConcertActivity getConcertActivity(Long activityId, Integer status) {
		return this.lambdaQuery().eq(ConcertActivity::getId, activityId).eq(Func.isNotEmpty(status), ConcertActivity::getStatus, status).one();
	}

	@Override
	public PgPage<ConcertActivityListVO> getConcertActivityList(PageDTO pageDTO) {
		LocalDateTime now = LocalDateTime.now();
		String date = now.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
		String time = now.toLocalTime().plusMinutes(15).format(DateTimeFormatter.ofPattern("HH:mm"));
		Page<ConcertActivity> recordPage = this.page(new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize()), Wrappers.<ConcertActivity>lambdaQuery()
			.and(item -> item.eq(ConcertActivity::getType, ConcertType.校園演唱會.getCode()).eq(ConcertActivity::getStatus, IsEnable.enabled.getCode())
			.and(item1 -> item1.gt(ConcertActivity::getActivityDate, date).or(item2 -> item2.eq(ConcertActivity::getActivityDate, date).gt(ConcertActivity::getEndTime, time))))
			.or(item2 -> item2.eq(ConcertActivity::getType, ConcertType.大型演唱會.getCode()).eq(ConcertActivity::getStatus, IsEnable.enabled.getCode()))
			.orderByAsc(ConcertActivity::getSort)
			.orderByDesc(ConcertActivity::getCreateTime)
		);
		List<ConcertActivityListVO> listVOS = recordPage.getRecords()
			.parallelStream().map(item -> {
				ConcertActivityListVO concertActivityListVO = new ConcertActivityListVO();
				concertActivityListVO.setId(item.getId());
				concertActivityListVO.setName(item.getName());
				concertActivityListVO.setCover(item.getCover());
				concertActivityListVO.setType(item.getType());
				return concertActivityListVO;
			}).collect(Collectors.toList());
		IPage<ConcertActivityListVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(listVOS));
	}

	@Override
	public ConcertActivityDetailVO detail(Long userId, Long activityId) {
		ConcertActivity concertActivity = getConcertActivity(activityId, IsEnable.enabled.getCode());
		if (Func.isEmpty(concertActivity)) {
			return null;
		}
		ConcertActivityDetailVO concertActivityDetailVO = new ConcertActivityDetailVO();
		BeanUtil.copyProperties(concertActivity, concertActivityDetailVO);
		UserConcertTicketInfoVO userConcertOrderDetail = concertOrderService.getUserConcertOrderDetail(userId, activityId);
		if (Func.isEmpty(userConcertOrderDetail) || AuditStatus.ERROR.getCode() == userConcertOrderDetail.getAuditStatus() || PayStatus.CANCEL.getCode() == userConcertOrderDetail.getPayStatus() || PayStatus.ERROR.getCode() == userConcertOrderDetail.getPayStatus()) {
			concertActivityDetailVO.setPayStatus(-1);
		} else {
			if (PayStatus.SUCCESS.getCode() == userConcertOrderDetail.getPayStatus()) {
				concertActivityDetailVO.setPayStatus(userConcertOrderDetail.getPayStatus());
			}
			if (PayStatus.NO_PAY.getCode() == userConcertOrderDetail.getPayStatus()) {
				concertActivityDetailVO.setPayStatus(userConcertOrderDetail.getPayStatus());
			}
		}
		if (ConcertType.大型演唱會.getCode() == concertActivity.getType()) {
			concertActivityDetailVO.setConcertSchedules(concertScheduleService.getConcertScheduleList(userId, activityId));
		}
		return concertActivityDetailVO;
	}

	@Override
	public boolean sendEmailVerificationCode(Long activityId, String email) {
		if (!RegexUtil.match(RegexUtil.EMAIL, email)) {
			return false;
		}
		int minute = 5;
		boolean checkExpireTime = emailCacheManager.checkExpireTime(email, SmsType.演唱會.getCode(), minute);
		if (checkExpireTime) {
			return true;
		}
		ConcertActivity concertActivity = getConcertActivity(activityId, IsEnable.enabled.getCode());
		if (Func.isEmpty(concertActivity)) {
			return false;
		}
		String code = StringUtil.random(6, RandomType.INT);
		try {
			MimeMessage mimeMessage = javaMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
			helper.setFrom(userName, concertActivity.getInstitution());
			helper.setTo(email);
			helper.setSubject(concertActivity.getName());
			helper.setText(buildMailTemplate(code, concertActivity), true);
			javaMailSender.send(mimeMessage);
		} catch (MessagingException | UnsupportedEncodingException e) {
			log.error("發送演唱會驗證郵件失敗：" + e.getMessage(), e);
			return false;
		}
		emailCacheManager.addValidCode(email, SmsType.演唱會.getCode(), code, minute);
		return true;
	}

	private String buildMailTemplate(String code, ConcertActivity concertActivity) {
		return PlaceholderUtil.getDefaultResolver().resolveByMap(concertActivity.getMailTemplate(),
			Kv.create().set("title", concertActivity.getName())
				.set("address", concertActivity.getAddress())
				.set("activityDate", concertActivity.getActivityDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
				.set("beginTime", concertActivity.getBeginTime())
				.set("endTime", concertActivity.getEndTime())
				.set("code", code)
		);
	}
}
