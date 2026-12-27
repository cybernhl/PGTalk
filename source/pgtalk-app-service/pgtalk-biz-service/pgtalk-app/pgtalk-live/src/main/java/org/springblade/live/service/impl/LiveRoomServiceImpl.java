package org.springblade.live.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.NumberUtils;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.enums.ConcertType;
import org.springblade.im.activity.feign.IConcertClient;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.feed.dto.FeedAddDTO;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.LiveUserInfo;
import org.springblade.im.live.dto.LivingRoomDTO;
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.enums.*;
import org.springblade.im.mapper.LiveRoomMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.live.agora.enums.AgoraRealTimeMessageEventType;
import org.springblade.live.agora.token.RtcTokenBuilder;
import org.springblade.live.agora.token.RtmTokenBuilder;
import org.springblade.live.cache.LiveAnchorCacheManager;
import org.springblade.live.cache.LiveCacheManager;
import org.springblade.live.cache.LiveRobotCacheManager;
import org.springblade.live.cache.LiveWinAnnouncementCacheManager;
import org.springblade.live.config.agora.AgoraConfig;
import org.springblade.live.config.live.LiveConfig;
import org.springblade.live.config.live.LiveShareConfig;
import org.springblade.live.model.dto.*;
import org.springblade.live.model.vo.*;
import org.springblade.live.sender.FanoutSender;
import org.springblade.live.service.*;
import org.springblade.live.utils.MessageFactory;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
@Slf4j
@Service
public class LiveRoomServiceImpl extends ServiceImpl<LiveRoomMapper, LiveRoom> implements LiveRoomService {

	@Autowired
	private LiveCacheManager liveCacheManager;
	@Autowired
	private IAppUserClient userClient;
	@Autowired
	private LiveFansService liveFansService;
	@Autowired
	private LiveRoomRecordService liveRoomRecordService;
	@Autowired
	private LiveKickService liveKickService;
	@Autowired
	private LiveMuteService liveMuteService;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private AgoraConfig agoraConfig;
	@Autowired
	private LiveConsumptionRecordService liveConsumptionRecordService;
	@Autowired
	private MessageFactory messageFactory;
	@Autowired
	private IFeedClient feedClient;
	@Autowired
	private AgoraService agoraService;
	@Autowired
	private LiveConfig liveConfig;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private LiveRoomService liveRoomService;
	@Autowired
	private LiveShareConfig liveShareConfig;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private IConcertClient concertClient;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private ILiveRoomAdminService liveRoomAdminService;

	@Autowired
	private LiveRobotCacheManager liveRobotCacheManager;

	@Autowired
	private LiveAnchorCacheManager liveAnchorCacheManager;

	@Autowired
	private LiveWinAnnouncementCacheManager liveWinAnnouncementCacheManager;

	private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();


	@Override
	public List<Map<String, Object>> getLiveRoomList(Long userId, LivingRoomDTO livingRoomDTO) {
		IPage<Map<String, Object>> page = new Page<>(livingRoomDTO.getPageNo(), livingRoomDTO.getPageSize());
		List<Map<String, Object>> list = baseMapper.selectRoomList(page, livingRoomDTO.getLiveClassifyId(), null, userId, livingRoomDTO.getRoomStatus());
		return buildPayInfo(list, userId);
	}

	@Override
	public List<Map<String, Object>> getOpenLiveRoomList(Long userId, LivingRoomDTO livingRoomDTO) {
		List<Map<String, Object>> list = baseMapper.selectOpenRoomList(livingRoomDTO.getLiveClassifyId(), null, userId, livingRoomDTO.getRoomStatus());
		return buildPayInfo(list, userId);
	}

	@Override
	public Integer getInProgressNum(Long userId) {
		Integer count = baseMapper.selectInProgressNum(userId);
		return count == null ? 0 : count;
	}

	@Override
	public List<Map<String, Object>> getSubscribeRoomList(SubscribeLiveDTO subscribeLiveDTO, Long userId) {
		// TODO bug
		List<Map<String, Object>> list = baseMapper.selectSubscribeRoomList(userId, subscribeLiveDTO.getLiveStatus(), userId);
		return buildPayInfo(list, userId);
	}

	private List<Map<String, Object>> buildPayInfo(List<Map<String, Object>> list, Long loginUserId) {
		List<Long> userIdList = new ArrayList<>();

		// 正在直播的房间列表
		for (Map<String, Object> map : list) {
			Long userId = Long.parseLong(map.get("userId").toString());
			userIdList.add(userId);
		}

		if (userIdList.size() > 0) {
//			Map<Long, Integer> achievementValue = liveCacheManager.getAchievementValueList(userIdList);
			// 最后一条直播记录
			List<Long> liveRoomRecords = liveRoomRecordService.selectLiveRoomRecord(userIdList);
			// 找出用户的付费记录
			List<LiveConsumptionRecord> records;
			if (liveRoomRecords != null && liveRoomRecords.size() > 0) {
				records = liveConsumptionRecordService.selectByLiveRecordList(loginUserId, liveRoomRecords, ConsumptionType.ROOM_PAY.getValue());
			} else {
				records = new ArrayList<>();
			}
//            Map<String, Double> resultMap = liveCacheManager.getOnlineUser();
			for (Map<String, Object> map : list) {
				String userIdStr = map.get("userId").toString();
				long userId = Long.parseLong(userIdStr);
				// 成就值
				map.put("totalViewer", liveCacheManager.getAchievementValue(userId));
				for (LiveConsumptionRecord record : records) {
					if (record.getAnchorId() == userId) {
						map.put("isPay", 1);
						break;
					}
				}
				map.putIfAbsent("isPay", 0);
			}
		}
		return list;
	}

