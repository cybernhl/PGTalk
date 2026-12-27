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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Maps;
import com.mongodb.bulk.BulkWriteResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.MongoPage;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.enums.LiveMessageType;
import org.springblade.im.live.enums.RoomType;
import org.springblade.im.live.vo.AgoraMessagePayload;
import org.springblade.im.live.vo.LiveRoomRecordVO;
import org.springblade.im.mapper.LiveRoomRecordMapper;
import org.springblade.im.model.excel.LiveMessageExcelVo;
import org.springblade.im.model.excel.LiveRoomRecordExcelVo;
import org.springblade.im.model.vo.AgoraMessageHistoryVO;
import org.springblade.im.service.ILiveClassifyService;
import org.springblade.im.service.ILiveRoomRecordService;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.service.ILiveUserService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.util.AgoraUtil;
import org.springblade.mongo.model.document.LiveMessage;
import org.springblade.mongo.model.document.LiveMessageVO;
import org.springblade.mongo.model.utils.MongodbUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 直播记录 服务实现类
 *
 * @author BladeX
 * @since 2021-01-22
 */
@Slf4j
@Service
public class LiveRoomRecordServiceImpl extends ServiceImpl<LiveRoomRecordMapper, LiveRoomRecord> implements ILiveRoomRecordService {

	@Autowired
	private ILiveRoomService liveRoomService;

	@Autowired
	private ILiveUserService liveUserService;

	@Autowired
	private ILiveClassifyService liveClassifyService;

	@Autowired
	private AgoraUtil agoraUtil;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private RetryTemplate retryTemplate;

	public static final String LIVE_MESSAGE_KEY = "LiveMessageProcessed:";

	@Override
	public IPage<LiveRoomRecordVO> selectLiveRoomRecordPage(IPage<LiveRoomRecordVO> page, Map<String, Object> liveRoomRecord) {
		Object userName = liveRoomRecord.remove("userName_like");
		Object idEqual = liveRoomRecord.remove("id_equal");
		return page.setRecords(baseMapper.selectLiveRoomRecordPage(page,
			Condition.getQueryWrapper(liveRoomRecord, LiveRoomRecord.class)
				.eq(Func.isNotEmpty(idEqual), "record.id", idEqual)
				.like(Func.isNotEmpty(userName), "user.nickName", userName)
			.lambda().orderByDesc(LiveRoomRecord::getCreateTime)));
	}

    @Override
    public LiveRoomRecord getLastLiveRoomRecord(Long liveId) {
		LiveRoom liveRoom = new LiveRoom();
		liveRoom.setUserId(liveId);
		liveRoom = liveRoomService.getOne(new QueryWrapper<>(liveRoom));

		LiveRoomRecord liveRoomRecord = new LiveRoomRecord();
		liveRoomRecord.setRoomId(liveRoom.getId());

		liveRoomRecord = getOne(new QueryWrapper<>(liveRoomRecord).last("LIMIT 1"));
		return liveRoomRecord;
    }

    @Override
	public IPage<LiveRoomRecordVO> getAgentLiveRoomRecord(IPage<LiveRoomRecordVO> page, Map<String, Object> liveRoomRecord) {
		List<Long> anchorList = liveUserService.getAgentAnchorList(AuthUtil.getUserId());
		if (anchorList.size() == 0) {
			return page;
		}
		return page.setRecords(baseMapper.selectLiveRoomRecordPage(page, Condition.getQueryWrapper(liveRoomRecord, LiveRoomRecord.class)
			.lambda()
			.in(LiveRoomRecord::getUserId, anchorList)
			.orderByDesc(LiveRoomRecord::getCreateTime)));
	}

	@Override
	public List<LiveRoomRecordExcelVo> exportAgentLiveRoomRecord(Map<String, Object> liveRoomRecord) {
		List<Long> anchorList = liveUserService.getAgentAnchorList(AuthUtil.getUserId());
		List<LiveRoomRecordExcelVo> list = new LinkedList<>();
		if (anchorList.size() > 0) {
			return exportLiveRoomRecord(liveRoomRecord, anchorList);
		}
		return list;
	}

	@Override
	public List<LiveRoomRecordExcelVo> exportLiveRoomRecord(Map<String, Object> liveRoomRecord) {
		return exportLiveRoomRecord(liveRoomRecord, new ArrayList<>());
	}

    private List<LiveRoomRecordExcelVo> exportLiveRoomRecord(Map<String, Object> liveRoomRecord, List<Long> anchorList) {
		List<LiveRoomRecordExcelVo> list = new LinkedList<>();
		Map<Long, String> liveClassifyMap = liveClassifyService.getLiveClassifyMap();
		Object userName = liveRoomRecord.remove("userName_like");
		List<LiveRoomRecordVO> liveRoomRecordVOS = baseMapper.selectLiveRoomRecord(Condition.getQueryWrapper(liveRoomRecord, LiveRoomRecord.class)
			.like(Func.isNotEmpty(userName), "user.nickName", userName)
			.lambda()
			.in(!anchorList.isEmpty() && anchorList.size() > 0, LiveRoomRecord::getUserId, anchorList)
			.orderByDesc(LiveRoomRecord::getCreateTime));
		liveRoomRecordVOS.stream().forEach(item -> {
			LiveRoomRecordExcelVo recordExcelVo = new LiveRoomRecordExcelVo();
			BeanUtil.copy(item, recordExcelVo);
			if (Func.isNotEmpty(item.getOpenMinute())) {
				recordExcelVo.setOpenMinute(item.getOpenMinute() + "分鐘");
			} else {
				recordExcelVo.setOpenMinute("0分鐘");
			}
			recordExcelVo.setLiveClassifyId(liveClassifyMap.get(item.getLiveClassifyId()));
			recordExcelVo.setRoomType(RoomType.getEnumByCode(item.getRoomType()).getDesc());
			list.add(recordExcelVo);
		});
		return list;
    }

	@Override
	public R<MongoPage> getLiveMessage(LiveMessageSearchDTO dto) {
		Long recordId = dto.getRecordId();
		Integer pageNo = dto.getPageNo();
		Integer pageSize = dto.getPageSize();
		String keyword = dto.getKeyword();
		MongoPage page = new MongoPage();
		page.setPageNo(pageNo);
		page.setPageSize(pageSize);
		Criteria criteria = Criteria.where("belongRecordId").is(recordId).and("messageType").is(LiveMessageType.Chat.getMessageType());
		if (StringUtils.isNotBlank(keyword)) {
			String regex = ".*?" + MongodbUtil.escapeExprSpecialWord(keyword) + ".*";
			criteria.and("content").regex(regex);
		}
		Query query = Query.query(criteria);
		long total = mongoTemplate.count(query, LiveMessageVO.class);
		query.with(Sort.by(Sort.Direction.ASC, "sendTime"));
		query.skip(page.getSkip()).limit(page.getPageSize());
		List<LiveMessageVO> list = mongoTemplate.find(query, LiveMessageVO.class);
		for (LiveMessageVO liveMessage : list) {
			ImUser user = PGTalkUserCache.getImUser(liveMessage.getFromId());
			if (Func.isNotEmpty(user)) {
				liveMessage.setPhone(user.getMobile());
			}
		}
		page.setList(list);
		page.setTotalCount(Func.toInt(total, 100));
		return R.data(page);
	}


	/**
	 * 拉取聲網聊天記錄
	 */
	@Override
	public void pullLiveMessage(Integer isFinish) {
		List<LiveRoomRecord> list = this.lambdaQuery().eq(LiveRoomRecord::getIsFinish, isFinish).eq(LiveRoomRecord::getIsObtainHistoryMessage, YesNoEnum.否.getCode()).list();
		try {
			CountDownLatch pullLiveMessage = new CountDownLatch(list.size());
			list.forEach(liveRoomRecord -> {
				try {
					processHistoricalMessage(liveRoomRecord.getId(), liveRoomRecord.getUserId(), liveRoomRecord.getCreateTime(), liveRoomRecord.getFinishTime(), YesNoEnum.是.getCode().equals(isFinish));
				} catch (Exception e) {
					log.error("主播：{}, 記錄：{}拉取聲網聊天記錄失敗：{}", liveRoomRecord.getUserId(), liveRoomRecord.getId(), e.getMessage());
				} finally {
					pullLiveMessage.countDown();
				}
			});
			pullLiveMessage.await();
		} catch (InterruptedException e) {
			log.error("拉取聲網聊天記錄異常：{}", e.getMessage());
		}
	}