	@Override
	@GlobalTransactional
	public Result enterLiveRoom(Long userId, EnterRoomDTO enterRoomDTO) {
		LiveRoom liveRoom = baseMapper.selectOne(new QueryWrapper<>(new LiveRoom().setUserId(enterRoomDTO.getLiveId())));
		if (liveRoom == null) {
			log.error("主播不存在或者未通过审核，{}", enterRoomDTO);
			return Result.createFail(TipConstant.LIVE_USER_NOT_SUBMIT);
		}
		if (liveRoom.getLiveStatus() == LiveStatus.FINISHED.getStatus()) {
			log.error("直播已结束，{}", enterRoomDTO);
			Long count = 0L;
			LiveRoomRecord liveRoomRecord = liveRoomRecordService.getLastLiveRoomRecord(liveRoom, false);
			if (liveRoomRecord != null) {
				count = liveRoomRecord.getTotalViewer();
			}
			ImUser liveUser = PGTalkUserCache.getImUser(liveRoom.getUserId());
			EnterLiveRoomVo enterLiveRoomVo = new EnterLiveRoomVo();
			enterLiveRoomVo.setUserId(enterRoomDTO.getLiveId());
			enterLiveRoomVo.setViewerCount(count);
			enterLiveRoomVo.setHeadUrl(liveUser.getHeadUrl());
			enterLiveRoomVo.setNickname(liveUser.getNickName());
			enterLiveRoomVo.setSubscribe(liveFansService.getSubscribe(enterRoomDTO.getLiveId(), userId));
			enterLiveRoomVo.setBgImg(liveRoom.getBgImg());
			enterLiveRoomVo.setRoomType(liveRoom.getRoomType());
			enterLiveRoomVo.setGoodImg(liveRoom.getGoodImg());
			enterLiveRoomVo.setBuyUrl(liveRoom.getBuyUrl());
			enterLiveRoomVo.setRoomStatus(liveRoom.getRoomStatus());
			enterLiveRoomVo.setIsOfficialStar(Func.isEmpty(liveUser.getIsOfficialStar()) ? 0 : liveUser.getIsOfficialStar());
			LiveRoomRecord lastLiveRoomRecord = liveRoomRecordService.getLastLiveRoomRecord(liveRoom, true);
			if (lastLiveRoomRecord != null) {
				enterLiveRoomVo.setLastLiveTime(lastLiveRoomRecord.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")));
			} else {
				enterLiveRoomVo.setLastLiveTime("");
			}
			return Result.getResponse(2, enterLiveRoomVo);
		}
		// 查询主播状态
		if (liveKickService.isKick(userId, liveRoom.getUserId())) {
			return Result.createFail(TipConstant.LIVE_VIEWER_KICK);
		}
		if (liveRoom.getRoomType() == RoomType.password.getType()) {
			if (StringUtils.isBlank(enterRoomDTO.getRoomPwd())) {
				return Result.fail(605, TipConstant.PWD_EMPTY);
			}
//            String password = PasswordUtil.encrypt(enterRoomDTO.getRoomPwd(), liveRoom.getRoomSalt());
			if (!liveRoom.getRoomPwd().equals(enterRoomDTO.getRoomPwd())) {
				return Result.createFail(TipConstant.LIVE_PASSWORD_ERROR);
			}
		}
		if (liveRoom.getRoomType() == RoomType.pay.getType()) {
			LiveRoomRecord liveRoomRecord = liveRoomRecordService.getLastLiveRoomRecord(liveRoom, false);
			Integer payCount = liveConsumptionRecordService.statisticsUserCount(liveRoom.getUserId(), liveRoomRecord.getId(), userId, ConsumptionType.ROOM_PAY.getValue());
			if (payCount == 0) {
				if (StringUtils.isBlank(enterRoomDTO.getPayPwd())) {
					return Result.fail(606, TipConstant.PAY_PWD_EMPTY);
				}
				R validatePayPwd = userClient.validatePayPwd(userId, enterRoomDTO.getPayPwd());
				if (!validatePayPwd.isSuccess()) {
					return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
				}
				BigDecimal balance = financeClient.getBalance(userId, WalletAccountEnum.钻石账户).getData();
				if (balance.compareTo(liveRoom.getPayMoney()) < 0) {
					return Result.getResponse(3, TipConstant.PAY_ERROR);
				}
				// 保存进房间记录
				liveConsumptionRecordService.saveEnterRoomConsumptionRecord(liveRoomRecord, userId, liveRoom.getPayMoney());
				TransactionDTO transactionDTO = new TransactionDTO();
				transactionDTO.setUserId(userId);
				transactionDTO.setDestId(liveRoom.getUserId());
				transactionDTO.setAmount(liveRoom.getPayMoney());
				transactionDTO.setContent("付費房間");
				transactionDTO.setRecordId("");
				transactionDTO.setFromMoneyDirect(-1);
				transactionDTO.setFromMoneyType(MoneyTypeEnum.付费房间.getCode());
				transactionDTO.setFromWalletType(WalletAccountEnum.钻石账户.getCode());
				transactionDTO.setDestMoneyDirect(1);
				transactionDTO.setDestMoneyType(MoneyTypeEnum.付费房间收入.getCode());
				transactionDTO.setDestWalletType(WalletAccountEnum.直播钻石账户.getCode());
				R transaction = financeClient.transaction(transactionDTO);
				if (!transaction.isSuccess()) {
					throw new ServiceException(transaction.getMsg());
				}
			}
		}
		if (liveRoom.getRoomType() == RoomType.ticket.getType()) {
			R<Boolean> existConcertPaySuccessOrder = concertClient.existConcertPaySuccessOrder(userId, liveRoom.getConcertId(), liveRoom.getScheduleId());
			if (!existConcertPaySuccessOrder.isSuccess() || !existConcertPaySuccessOrder.getData()) {
				return Result.fail(607, TipConstant.NOT_BUY_TICKET_CANNOT_JOIN_LIVE_ROOM);
			}
		}
		if (liveRoom.getUserId().longValue() == userId) {
			return Result.createFail(TipConstant.ERROR);
		}
		// 觀眾總數
		liveCacheManager.addTotalOnline(liveRoom.getUserId(), userId);

		// 用戶角色 0 普通觀眾 1 小幫手
		int userRole = liveRoomAdminService.isLiveAdmin(userId, liveRoom.getUserId()) ? 1 : 0;

		// 更新成就值
		liveRoomService.updateAchievementValue(liveRoom.getUserId(), userId, 0, userRole);

		// 1. 禁言状态,2. 主播头像，3, 观众数量，4， 是否关注
		boolean isMute = liveMuteService.isMute(userId, liveRoom.getUserId());

		ImUser liveUser = PGTalkUserCache.getImUser(liveRoom.getUserId());
		EnterLiveRoomVo enterLiveRoomVo = new EnterLiveRoomVo();
		enterLiveRoomVo.setIsMute(isMute ? 1 : 0);
		enterLiveRoomVo.setHeadUrl(liveUser.getHeadUrl());
		enterLiveRoomVo.setUserId(liveUser.getId());
		enterLiveRoomVo.setNickname(liveUser.getNickName());
		enterLiveRoomVo.setRtcToken(buildRtcToken(liveRoom.getUserId(), userId, RtcTokenBuilder.Role.Role_Subscriber));
		enterLiveRoomVo.setRtmToken(buildRtmToken(liveRoom.getUserId(), userId));
		enterLiveRoomVo.setTitle(liveRoom.getTitle());
		enterLiveRoomVo.setSubscribe(liveFansService.getSubscribe(liveRoom.getUserId(), userId));
		enterLiveRoomVo.setLiveRecordId(liveRoomRecordService.getLastLiveRoomRecordId(liveRoom.getUserId()));
		enterLiveRoomVo.setBgImg(liveRoom.getBgImg());
		enterLiveRoomVo.setRoomType(liveRoom.getRoomType());
		enterLiveRoomVo.setGoodImg(liveRoom.getGoodImg());
		enterLiveRoomVo.setBuyUrl(liveRoom.getBuyUrl());
		enterLiveRoomVo.setRoomStatus(liveRoom.getRoomStatus());
		enterLiveRoomVo.setIsOfficialStar(Func.isEmpty(liveUser.getIsOfficialStar()) ? 0 : liveUser.getIsOfficialStar());
		enterLiveRoomVo.setUserRole(userRole);
		enterLiveRoomVo.setOpenLiveTime(DateUtils.formatDateTime(liveRoom.getCreateTime()));
		enterLiveRoomVo.setHelperLimit(Func.toInt(ParamCache.getValue(SysConfigEnum.直播小幫手上限.getCode()), 5));
		enterLiveRoomVo.setLiveWinAnnouncementList(getLiveWinAnnouncementList());
		return Result.createSuccessData(enterLiveRoomVo);
	}

	@Override
	public Result quickLiveRoom(Long userId, LiveRoomDTO liveRoomDTO) {
		if (Func.isEmpty(liveRoomDTO.getLiveId())) {
			return Result.createFail(TipConstant.PWD_EMPTY);
		}
		LiveRoom liveRoom = baseMapper.selectOne(new QueryWrapper<>(new LiveRoom().setUserId(liveRoomDTO.getLiveId())));
		if (liveRoom == null) {
			log.error("主播不存在或者未通过审核，{}", liveRoomDTO);
			return Result.createFail(TipConstant.LIVE_USER_NOT_SUBMIT);
		}
		if (liveRoom.getUserId().longValue() == userId) {
			liveRoom.setRoomStatus(RoomStatus.REST.getStatus());
			baseMapper.updateById(liveRoom);
			log.info("主播离开，进入休息状态：{}", liveRoomDTO);
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}

		boolean liveAdmin = liveRoomAdminService.isLiveAdmin(userId, liveRoom.getUserId());

		int userRole = liveAdmin ? 1 : 0;

		// 更新成就值
		liveRoomService.updateAchievementValue(liveRoom.getUserId(), userId, 1, userRole);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@RedisLock(value = "startLiveRoomLock:", param = "#user.id")
	@Transactional
	@Override
	public Result<StartLiveInfoVO> startLiveRoom(ImUser user, StartLiveRoomDTO startLiveRoomDTO) {
		LiveRoom liveRoom = baseMapper.selectOne(new QueryWrapper<>(new LiveRoom().setUserId(user.getId())));
		// TODO 国家化
		if (liveRoom == null) {
			log.error("还未开通直播，{}", startLiveRoomDTO);
			return Result.createFail(TipConstant.LIVE_USER_NOT_SUBMIT);
		}
		if (liveRoom.getUserStatus() == UserStatus.DISABLED.getStatus()) {
			log.error("主播禁播中，{}", startLiveRoomDTO);
			return Result.createFail(TipConstant.LIVE_USER_DISABLED);
		}
		if (startLiveRoomDTO.getRoomType() == RoomType.pay.getType()) {
			String value = ParamCache.getValue(SysConfigEnum.是否开启直播付费房间.getCode());
			boolean isEnableLivePay = false;
			if (StringUtils.isNotBlank(value)) {
				isEnableLivePay = Boolean.parseBoolean(value);
			}
			if (!isEnableLivePay) {
				return Result.createFail(TipConstant.NOT_OPEN);
			}
		}
		if (startLiveRoomDTO.getRoomType() == RoomType.ticket.getType()) {
			R<ConcertActivity> getConcertActivity = concertClient.getConcertActivity(startLiveRoomDTO.getConcertId(), IsEnable.enabled.getCode());
			if (!getConcertActivity.isSuccess()) {
				return Result.createFail(TipConstant.ACTIVITY_NOT_START);
			}
			ConcertActivity concertActivity = getConcertActivity.getData();
			if (!Objects.equals(concertActivity.getAnchorId(), user.getId())) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			if (ConcertType.大型演唱會.getCode() == concertActivity.getType()) {
				if (Func.isEmpty(startLiveRoomDTO.getScheduleId())) {
					return Result.createFail(TipConstant.PLEASE_ENTER_SCHEDULE_ID);
				}
				R<ConcertSchedule> getConcertSchedule = concertClient.getConcertSchedule(startLiveRoomDTO.getConcertId(), startLiveRoomDTO.getScheduleId());
				if (!getConcertSchedule.isSuccess()) {
					return Result.createFail(getConcertSchedule.getMsg());
				}
			}
		}
		if (liveRoom.getLiveStatus() == LiveStatus.LIVING.getStatus()) {
			log.error("已经在直播中，{}", startLiveRoomDTO);
			return Result.fail(TipConstant.ERROR);
		}
		LocalDateTime now = LocalDateTime.now();
		liveRoom.setLiveStatus(LiveStatus.LIVING.getStatus());
		liveRoom.setRoomStatus(RoomStatus.LIVING.getStatus());
		liveRoom.setRoomType(startLiveRoomDTO.getRoomType());
		liveRoom.setTitle(startLiveRoomDTO.getTitle());
		liveRoom.setBgImg(startLiveRoomDTO.getBgImg());
		liveRoom.setCoverThumbnail(startLiveRoomDTO.getCoverThumbnail());
		liveRoom.setPayMoney(startLiveRoomDTO.getPayMoney());
		liveRoom.setCreateTime(now);
		liveRoom.setLiveClassifyId(startLiveRoomDTO.getLiveClassifyId());
		liveRoom.setBuyUrl(startLiveRoomDTO.getBuyUrl());
		liveRoom.setGoodImg(startLiveRoomDTO.getGoodImg());
		liveRoom.setRoomPwd(startLiveRoomDTO.getRoomPwd());
		liveRoom.setConcertId(startLiveRoomDTO.getConcertId());
		liveRoom.setScheduleId(startLiveRoomDTO.getScheduleId());
		boolean success = updateById(liveRoom);
		if (success) {
			Long recordId = liveRoomRecordService.saveRecord(liveRoom);
			if (recordId > 0) {
				StartLiveInfoVO startLiveInfoVO = new StartLiveInfoVO()
					.setRtcToken(buildRtcToken(user.getId(), user.getId(), RtcTokenBuilder.Role.Role_Publisher))
					.setRtmToken(buildRtmToken(user.getId(), user.getId()))
					.setLiveRecordId(recordId)
					.setHelperLimit(Func.toInt(ParamCache.getValue(SysConfigEnum.直播小幫手上限.getCode()), 5))
					.setOpenLiveTime(DateUtils.formatDateTime(now));
				liveAnchorCacheManager.saveLiveAnchorRecord(user.getId(), startLiveInfoVO);
				// 发送开播通知给粉丝
				sendMessageToFans(user, liveRoom, recordId);
				// 开启鉴黄
				agoraService.startDetectYellow(user.getId().toString(), recordId);
				// 开启录屏
				agoraService.startRecording(user.getId().toString(), recordId);
				// 清除觀眾
				liveCacheManager.deleteAllViewer(liveRoom.getUserId());
				if (liveShareConfig.isEnabledShareLife()) {
					feedClient.addFeed(feedAddDTO(liveRoom, recordId));
				}
				// 更新直播成就值
				liveCacheManager.createAchievementValue(liveRoom.getUserId(), 0, 0L);
				// 初始化随机开播成就值
				liveCacheManager.createAchievementValue(liveRoom.getUserId(), 2, getInitOpenLiveValue().longValue());

				if (startLiveRoomDTO.getRoomType() == RoomType.common.getType() || startLiveRoomDTO.getRoomType() == RoomType.buy.getType()) {
					// 開啟機器人任務
					agoraService.startLiveRobotTask(liveRoom.getUserId(), recordId);
				}
				return Result.createSuccessData(startLiveInfoVO);
			}
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 获取随机开播数值
	 * @return
	 */
	private Integer getInitOpenLiveValue() {
		return RANDOM.nextInt(liveConfig.getMaxBound()) + liveConfig.getMinBound();
	}

	private FeedAddDTO feedAddDTO(LiveRoom liveRoom, long recordId) {
		String descText = liveCacheManager.getLiveLifeText("hi~我開播啦，趕快點擊圖片來圍觀吧！");
		FeedAddDTO feedAddDTO = new FeedAddDTO();
		return feedAddDTO
			.setImages(liveRoom.getBgImg())
			.setText(liveRoom.getTitle() + "\n" + descText)
			.setPriv(4)
			.setReward(false)
			.setUserId(liveRoom.getUserId())
			.setExt(new JSONObject().fluentPut("recordId", recordId).toJSONString());

	}

	/**
	 * 发送开播通知给粉丝
	 */
	private void sendMessageToFans(ImUser user, LiveRoom liveRoom, Long recordId) {
		ImMessage message = messageFactory.liveOpenRoomNotice(user, user.getId(), recordId);
		producerManger.sendForwardAndStoreMsg(message, user.getId());
	}

	@Override
	public Result stopLiveRoom(Long userId) {
		LiveRoom liveRoom = baseMapper.selectOne(new QueryWrapper<>(new LiveRoom().setUserId(userId)));
		if (Func.isEmpty(liveRoom)) {
			return Result.createSimpleSuccess(TipConstant.ERROR);
		}
		if (liveRoom.getLiveStatus() == LiveStatus.FINISHED.getStatus()) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		liveRoom.setLiveStatus(LiveStatus.FINISHED.getStatus());
		liveRoom.setRoomStatus(RoomStatus.REST.getStatus());
		liveRoom.setUpdateTime(LocalDateTime.now());
		liveRoom.setRoomType(0);
		liveRoom.setTotalViewer(0L);
		liveRoom.setPayMoney(BigDecimal.ZERO);
		liveRoom.setRoomPwd("");
		liveRoom.setRoomSalt("");
		liveRoom.setBuyUrl("");
		liveRoom.setGoodImg("");
		liveRoom.setConcertId(0L);
		liveRoom.setScheduleId(0L);
		boolean success = updateById(liveRoom);
		if (success) {
			Long achievementValue = liveCacheManager.getAchievementValue(liveRoom.getUserId());
			Long count = liveCacheManager.getTotalViewerCount(userId);
			LiveRoomRecord record = liveRoomRecordService.updateRecord(liveRoom, achievementValue, count.intValue());
			if (record != null) {
				Long recordId = record.getId();
				// 停止鉴黄
				agoraService.stopDetectYellow(userId.toString());
				// 停止录屏
				agoraService.stopRecording(userId.toString(),recordId);
				// 停止分享屏幕
				agoraService.stopShareScreen(userId.toString());

				asyncTaskExecutor.execute(() -> {
					liveCacheManager.deleteAllViewer(userId);
					liveCacheManager.deleteTotalOnline(userId);
					liveCacheManager.deleteQuitRoomViewer(userId);
					liveAnchorCacheManager.delLiveAnchorRecord(userId);
					// 刪除演員機器人緩存
					liveRobotCacheManager.deleteLiveRobotActor(userId);
					// 刪除機器人緩存
					liveRobotCacheManager.deleteLiveRobotUser(userId);
					// 結束機器人任務
					fanoutSender.sendLiveRobotStopTaskMsg(userId, recordId, false);
					feedClient.deleteFeedByExt(new JSONObject().fluentPut("recordId", record.getId()).toJSONString());
				});

				int fansCount = liveFansService.getFansCount(userId, liveRoom.getCreateTime(), LocalDateTime.now());
				Map<String, Object> data = new HashMap<>();
				data.put("newFansCount", fansCount);
				data.put("totalViewerCount", achievementValue);
				LocalDateTime now = LocalDateTime.now();
				LocalDateTime liveTime = liveRoom.getCreateTime();
				String liveUseTime = getTime(liveTime, now);
				data.put("liveUseTime", liveUseTime);
				data.put("shareLiveUrl",record.getRecordingUrl());
				data.put("liveVideoWide",agoraConfig.getLiveVideoWide());
				data.put("liveVideoHigh",agoraConfig.getLiveVideoHigh());
				return Result.createSuccessData(data);
			}
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Override
	public Result<Long> getOnlineViewerCount(LiveRoomDTO liveRoomDTO, Long userId) {
		return Result.createSuccessData(liveCacheManager.getAchievementValue(liveRoomDTO.getLiveId()));
	}

	@Override
	public List<LiveUserInfo> getOnlineViewer(ViewerDTO viewerDTO) throws ExecutionException, InterruptedException {
		Set<ZSetOperations.TypedTuple<String>> onlineViewer = liveCacheManager.getOnlineViewer(viewerDTO.getLiveId(), viewerDTO.getPageNo(), viewerDTO.getPageSize());
		if (onlineViewer.size() == 0) {
			return new ArrayList<>();
		}
		Map<String, Double> scoreMap = getOnlineViewerScoreMap(onlineViewer);
		List<String> userIdList = onlineViewer.stream().map(ZSetOperations.TypedTuple::getValue).collect(Collectors.toList());
		if (userIdList.size() == 0) {
			return new ArrayList<>();
		}
		List<ImUser> userInfoList = userClient.batchGetUserInfo(userIdList).getData();
		List<Long> liveMuteList = liveMuteService.batchGetLiveMute(userIdList, viewerDTO.getLiveId());
		return userInfoList.parallelStream().map(user -> {
			LiveUserInfo userInfo = new LiveUserInfo();
			userInfo.setUserId(user.getId());
			userInfo.setHeadUrl(user.getHeadUrl());
			userInfo.setNickname(user.getNickName());
			userInfo.setIsOfficialStar(Func.isEmpty(user.getIsOfficialStar()) ? 0 : user.getIsOfficialStar());
			userInfo.setIsMute(liveMuteList.contains(user.getId()) ? 1 : 0);
			Double score = scoreMap.get(user.getId().toString());
			if (Func.isEmpty(score) || score == 0) {
				userInfo.setContribution(0L);
				userInfo.setUserRole(0);
				userInfo.setScore(BigDecimal.ZERO);
			} else {
				List<String> list = Func.toStrList("\\.", MoneyFormatUtils.toBigDecimal(score).toPlainString());
				userInfo.setContribution(Func.toLong(NumberUtils.round(score)));
				userInfo.setUserRole(Func.toInt(list.get(1).charAt(0)));
				userInfo.setScore(MoneyFormatUtils.toBigDecimal(score));
			}
			return userInfo;
		}).sorted(Comparator.comparing(LiveUserInfo::getScore, Comparator.reverseOrder())).collect(Collectors.toList());

	}

	@Override
	public List<Map<String, Object>> getRecommendRoomList(Long userId) {
		Set<String> set = liveCacheManager.getTotalOnline(10);
		List<Map<String, Object>> list = baseMapper.selectRoomList(null, null, new ArrayList<>(set), userId, LiveStatus.LIVING.getStatus());
		return buildPayInfo(list, userId);
	}

	public static String getTime(LocalDateTime begTime, LocalDateTime endTime) {
		Duration duration = Duration.between(begTime, endTime);
		long hour = duration.getSeconds() / ChronoUnit.HOURS.getDuration().getSeconds();
		long minute = (duration.getSeconds() - ChronoUnit.HOURS.getDuration().getSeconds() * hour) / ChronoUnit.MINUTES.getDuration().getSeconds();
		long second = (duration.getSeconds() - ChronoUnit.HOURS.getDuration().getSeconds() * hour) - minute * ChronoUnit.MINUTES.getDuration().getSeconds();
		return String.format("%02d:%02d:%02d", hour, minute, second);
	}

	/**
	 * RTM授权
	 *
	 * @param userId
	 * @return
	 */
	private String buildRtmToken(long anchorId, long userId) {
		try {
			String key = RedisConstant.LIVE_RTM_TOKEN + userId;
			String userToken = bladeStringRedis.get(key);
			if (StringUtils.isNotBlank(userToken)) {
				return userToken;
			}
			RtmTokenBuilder token = new RtmTokenBuilder();
			String result = token.buildToken(agoraConfig.getAppId(), agoraConfig.getAppCertificate(), AgoraConstant.LIVE + userId, RtmTokenBuilder.Role.Rtm_User, 0);
			bladeStringRedis.setEx(key, result, TimeUnit.HOURS.toSeconds(23));
			return result;
		} catch (Exception e) {
			return "";
		}
	}

	/**
	 * RTC授权
	 *
	 * @param userId
	 * @return
	 */
	private String buildRtcToken(long anchorId, long userId, RtcTokenBuilder.Role role) {
		try {
			String key = RedisConstant.LIVE_RTC_TOKEN + anchorId + ":" + userId;
			String userToken = bladeStringRedis.get(key);
			if (StringUtils.isNotBlank(userToken)) {
				return userToken;
			}
			RtcTokenBuilder token = new RtcTokenBuilder();
			String result = token.buildTokenWithUserAccount(agoraConfig.getAppId(), agoraConfig.getAppCertificate(),
				AgoraConstant.LIVE + anchorId, String.valueOf(userId), role, 0);
			bladeStringRedis.setEx(key, result, TimeUnit.HOURS.toSeconds(23));
			return result;
		} catch (Exception e) {
			return "";
		}
	}

	@Override
	public EnterLiveRoomVo getRoomInfo(Long liveId, Long userId) {
		LiveRoom liveRoom = baseMapper.selectOne(new QueryWrapper<>(new LiveRoom().setUserId(liveId)));
		ImUser liveUser = PGTalkUserCache.getImUser(liveRoom.getUserId());
		EnterLiveRoomVo enterLiveRoomVo = new EnterLiveRoomVo();
		enterLiveRoomVo.setBgImg(liveRoom.getBgImg());
		enterLiveRoomVo.setTitle(liveRoom.getTitle());
		enterLiveRoomVo.setUserId(liveRoom.getUserId());
		enterLiveRoomVo.setNickname(liveUser.getNickName());
		enterLiveRoomVo.setHeadUrl(liveUser.getHeadUrl());
		enterLiveRoomVo.setSubscribe(liveFansService.getSubscribe(liveRoom.getUserId(), userId));
		Long count = liveCacheManager.getAchievementValue(liveId);
		enterLiveRoomVo.setViewerCount(count);
		enterLiveRoomVo.setRoomType(liveRoom.getRoomType());
		enterLiveRoomVo.setGoodImg(liveRoom.getGoodImg());
		enterLiveRoomVo.setBuyUrl(liveRoom.getBuyUrl());
		enterLiveRoomVo.setLiveStatus(liveRoom.getLiveStatus());
		enterLiveRoomVo.setRoomStatus(liveRoom.getRoomStatus());
		enterLiveRoomVo.setHelperLimit(Func.toInt(ParamCache.getValue(SysConfigEnum.直播小幫手上限.getCode()), 5));
		enterLiveRoomVo.setOpenLiveTime(DateUtils.formatDateTime(liveRoom.getCreateTime()));
		enterLiveRoomVo.setLiveWinAnnouncementList(getLiveWinAnnouncementList());
		return enterLiveRoomVo;
	}

	@Override
	public LiveRoom findByAnchorId(long anchorId) {
		return baseMapper.selectOne(new QueryWrapper<>(new LiveRoom().setUserId(anchorId)));
	}

	@Override
	public LiveRoomInfo getOneLiveRoom(Long recordId, Long userId) {
		LiveRoomRecord liveRoomRecord = liveRoomRecordService.getById(recordId);
		BigDecimal payMoney = BigDecimal.ZERO;
		int isPay = 0;
		if (liveRoomRecord.getRoomType() == RoomType.pay.getType()) {
			LiveConsumptionRecord consumptionRecord = liveConsumptionRecordService.selectLiveConsumptionRecord(userId, liveRoomRecord.getId(), ConsumptionType.ROOM_PAY.getValue());
			if (Func.isNotEmpty(consumptionRecord)) {
				isPay = 1;
			}
		}
		if (liveRoomRecord.getIsFinish() != null && !liveRoomRecord.getIsFinish()) {
			LiveRoom liveRoom = baseMapper.selectOne(new QueryWrapper<>(new LiveRoom().setUserId(liveRoomRecord.getUserId())));
			if (liveRoom != null) {
				payMoney = liveRoom.getPayMoney();
			}
		}
		return new LiveRoomInfo()
			.setHelperLimit(Func.toInt(ParamCache.getValue(SysConfigEnum.直播小幫手上限.getCode()), 5))
			.setOpenLiveTime(DateUtils.formatDateTime(liveRoomRecord.getCreateTime()))
			.setUserId(liveRoomRecord.getUserId())
			.setIsFinish(liveRoomRecord.getIsFinish() ? 1 : 0)
			.setRoomType(liveRoomRecord.getRoomType())
			.setPayMoney(payMoney)
			.setIsPay(isPay);
	}

	@Override
	public LiveRoomInfo getLiveRoomStatus(Long userId, Long anchorId) {
		LiveRoom liveRoom = findByAnchorId(anchorId);
		if (Func.isEmpty(liveRoom)) {
			return new LiveRoomInfo()
				.setUserId(anchorId)
				.setIsAnchor(false);
		}
		if (LiveStatus.FINISHED.getStatus() == liveRoom.getLiveStatus()) {
			return new LiveRoomInfo()
				.setUserId(anchorId)
				.setIsAnchor(true)
				.setIsFinish(1);
		}
		LiveRoomRecord liveRoomRecord = liveRoomRecordService.getLastLiveRoomRecord(anchorId);
		if (Func.isEmpty(liveRoomRecord)) {
			return new LiveRoomInfo()
				.setUserId(anchorId)
				.setIsAnchor(true)
				.setIsFinish(1);
		}
		int isPay = 0;
		if (liveRoomRecord.getRoomType() == RoomType.pay.getType()) {
			LiveConsumptionRecord consumptionRecord = liveConsumptionRecordService.selectLiveConsumptionRecord(userId, liveRoomRecord.getId(), ConsumptionType.ROOM_PAY.getValue());
			if (Func.isNotEmpty(consumptionRecord)) {
				isPay = 1;
			}
		}
		BigDecimal payMoney = BigDecimal.ZERO;
		if (liveRoomRecord.getIsFinish() != null && !liveRoomRecord.getIsFinish()) {
			payMoney = liveRoom.getPayMoney();
		}
		return new LiveRoomInfo()
			.setHelperLimit(Func.toInt(ParamCache.getValue(SysConfigEnum.直播小幫手上限.getCode()), 5))
			.setOpenLiveTime(DateUtils.formatDateTime(liveRoom.getCreateTime()))
			.setUserId(liveRoomRecord.getUserId())
			.setRecordId(liveRoomRecord.getId())
			.setIsAnchor(true)
			.setIsFinish(liveRoomRecord.getIsFinish() ? 1 : 0)
			.setRoomType(liveRoomRecord.getRoomType())
			.setPayMoney(payMoney)
			.setIsPay(isPay);
	}

	@Override
	public boolean updateLiveUserStatus(Long userId, String operator, Integer status) {
		return this.lambdaUpdate().eq(LiveRoom::getUserId, userId).set(LiveRoom::getOperator, operator).set(LiveRoom::getUserStatus, status).update();
	}

	@Override
	@RedisLock(value = "UpdateAchievementValueLock", param = "#liveId+'_'+#userId")
	public void updateAchievementValue(long liveId, long userId, int type, int userRole) {
		if (type == 1) {
			// 判断是否退出过房间
			boolean quit = liveCacheManager.isQuitRoom(liveId, userId);
			if (!quit) {
				liveCacheManager.updateAchievementValue(liveId, 0, -liveConfig.getQuitViewerValue());
				liveCacheManager.addQuitViewer(liveId, userId);
			}
			if (liveCacheManager.isViewer(liveId, userId)) {
				liveCacheManager.addViewer(liveId, userId, userRole, false);
			}
		} else {
			// 判断是否进入过房间
			boolean join = liveCacheManager.isEnterRoom(liveId, userId);
			if (!join) {
				liveCacheManager.updateAchievementValue(liveId, 0, liveConfig.getJoinViewerValue());
			}
			liveCacheManager.addViewer(liveId, userId, userRole, true);
		}
	}

	@Override
	@RedisLock(value = "UpdateAchievementValueLock", param = "#liveId+'_'+#userId")
	public void updateAchievementValue(long liveId, long userId, int type) {
		boolean liveAdmin = liveRoomAdminService.isLiveAdmin(userId, liveId);
		updateAchievementValue(liveId, userId, type, liveAdmin ? 1 : 0);
	}

	@Override
	@RedisLock(value = "UpdateLiveRestStatusLock:", param = "#userId")
	public void updateRestStatus(Long userId, AgoraRealTimeMessageEventType type) {
		LiveRoom liveRoom = this.lambdaQuery().eq(LiveRoom::getUserId, userId).one();
		if (liveRoom == null) {
			return;
		}
		// 如果直播間正在投屏，主播離開房間不變更狀態
		String result = bladeStringRedis.get(RedisKeyConstant.LIVE_SHARE_SCREEN + userId);
		if (Func.isNotBlank(result) && AgoraRealTimeMessageEventType.BROADCASTER_LEAVE_CHANNEL == type) {
			return;
		}
		if (type == AgoraRealTimeMessageEventType.BROADCASTER_JOIN_CHANNEL) {
			liveRoom.setRoomStatus(RoomStatus.LIVING.getStatus());
		} else if (type == AgoraRealTimeMessageEventType.BROADCASTER_LEAVE_CHANNEL) {
			liveRoom.setRoomStatus(RoomStatus.REST.getStatus());
		}
		boolean update = updateById(liveRoom);
		if (update && AgoraRealTimeMessageEventType.BROADCASTER_LEAVE_CHANNEL == type) {
			log.info("主播：{}, 離開直播間,發起直播結束監聽", userId);
			fanoutSender.sendLiveAnchorLeaveMsg(userId, 0, Func.toInt(agoraConfig.getLiveFinishMonitorTime().getSeconds()));
		}
	}


	@Override
	@RedisLock(value = "stopLiveRoom:", param = "#userId")
	public void handlingLive(Long userId) {
		liveRoomService.stopLiveRoom(userId);
	}

	@Override
	public IPage<Map<String,Object>> getLiveRoomOpenApi(LivingRoomDTO livingRoomDTO) {
		IPage<Map<String,Object>> page = new Page<>(livingRoomDTO.getPageNo(), livingRoomDTO.getPageSize());
		List<Map<String,Object>> list = baseMapper.selectLiveRoomList(page, Wrappers.<LiveRoom>query().orderByDesc("room.live_status").orderByAsc("lu.sort").orderByDesc("room.create_time").lambda()
			.eq(Func.isNotEmpty(livingRoomDTO.getLiveClassifyId()), LiveRoom::getLiveClassifyId, livingRoomDTO.getLiveClassifyId())
			.eq(Func.isNotEmpty(livingRoomDTO.getRoomStatus()), LiveRoom::getRoomStatus, livingRoomDTO.getRoomStatus())
			.eq(LiveRoom::getUserStatus, UserStatus.NORMAL.getStatus())
			.ne(LiveRoom::getBgImg, "")
		);
		return page.setRecords(list);
	}

	@Override
	public List<LiveRoom> getOpenLiveAnchorIds(List<Long> anchorIds) {
		return this.lambdaQuery().in(LiveRoom::getUserId, anchorIds)
			.eq(LiveRoom::getLiveStatus, LiveStatus.LIVING.getStatus())
			.eq(LiveRoom::getRoomStatus, RoomStatus.LIVING.getStatus())
			.eq(LiveRoom::getUserStatus, UserStatus.NORMAL.getStatus()).list();
	}

	@Override
	public List<Long> getOpenLiveAnchorIds() {
		return this.lambdaQuery()
			.eq(LiveRoom::getLiveStatus, LiveStatus.LIVING.getStatus())
			.eq(LiveRoom::getUserStatus, UserStatus.NORMAL.getStatus())
			.list().stream().map(LiveRoom::getUserId).collect(Collectors.toList());
	}

	@Override
	public LiveViewerVO getOnlineViewerList(ViewerDTO viewerDTO) throws ExecutionException, InterruptedException {
		Long liveId = viewerDTO.getLiveId();
		List<String> liveAdminList = liveRoomAdminService.getLiveAdmin(liveId);
		Set<ZSetOperations.TypedTuple<String>> onlineViewer = liveCacheManager.getOnlineViewer(liveId, viewerDTO.getPageNo(), 200);
		if (onlineViewer.size() == 0) {
			return new LiveViewerVO()
				.setHelpers(getLiveAdminList(liveAdminList));
		}
		Map<String, Double> scoreMap = getOnlineViewerScoreMap(onlineViewer);
		Set<String> onlineAudienceSet = onlineViewer.stream().map(ZSetOperations.TypedTuple::getValue).collect(Collectors.toSet());
		if (onlineAudienceSet.size() == 0) {
			return new LiveViewerVO()
				.setHelpers(getLiveAdminList(liveAdminList));
		}
		if (liveAdminList.size() > 0) {
			onlineAudienceSet.addAll(liveAdminList);
		}
		List<String> userIdList = new ArrayList<>(onlineAudienceSet);
		List<ImUser> userInfoList = userClient.batchGetUserInfo(userIdList).getData();
		List<Long> liveMuteList = liveMuteService.batchGetLiveMute(userIdList, liveId);
		List<LiveUserInfo> liveUserInfoList = userInfoList.parallelStream().map(user -> {
			LiveUserInfo userInfo = new LiveUserInfo();
			Long userId = user.getId();
			userInfo.setUserId(userId);
			userInfo.setHeadUrl(user.getHeadUrl());
			userInfo.setNickname(user.getNickName());
			userInfo.setIsOfficialStar(Func.isEmpty(user.getIsOfficialStar()) ? 0 : user.getIsOfficialStar());
			userInfo.setIsMute(liveMuteList.contains(userId) ? 1 : 0);
			Double score = scoreMap.get(userId.toString());
			if (Func.isEmpty(score)) {
				boolean isLiveAdmin = liveAdminList.contains(userId.toString());
				userInfo.setUserRole(isLiveAdmin ? 1 : 0);
				userInfo.setScore(isLiveAdmin ? new BigDecimal("0.1") : BigDecimal.ZERO);
				userInfo.setContribution(0L);
			} else {
				List<String> list = Func.toStrList("\\.", MoneyFormatUtils.toBigDecimal(score).toPlainString());
				userInfo.setContribution(Func.toLong(NumberUtils.round(score)));
				userInfo.setUserRole(Func.toInt(list.get(1).charAt(0)));
				userInfo.setScore(MoneyFormatUtils.toBigDecimal(score));
				userInfo.setOnline(score > 0 ? 1 : 0);
			}
			return userInfo;
		}).sorted(Comparator.comparing(LiveUserInfo::getScore, Comparator.reverseOrder())).collect(Collectors.toList());
		// 添加名次
		AtomicInteger rank = new AtomicInteger(1);
		liveUserInfoList.stream().limit(3).filter(liveUserInfo -> liveUserInfo.getContribution() > 0).forEach(liveUserInfo -> {
			liveUserInfo.setRank(rank.getAndIncrement());
		});
		// 分組
		Map<Integer, List<LiveUserInfo>> result = liveUserInfoList.parallelStream()
			.sorted(Comparator.comparing(LiveUserInfo::getScore, Comparator.reverseOrder()))
			.collect(Collectors.groupingBy(LiveUserInfo::getUserRole));
		LiveViewerVO liveViewerVO = new LiveViewerVO();
		List<LiveUserInfo> viewers = result.get(0);
		liveViewerVO.setViewers(Func.isEmpty(viewers) ? Lists.newArrayList() : viewers.stream().limit(100).collect(Collectors.toList()));
		liveViewerVO.setHelpers(result.get(1));
		liveViewerVO.setViewerTotal(liveCacheManager.getTotalOnlineViewerCount(liveId));
		return liveViewerVO;
	}

	private List<LiveUserInfo> getLiveAdminList(List<String> liveAdminList) throws ExecutionException, InterruptedException {
		if (liveAdminList.size() > 0) {
			BigDecimal score = new BigDecimal("0.1");
			List<ImUser> userInfoList = userClient.batchGetUserInfo(liveAdminList).getData();
			return userInfoList.parallelStream().map(user -> {
				LiveUserInfo userInfo = new LiveUserInfo();
				Long userId = user.getId();
				userInfo.setUserId(userId);
				userInfo.setHeadUrl(user.getHeadUrl());
				userInfo.setNickname(user.getNickName());
				userInfo.setIsOfficialStar(Func.isEmpty(user.getIsOfficialStar()) ? 0 : user.getIsOfficialStar());
				userInfo.setUserRole(1);
				userInfo.setScore(score);
				userInfo.setContribution(0L);
				return userInfo;
			}).collect(Collectors.toList());
		}
		return new ArrayList<>();
	}

	/**
	 * 獲取在線觀眾分數map
	 * @param onlineViewer
	 * @return
	 */
	private Map<String, Double> getOnlineViewerScoreMap(Set<ZSetOperations.TypedTuple<String>> onlineViewer) {
		return onlineViewer.stream()
			.filter(item -> Func.isNotBlank(item.getValue()) && !AgoraConstant.isSkip(item.getValue()))
			.collect(Collectors.toMap(ZSetOperations.TypedTuple::getValue, ZSetOperations.TypedTuple::getScore));
	}

	@Override
	public LiveViewerVO getAllOnlineViewerList(ViewerDTO viewerDTO) throws ExecutionException, InterruptedException {
		LiveViewerVO liveViewerVO = new LiveViewerVO();
		List<LiveUserInfo> onlineViewer = getOnlineViewer(viewerDTO);
		liveViewerVO.setViewers(onlineViewer);
		liveViewerVO.setViewerTotal(liveCacheManager.getTotalOnlineViewerCount(viewerDTO.getLiveId()));
		return liveViewerVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result<Boolean> updateRoomInfo(Long userId, StartLiveRoomDTO startLiveRoomDTO) {
		LiveRoom liveRoom = this.lambdaQuery().eq(LiveRoom::getUserId, userId).one();
		if (liveRoom == null) {
			log.error("还未开通直播，{}", startLiveRoomDTO);
			return Result.createFail(TipConstant.LIVE_USER_NOT_SUBMIT);
		}
		liveRoom.setTitle(startLiveRoomDTO.getTitle());
		liveRoom.setUpdateTime(LocalDateTime.now());
		boolean success = updateById(liveRoom);
		if (success) {
			LiveRoomRecord lastLiveRoomRecord = liveRoomRecordService.getLastLiveRoomRecord(liveRoom, false);
			if (Func.isNotEmpty(lastLiveRoomRecord)) {
				lastLiveRoomRecord.setTitle(liveRoom.getTitle());
				liveRoomRecordService.updateById(lastLiveRoomRecord);
			}
		}
		return Result.data(success);
	}

	@Override
	public List<LiveUserInfo> liveTopThreeLeaderboard(Long liveId) {
		Set<ZSetOperations.TypedTuple<String>> onlineViewer = liveCacheManager.getOnlineViewer(liveId, 0, 3);
		if (onlineViewer.size() == 0) {
			return new ArrayList<>();
		}
		return onlineViewer.stream().map(tuple -> {
			Long userId = Func.toLong(tuple.getValue());
			ImUser user = PGTalkUserCache.getImUser(userId);
			LiveUserInfo userInfo = new LiveUserInfo();
			userInfo.setUserId(user.getId());
			userInfo.setHeadUrl(user.getHeadUrl());
			userInfo.setNickname(user.getNickName());
			userInfo.setIsOfficialStar(Func.isEmpty(user.getIsOfficialStar()) ? 0 : user.getIsOfficialStar());
			Double score = tuple.getScore();
			if (Func.isEmpty(score) || score == 0) {
				userInfo.setContribution(0L);
			} else {
				userInfo.setContribution(Func.toLong(NumberUtils.round(score)));
				userInfo.setScore(MoneyFormatUtils.toBigDecimal(score));
			}
			return userInfo;
		}).collect(Collectors.toList());
	}

	public List<LiveWinAnnouncementMsgVO> getLiveWinAnnouncementList() {
		int expirationTime = Func.toInt(ParamCache.getValue(SysConfigEnum.直播間公告消息過期時間.getCode()), 2);
		LocalDateTime now = LocalDateTime.now();
		List<String> liveWinAnnouncementList = liveWinAnnouncementCacheManager.getLiveWinAnnouncementList();
		List<LiveWinAnnouncementMsgVO> list = new ArrayList<>();
		for (String msg : liveWinAnnouncementList) {
			LiveWinAnnouncementMsgVO liveWinAnnouncementMsgVO = JSON.parseObject(msg, LiveWinAnnouncementMsgVO.class);
			LocalDateTime expiredTime = liveWinAnnouncementMsgVO.getWinTime().plusMinutes(expirationTime);
			long showSeconds = ChronoUnit.SECONDS.between(now, expiredTime);
			if (showSeconds <= 0) {
				liveWinAnnouncementCacheManager.delLiveWinAnnouncementMsg(msg);
				continue;
			}
			liveWinAnnouncementMsgVO.setShowSeconds(showSeconds);
			list.add(liveWinAnnouncementMsgVO);
		}
		return list;
	}

	public static void main(String[] args) {
		LocalDateTime now = LocalDateTime.now();
		System.out.println(ChronoUnit.SECONDS.between(now, now));

	}
}