	/**
	 * 更新已拉取標記
	 * @param recordId
	 */
	private void updateHistoricalMessageFlag(Long recordId) {
		this.lambdaUpdate().eq(LiveRoomRecord::getId, recordId).set(LiveRoomRecord::getIsObtainHistoryMessage, 1).update();
		bladeStringRedis.del(LIVE_MESSAGE_KEY + recordId);
	}

	/**
	 * 處理歷史消息
	 * @param recordId
	 * @param anchorId
	 * @param startTime
	 * @param endTime
	 */
	@RedisLock(value = "ProcessHistoricalMessageLock:", param = "#anchorId", waitTime = 5, leaseTime = 600)
	private void processHistoricalMessage(Long recordId, Long anchorId, LocalDateTime startTime, LocalDateTime endTime, boolean updateFlag) {
		if (Func.isEmpty(endTime)) {
			endTime = LocalDateTime.now();
		}
		JsonNode historyCount = agoraUtil.getMessageHistoryCount(anchorId, startTime, endTime);
		if (Func.isEmpty(historyCount)) {
			return;
		}
		log.info("直播記錄：{}，主播：{} 獲取消息數量==={}", recordId, anchorId, historyCount.toPrettyString());
		String code = historyCount.get("code").asText();
		if ("in progress".equals(code)) {
			log.debug("直播記錄：{}， 主播： {} 歷史消息正在處理中", recordId, anchorId);
			return;
		}
		int total = historyCount.get("count").asInt();
		if (total == 0) {
			log.debug("直播記錄：{}， 主播： {}, 無歷史記錄更新狀態", recordId, anchorId);
			if (updateFlag) {
				updateHistoricalMessageFlag(recordId);
			}
			return;
		}
		int count = Func.toInt(bladeStringRedis.get(LIVE_MESSAGE_KEY + recordId), 0);
		if (count > 0) {
			if (total - count == 0) {
				log.debug("直播記錄：{}， 主播： {}, 無歷史記錄更新狀態", recordId, anchorId);
				if (updateFlag) {
					updateHistoricalMessageFlag(recordId);
				}
				return;
			}
		}
		boolean processMessageHistory = processMessageHistory(recordId, anchorId, startTime, endTime, total, count);
		if (processMessageHistory) {
			if (updateFlag) {
				updateHistoricalMessageFlag(recordId);
			}
		}
	}

	private boolean processMessageHistory(Long recordId, Long anchorId, LocalDateTime startTime, LocalDateTime endTime, Integer total, Integer count) {
		log.info("開始處理歷史消息，直播記錄：{}， 主播： {}， 總消息數量： {}， 已處理消息數量： {}", recordId, anchorId, total, count);
		int limit = 100;
		int realCount = total - count;
		int runSize = (realCount / limit) + 1;
		String channel = AgoraConstant.LIVE + anchorId;
		List<Future<List<LiveMessage>>> completableFutureList = new ArrayList<>();
		for (int i = 0; i < runSize; i++) {
			int index = i;
			Future<List<LiveMessage>> future = asyncTaskExecutor.submit(() -> {
				int offset;
				if (limit > count && index == 0) {
					offset = count;
				} else {
					offset = (index * limit) + count;
				}
				String messageHistoryCertificate = agoraUtil.getMessageHistoryCertificate(channel, startTime, endTime, limit, offset);
				if (StringUtil.isNotBlank(messageHistoryCertificate)) {
					AgoraMessageHistoryVO messageHistory = retryTemplate.execute(ctx -> {
						AgoraMessageHistoryVO history = agoraUtil.getMessageHistory(messageHistoryCertificate);
						if ("in progress".equals(history.getCode())) {
							log.error("記錄：{}, 主播：{}, 第{}頁, 授權碼：{}, 獲取歷史消息失敗：{}", recordId, anchorId, index, messageHistoryCertificate, history.getCode());
							throw new ServiceException("獲取歷史消息失敗：" + history.getCode());
						}
						return history;
					});
					List<LiveMessage> list = new ArrayList<>();
					if (!messageHistory.isSuccess()) {
						log.error("記錄：{}, 主播：{}, 第{}頁, 授權碼：{}, 獲取歷史消息失敗：{}", recordId, anchorId, index, messageHistoryCertificate, messageHistory.getCode());
						return list;
					}
					List<AgoraMessageHistoryVO.Messages> messages = messageHistory.getMessages();
					for (AgoraMessageHistoryVO.Messages message : messages) {
						AgoraMessagePayload agoraMessagePayload = JSON.parseObject(message.getPayload(), AgoraMessagePayload.class);
						list.add(buildLiveMessage(recordId, anchorId, message.getMs(), agoraMessagePayload));
					}
					return list;
				}
				log.error("記錄：{}, 主播：{}, 第{}頁, 獲取歷史消息憑證失敗", recordId, anchorId, index);
				return new ArrayList<>();
			});
			completableFutureList.add(future);
		}
		List<LiveMessage> list = new ArrayList<>();
		try {
			for (Future<List<LiveMessage>> future : completableFutureList) {
				list.addAll(future.get());
			}
		} catch (InterruptedException | ExecutionException e) {
			log.error("獲取聲聊歷史消息失敗：{}", e.getMessage());
		}
		if (list.size() > 0 && list.size() >= realCount) {
			int size = 0;
			try {
				BulkOperations operations = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, LiveMessage.class);
				operations.insert(list);
				BulkWriteResult result = operations.execute();
				size = result.getInsertedCount();
			} catch (DuplicateKeyException e) {
				log.error("直播消息重複插入：{}", e.getMessage());
			}
			log.info("處理歷史消息成功，直播記錄：{}， 主播： {}， 總消息數量： {}， 已處理消息數量： {}， 插入消息數量： {}", recordId, anchorId, total, count, size);
			bladeStringRedis.incrBy(LIVE_MESSAGE_KEY + recordId, realCount);
			return true;
		}
		return false;
	}

	/**
	 * 構造消息
	 * @param recordId
	 * @param anchorId
	 * @param sendTime
	 * @param agoraMessagePayload
	 * @return
	 */
	private LiveMessage buildLiveMessage(Long recordId, Long anchorId, Long sendTime, AgoraMessagePayload agoraMessagePayload) {
		LiveMessage liveMessage = new LiveMessage();
		liveMessage.setBelongRecordId(recordId);
		liveMessage.setFromId(agoraMessagePayload.getUserId());
		liveMessage.setHeadUrl(agoraMessagePayload.getHeadUrl());
		liveMessage.setFromName(agoraMessagePayload.getUserName());
		liveMessage.setDestId(anchorId);
		liveMessage.setMessageType(agoraMessagePayload.getType());
		liveMessage.setSendTime(sendTime);
		liveMessage.setIsOfficialStar(agoraMessagePayload.getIsOfficialStar());
		liveMessage.setContent(agoraMessagePayload.getMessage());
		liveMessage.setExtra("");
		if (LiveMessageType.System.getMessageType() == agoraMessagePayload.getType()) {
			liveMessage.setContent(agoraMessagePayload.getMessage());
			liveMessage.setExtra(Func.toJson(Kv.create().set("state", agoraMessagePayload.getState())));
		}
		if (LiveMessageType.Gift.getMessageType() == agoraMessagePayload.getType()) {
			Map<String, Object> map = Maps.newHashMap();
			map.put("giftId", agoraMessagePayload.getGiftId());
			map.put("giftName", agoraMessagePayload.getGiftName());
			map.put("giftPrice", agoraMessagePayload.getGiftPrice());
			map.put("gitType", agoraMessagePayload.getGitType());
			map.put("gitUrl", agoraMessagePayload.getGitUrl());
			map.put("num", agoraMessagePayload.getNum());
			liveMessage.setExtra(Func.toJson(map));
			liveMessage.setContent(agoraMessagePayload.getGiftName());
		}
		return liveMessage;
	}

	@Override
	public List<LiveMessageExcelVo> exportLiveMessage(LiveMessageSearchDTO dto) {
		Long recordId = dto.getRecordId();
		String keyword = dto.getKeyword();
		Criteria criteria = Criteria.where("belongRecordId").is(recordId).and("messageType").is(LiveMessageType.Chat.getMessageType());
		if (StringUtils.isNotBlank(keyword)) {
			String regex = ".*?" + MongodbUtil.escapeExprSpecialWord(keyword) + ".*";
			criteria.and("content").regex(regex);
		}
		Query query = Query.query(criteria);
		query.with(Sort.by(Sort.Direction.ASC, "sendTime"));
		List<LiveMessageVO> list = mongoTemplate.find(query, LiveMessageVO.class);
		Map<Long, String> phoneTemp = Maps.newHashMap();
		LiveMessageExcelVo excelVo = null;
		List<LiveMessageExcelVo> liveMessageExcelVoList = new ArrayList<>();
		for (LiveMessageVO liveMessage : list) {
			excelVo = new LiveMessageExcelVo();
			BeanUtil.copy(liveMessage, excelVo);
			String phone = phoneTemp.getOrDefault(liveMessage.getId(), "");
			if (Func.isBlank(phone)) {
				ImUser user = PGTalkUserCache.getImUser(liveMessage.getFromId());
				if (Func.isNotEmpty(user)) {
					excelVo.setPhone(user.getMobile());
					phoneTemp.put(user.getId(), user.getMobile());
				}
			} else {
				excelVo.setPhone(phone);
			}
			liveMessageExcelVoList.add(excelVo);
		}
		return liveMessageExcelVoList;
	}

	@Override
	public Double countValidDuration(Map<String, Object> liveRoomRecord) {
		Double durationTotal = 0D;
		if (!liveRoomRecord.containsKey("userId_equal")) {
			return durationTotal;
		}
		Object userName = liveRoomRecord.remove("userName_like");
		Object idEqual = liveRoomRecord.remove("id_equal");
		List<LiveRoomRecordVO> list = baseMapper.selectLiveRoomRecord(
			Condition.getQueryWrapper(liveRoomRecord, LiveRoomRecord.class)
				.eq(Func.isNotEmpty(idEqual), "record.id", idEqual)
				.like(Func.isNotEmpty(userName), "user.nickName", userName)
				.lambda().orderByAsc(LiveRoomRecord::getId));
		Map<String, List<LiveRoomRecordVO>> timeMap = list.stream().collect(Collectors.groupingBy(item -> DateUtils.formatDate(item.getCreateTime())));
		Map<String, List<LiveRoomRecordVO>> sortedMap = timeMap.entrySet().stream().sorted(Map.Entry.comparingByKey()).collect(
			Collectors.toMap(
				Map.Entry::getKey,
				Map.Entry::getValue,
				(oldVal, newVal) -> oldVal,
				LinkedHashMap::new
			)
		);
		for (Map.Entry<String, List<LiveRoomRecordVO>> entry : sortedMap.entrySet()) {
			List<LiveRoomRecordVO> vos = entry.getValue();
			Integer minuteTotal = 0;
			Double validDuration = 0D;
			LocalDateTime lastFinishLiveTime = null;
			Iterator<LiveRoomRecordVO> iterator = vos.iterator();
			while (iterator.hasNext()) {
				LiveRoomRecordVO liveRoomRecordVO = iterator.next();
				// 第一次 循環
				if (Func.isEmpty(lastFinishLiveTime)) {
					minuteTotal += liveRoomRecordVO.getOpenMinute();
				} else {
					LocalDateTime createTime = liveRoomRecordVO.getCreateTime();
					// 若是上一場直播結束時間5分鐘內開播，則累計開播時長
					if (createTime.isBefore(lastFinishLiveTime) || createTime.equals(lastFinishLiveTime)) {
						minuteTotal += liveRoomRecordVO.getOpenMinute();
					} else {
						validDuration += calculateDuration(minuteTotal);
						minuteTotal = liveRoomRecordVO.getOpenMinute();
					}
				}
				// 最後一條記錄計算
				if (!iterator.hasNext()) {
					validDuration += calculateDuration(minuteTotal);
				} else {
					if (Func.isNotEmpty(liveRoomRecordVO.getFinishTime())) {
						lastFinishLiveTime = liveRoomRecordVO.getFinishTime().plusMinutes(5);
					}
					continue;
				}
				if (validDuration >= 2) {
					validDuration = 2D;
					durationTotal += validDuration;
					break;
				} else {
					durationTotal += validDuration;
				}
			}
		}
		return durationTotal;
	}

	public Double calculateDuration(Integer minute) {
		int minute30 = 30;
		int minute60 = 60;
		int minute90 = 90;
		int minute120 = 120;
		if (minute < minute30) {
			return 0D;
		}
		if (minute < minute60) {
			return 0.5D;
		}
		if (minute < minute90) {
			return 1D;
		}
		if (minute < minute120) {
			return 1.5D;
		}
		return 2D;
	}
}
