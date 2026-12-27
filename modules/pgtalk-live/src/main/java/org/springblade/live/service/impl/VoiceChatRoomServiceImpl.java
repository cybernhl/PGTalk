package org.springblade.live.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.voicechat.VoiceChatCacheManger;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.entity.VoiceChatRecord;
import org.springblade.im.live.entity.VoiceChatRoom;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.*;
import org.springblade.im.live.vo.VoiceChatUserAppVO;
import org.springblade.im.mapper.VoiceChatRoomMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.agora.enums.AgoraRealTimeMessageEventType;
import org.springblade.live.config.voice.VoiceConf;
import org.springblade.live.model.dto.VoiceTextDTO;
import org.springblade.live.model.vo.EnterVoiceRoomVO;
import org.springblade.live.model.vo.VoiceOrderInfo;
import org.springblade.live.service.*;
import org.springblade.live.utils.BigDecimalUtil;
import org.springblade.live.utils.MessageFactory;
import org.springblade.mongo.model.document.MessageObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author Tyd
 * @date 2021/03/19 14:40
 */
@Slf4j
@Service
public class VoiceChatRoomServiceImpl extends ServiceImpl<VoiceChatRoomMapper, VoiceChatRoom> implements VoiceChatRoomService {

	@Autowired
	private VoiceChatCacheManger voiceChatCacheManger;
	@Autowired
	private VoiceChatUserService voiceChatUserService;
	@Autowired
	private VoiceChatRecordService voiceChatRecordService;
	@Autowired
	private MessageFactory messageFactory;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private VoiceChatRoomService voiceChatRoomService;
	@Autowired
	private VoiceMessageService voiceMessageService;
	@Autowired
	private VoiceChatBlackService voiceChatBlackService;
	@Autowired
	private MongoTemplate mongoTemplate;
	@Autowired
	private IVoiceChatReportDataService voiceChatReportDataService;
	@Autowired
	private VoiceConf voiceConf;

	@Override
	public EnterVoiceRoomVO enterRoom(Long userId, Long voiceUserId) {
		List<ImMessage> list = new ArrayList<>();
		String newMsg = voiceChatCacheManger.getNewMsg(userId, voiceUserId);
		VoiceChatUser voiceChatUserInfo = voiceChatUserService.getByUserId(voiceUserId);
		Integer userStatus = voiceChatUserInfo.getUserStatus();
		if (voiceConf.getEnabled() == 0) {
			if (StringUtils.isBlank(newMsg)) { // 没有访问记录
				ImUser voiceUser = PGTalkUserCache.getImUser(voiceUserId);
				list = voiceMessageService.getStartMsg(voiceChatUserInfo, voiceUser, userId);
				for (ImMessage message : list) {
					// 消息存储
					producerManger.sendStoreMsgByGroup(message);
				}

			} else {
				// 1. 声聊主播更新信息
				String str = voiceChatCacheManger.getOfflineStartMsg(userId, voiceUserId);
				if (StringUtils.isNotBlank(str)) {
					JSONArray jsonArray = JSONObject.parseArray(str);
					list = jsonArray.toJavaList(ImMessage.class);
					// 2. 已读
					voiceChatCacheManger.deleteOfflineStartMsg(userId, voiceUserId);
					long now = System.currentTimeMillis();
					for (ImMessage message : list) {
						// 消息存储
						message.setSendTime(now);
						message.setReceiveTime(now);
						producerManger.sendStoreMsgByGroup(message);
						now++;
					}
				}

			}
		}
		VoiceChatRoom voiceChatRoom = getVoiceChatRoom(userId, voiceUserId);
		// 3. 增加最后一条记录
		if (list.size() > 0) {
			ImMessage message = list.get(list.size() - 1);
			voiceChatCacheManger.updateNewMsg(userId, voiceUserId, JSONObject.toJSONString(message));
			if (voiceChatRoom == null) {
				voiceChatRoom =
					new VoiceChatRoom()
						.setCreateTime(LocalDateTime.now())
						.setVoiceUserId(voiceUserId)
						.setUserId(userId);
			}
			voiceChatRoom.setUpdateTime(LocalDateTime.now());
			saveOrUpdate(voiceChatRoom);
		} else {
			if (voiceChatRoom == null) {
				voiceChatRoom = new VoiceChatRoom()
					.setCreateTime(LocalDateTime.now())
					.setVoiceUserId(voiceUserId)
					.setUserId(userId);
				voiceChatRoom.setUpdateTime(LocalDateTime.now());
				saveOrUpdate(voiceChatRoom);
			}
		}
		VoiceChatUser me = voiceChatUserService.getByUserId(userId);
		EnterVoiceRoomVO enterVoiceRoomVO = new EnterVoiceRoomVO();
		enterVoiceRoomVO.setVoiceUserId(voiceUserId);
		enterVoiceRoomVO.setUserStatus(userStatus);
		enterVoiceRoomVO.setMyStatus(me.getUserStatus());
		enterVoiceRoomVO.setList(list);
		enterVoiceRoomVO.setTopTime(voiceChatRoom.getTopTime());
		enterVoiceRoomVO.setOpenVoiceChat(voiceChatUserInfo.getOpenVoiceChat() ? 1 : 0);
		enterVoiceRoomVO.setChatStatus(voiceChatUserInfo.getChatStatus());
		boolean black = voiceChatBlackService.isBlack(userId, voiceUserId);
		enterVoiceRoomVO.setIsBlack(black ? 1 : 0);
		return enterVoiceRoomVO;
	}

	@Override
	public Map<String, Object> startAudioVideoChat(Long userId, Long voiceChatUserId, Integer chatType) {
		Map<String, Object> data = new HashMap<>();
		VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(voiceChatUserId);
		String orderNumber = "";
		VoiceOrderInfo voiceOrderInfo = null;
		Integer chatStatus = voiceChatUser.getChatStatus();
		boolean black = voiceChatBlackService.isBlack(voiceChatUserId, userId);
		if (black) {
			chatStatus = 5; // 拉黑
		} else {
			if (voiceChatUser.getUserStatus() == UserStatus.NORMAL.getStatus()) {
				if (voiceChatUser.getChatStatus() != ChatStatus.BUSY.value) {
					// 判断
					BigDecimal balance = financeClient.getBalance(userId, WalletAccountEnum.钻石账户).getData();
					if (chatType == VoiceChatType.VIDEO.value) {
						if (!voiceChatUser.getOpenVideo()) {
							chatStatus = 4;//视频关闭
						} else {
							voiceOrderInfo = getVideoAndAudioOrderInfo(voiceChatUser.getVideoPrice(), balance, 1, userId, chatType, true,
								voiceChatUser.getOpenText(), voiceChatUser.getOpenAudio(), voiceChatUser.getOpenVideo(), voiceChatUser.getChatStatus(), voiceChatUser.getOpenVoiceChat());
						}

					} else if (chatType == VoiceChatType.AUDIO.value) {
						if (!voiceChatUser.getOpenAudio()) {
							chatStatus = 3;//音频关闭
						} else {
							voiceOrderInfo = getVideoAndAudioOrderInfo(voiceChatUser.getAudioPrice(), balance, 1, userId, chatType, true,
								voiceChatUser.getOpenText(), voiceChatUser.getOpenAudio(), voiceChatUser.getOpenVideo(), voiceChatUser.getChatStatus(), voiceChatUser.getOpenVoiceChat());
						}
					}
					if (voiceOrderInfo != null && voiceOrderInfo.getStatus() != 2) {
						VoiceChatRecord record = voiceChatRecordService.createRecord(userId, voiceChatUser, chatType);
						orderNumber = record.getOrderNumber();
						voiceChatReportDataService.updateReportData(record.getVoiceUserId(), VoiceChatEventType.发起通話或視訊, BigDecimal.ZERO);
					} else {
						log.info("余额不足：{}", orderNumber);
					}
				}
			}
		}
		data.put("chatStatus", chatStatus);
		data.put("orderNumber", orderNumber);
		data.put("userStatus", voiceChatUser.getUserStatus());
		data.put("openVoiceChat", voiceChatUser.getOpenVoiceChat());
		return data;
	}

	@Override
	@GlobalTransactional
	public Map<String, Object> sendVoiceText(ImUser user, VoiceTextDTO voiceTextDTO) {

		Map<String, Object> data = new HashMap<>();
		long voiceChatUserId = voiceTextDTO.getVoiceChatUserId();
		long userId = user.getId();

		int orderStatus = 1; // 正常
		VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(voiceChatUserId);
		int userStatus = voiceChatUser.getUserStatus();

		boolean black = voiceChatBlackService.isBlack(voiceChatUserId, userId);
		if (black) {
			orderStatus = 3; // 拉黑
		} else {
			if (userStatus == UserStatus.NORMAL.getStatus()) {
				if (!voiceChatUser.getOpenText()) {
					orderStatus = 0; // 未开启文字聊天
				} else {
					BigDecimal balance = financeClient.getBalance(userId, WalletAccountEnum.钻石账户).getData();
					VoiceOrderInfo voiceOrderInfo = getTextOrderInfo(voiceChatUser.getTextPrice(), balance, 1,
						voiceChatUser.getOpenText(), voiceChatUser.getOpenAudio(), voiceChatUser.getOpenVideo(), voiceChatUser.getChatStatus(), voiceChatUser.getOpenVoiceChat());
					if (voiceOrderInfo.getStatus() == VoiceOrderInfo.Status.Normal.code) { // 收费
						// 1. 创建订单
						VoiceChatRecord record = voiceChatRecordService.createRecord(userId, voiceChatUser, VoiceChatType.TEXT.value, VoiceOrderStatus.END.value, voiceChatUser.getTextPrice());

						// 2. 流水
						saveWalletHistory(voiceChatUser.getTextPrice(), userId, voiceChatUserId, MoneyTypeEnum.声聊用户支出.getCode(), MoneyTypeEnum.声聊主播收入.getCode(), VoiceChatType.TEXT.value, record.getOrderNumber());

						// 3. 发送消息
						sendMessageToVoiceUser(user, voiceTextDTO);
						voiceChatReportDataService.updateReportData(record.getVoiceUserId(),VoiceChatEventType.文字聊天, record.getConsumptionMoney());
					} else if (voiceOrderInfo.getStatus() == VoiceOrderInfo.Status.Free.code) { //免费
						voiceChatReportDataService.updateReportData(voiceChatUserId,VoiceChatEventType.文字聊天, BigDecimal.ZERO);
						sendMessageToVoiceUser(user, voiceTextDTO);
					} else if (voiceOrderInfo.getStatus() == VoiceOrderInfo.Status.BalanceNotEnough.code) {
						orderStatus = 2;//余额不足
					}
				}
			}
		}
		data.put("orderStatus", orderStatus);
		data.put("userStatus", userStatus);
		data.put("openVoiceChat", voiceChatUser.getOpenVoiceChat());
		return data;
	}

	@Override
	@GlobalTransactional
	public boolean stopAudioVideoChat(ImUser loginUser, String orderNumber, Integer ts) {
		VoiceChatRecord record = voiceChatRecordService.getByOrderNumber(orderNumber);
		if (record == null) {
			return false;
		}
		// 订单已经结束
		if (record.getOrderStatus() == VoiceOrderStatus.END.value) {
			return false;
		}
		log.info("声聊退出频道，订单号： {}", record);
		LocalDateTime endTime = LocalDateTime.now();
		if (ts != null) {
			endTime = DateUtils.timestampToLocalDateTime(ts);
		}
		VoiceOrderInfo orderInfo = getVideoAndAudioOrderInfo(record.getPrice(), record.getFreezeMoney(), 1, record.getUserId(), record.getChatType(), true,
			true, true, true, ChatStatus.ONLINE.value, true);
		BigDecimal price = record.getPrice();
		BigDecimal consumeMoney = BigDecimal.ZERO; // 免费
		if (price.compareTo(BigDecimal.ZERO) > 0) {
			// 免费可通话秒数
			int freeMinutes = orderInfo.getFreeSeconds() / 60;
			// 收费可通话秒数
			int payMinutes = orderInfo.getSeconds() / 60;
			LocalDateTime payStartTime = record.getStartTime().plusMinutes(freeMinutes);

			// 自动挂断时间
			LocalDateTime autoEndTime;
			if (record.getFreezeMoney().compareTo(BigDecimal.ZERO) > 0) { // 用户身上有钱, 预估收费的结束时间
				autoEndTime = payStartTime.plusMinutes(payMinutes).minusSeconds(1);
			} else { // 用户身上没钱，预估免费的结束时间
				autoEndTime = payStartTime.minusSeconds(1);
			}
			if (autoEndTime.isBefore(endTime)) { // 结束时间大于自动挂断时间，设置结束时间为自动挂断时间
				endTime = autoEndTime;
			}
			int diffMinute = DateUtils.getDiffMinute(payStartTime, endTime);
			if (diffMinute > 0) {
				consumeMoney = price.multiply(new BigDecimal("" + diffMinute));
			}
		}

		log.info("更新订单记录,回调时间：{},时间：{}，记录：{}", ts, endTime, record);
		voiceChatRecordService.updateRecord(endTime, record, consumeMoney);

		// 更新会话
		updateRoom(record.getUserId(), record.getVoiceUserId(), true);

		// 更新主播状态
		VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(record.getVoiceUserId());
		voiceChatUserService.updateChatStatus(voiceChatUser, ChatStatus.ONLINE);

		// 用户如果是主播，更新在线状态
		VoiceChatUser chatUser = voiceChatUserService.getByUserId(record.getUserId());
		if (chatUser != null) {
			voiceChatUserService.updateChatStatus(chatUser, ChatStatus.ONLINE);
		}

		// 收费(免费不冻结)
		if (price.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal balance = BigDecimal.ZERO; // 余额
			BigDecimal freezeMoney = record.getFreezeMoney(); //冻结金额

			// 免费的不冻结金额
			if (freezeMoney.compareTo(consumeMoney) <= 0) {
				consumeMoney = freezeMoney;
			} else {
				balance = freezeMoney.subtract(consumeMoney);
			}
			log.info("声网退出频道，用户:{},余额， {}", record.getUserId(), balance);

			VoiceChatType voiceChatType = VoiceChatType.getByCode(record.getChatType());
			String content = voiceChatType.name + "聊天";

			R voiceChatTransaction = financeClient.voiceChatTransaction(record.getUserId(), record.getVoiceUserId(), balance, consumeMoney, content, record.getOrderNumber(), record.getChatType());
			if (!voiceChatTransaction.isSuccess()) {
				throw new ServiceException(voiceChatTransaction.getMsg());
			}
		}

		ImUser voiceUser;
		if (loginUser == null || loginUser.getId().longValue() != record.getVoiceUserId()) {
			voiceUser = PGTalkUserCache.getImUser(record.getVoiceUserId());
		} else {
			voiceUser = loginUser;
		}

		String message = voiceMessageService.getConsumeMessage(consumeMoney, DateUtils.getTime(record.getStartTime(), endTime.plusSeconds(1)),
			record.getPrice(), record.getChatType());
		ImMessage consumeMessage = messageFactory.voiceChatConsumeMessage(voiceUser, message, record.getOrderNumber(), record.getUserId());
		// 用户端消费提醒
		producerManger.sendForwardMsg(consumeMessage, record.getUserId());
		updateNewMsg(consumeMessage, record.getUserId(), record.getVoiceUserId());
		// 主播端消费提醒
		producerManger.sendForwardMsg(consumeMessage, record.getVoiceUserId());
		updateNewMsg(consumeMessage, record.getVoiceUserId(), record.getUserId());
		// 消息存储，扩散写
		producerManger.sendStoreMsgByGroup(consumeMessage);

		// 结束语
		if (StringUtils.isNotBlank(voiceChatUser.getFinishMsg())) {
			ImMessage finishMessage = messageFactory.voiceChatFinishMessage(
				voiceUser,
				record.getUserId(),
				voiceChatUser.getFinishMsg());
			producerManger.sendForwardMsg(finishMessage, record.getUserId());
			updateNewMsg(finishMessage, record.getUserId(), record.getVoiceUserId());
			// 消息存储 用户
			producerManger.sendStoreMsgByGroup(finishMessage);
		}
		if (consumeMoney.compareTo(BigDecimal.ZERO) > 0) { // 有消费
			ImUser user = PGTalkUserCache.getImUser(record.getUserId());
			// 收款通知
			producerManger.sendForwardMsg(messageFactory.voiceReceiveNotice(user.getId(), user.getNickName(), user.getHeadUrl(), record.getVoiceUserId(), consumeMoney, record.getChatType(), record.getOrderNumber()), record.getVoiceUserId());
			// 付款通知
			producerManger.sendForwardMsg(messageFactory.voicePaymentNotice(voiceUser.getId(), voiceUser.getNickName(), voiceUser.getHeadUrl(), record.getUserId(), consumeMoney, record.getChatType(), record.getOrderNumber()), record.getUserId());
		}
		return true;
	}

	@Override
	@GlobalTransactional
	public void joinAudioVideoChat(String channelName, long userId, Integer timestamp) {
		VoiceChatRecord voiceChatRecord = voiceChatRecordService.getByOrderNumber(channelName);
		if (Objects.isNull(voiceChatRecord)) {
			return;
		}
		Long voiceUserId = voiceChatRecord.getVoiceUserId();
		// 主播接听
		if (userId == voiceUserId) {
			// 更新订单状态和开始时间
			if (voiceChatRecord.getOrderStatus() == VoiceOrderStatus.INIT.value) {// 防止重复刷新开始时间

				log.info("声聊加入频道, 订单记录: {}", voiceChatRecord);

				// 冻结用户的钱
				BigDecimal balance = BigDecimal.ZERO;
				if (voiceChatRecord.getPrice().compareTo(BigDecimal.ZERO) > 0) {
					balance = financeClient.getBalance(voiceChatRecord.getUserId(), WalletAccountEnum.钻石账户).getData();
					log.info("声聊加入频道，用户：{}，余额： {}", userId, balance);
					financeClient.updateWallet(voiceChatRecord.getUserId(), balance, -1, WalletAccountEnum.钻石账户);
				}
				// 更新订单状态
				LocalDateTime now = DateUtils.timestampToLocalDateTime(timestamp);
				voiceChatRecord.setStartTime(now);
				voiceChatRecord.setOrderStatus(VoiceOrderStatus.DOING.value);
				voiceChatRecord.setFreezeMoney(balance);
				voiceChatRecordService.updateById(voiceChatRecord);

				//  更新主播状态
				VoiceChatUser user = voiceChatUserService.getByUserId(voiceUserId);
				voiceChatUserService.updateChatStatus(user, ChatStatus.BUSY);

				// 用户如果也是主播，更新用户状态
				VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(voiceChatRecord.getUserId());
				if (voiceChatUser != null) {
					voiceChatUserService.updateChatStatus(voiceChatUser, ChatStatus.BUSY);
				}
				voiceChatReportDataService.updateReportData(voiceChatRecord.getVoiceUserId(),VoiceChatEventType.接通通話或視訊,BigDecimal.ZERO);
			}
		}
	}


	@Override
	public VoiceOrderInfo getOrderInfo(Long callUserId, Long voiceUserId, Integer chatType) {
		BigDecimal price = BigDecimal.ZERO;
		BigDecimal balance = financeClient.getBalance(callUserId, WalletAccountEnum.钻石账户).getData();
		VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(voiceUserId);
		// 文字聊天
		if (chatType == VoiceChatType.TEXT.value) {
			price = voiceChatUser.getTextPrice();
			return getTextOrderInfo(price, balance, voiceChatUser.getUserStatus(), voiceChatUser.getOpenText(), voiceChatUser.getOpenAudio(), voiceChatUser.getOpenVideo(), voiceChatUser.getChatStatus(), voiceChatUser.getOpenVoiceChat());
		}
		Boolean openStatus = false;
		// 音视频聊天
		if (chatType == VoiceChatType.VIDEO.value) {
			price = voiceChatUser.getVideoPrice();
			openStatus = voiceChatUser.getOpenVideo();
		} else if (chatType == VoiceChatType.AUDIO.value) {
			price = voiceChatUser.getAudioPrice();
			openStatus = voiceChatUser.getOpenAudio();
		}
		return getVideoAndAudioOrderInfo(price, balance, voiceChatUser.getUserStatus(), callUserId, chatType, openStatus,
			voiceChatUser.getOpenText(), voiceChatUser.getOpenAudio(), voiceChatUser.getOpenVideo(), voiceChatUser.getChatStatus(), voiceChatUser.getOpenVoiceChat());
	}

	@Override
	public VoiceOrderInfo getOrderDetail(String orderNumber) {
		VoiceChatRecord record = voiceChatRecordService.getByOrderNumber(orderNumber);
		BigDecimal balance = record.getFreezeMoney();
		if (balance.compareTo(BigDecimal.ZERO) == 0 && record.getPrice().compareTo(BigDecimal.ZERO) > 0) { //钱还没冻结
			balance = financeClient.getBalance(record.getUserId(), WalletAccountEnum.钻石账户).getData();
		}
		return getVideoAndAudioOrderInfo(record.getPrice(), balance, 1, record.getUserId(), record.getChatType(), true, true, true, true, ChatStatus.ONLINE.value, true);
	}

	@Override
	public void updateRoom(Long userId, Long voiceUserId, Boolean status) {
		// 保存用户
		VoiceChatRoom voiceRoom = new VoiceChatRoom()
			.setUserId(userId)
			.setVoiceUserId(voiceUserId);
		VoiceChatRoom chatRoom = baseMapper.selectOne(new QueryWrapper<>(voiceRoom));
		if (chatRoom == null) {
			chatRoom = voiceRoom;
			chatRoom.setCreateTime(LocalDateTime.now());
		}
		chatRoom.setUpdateTime(LocalDateTime.now());
		saveOrUpdate(chatRoom);

		voiceRoom = new VoiceChatRoom()
			.setVoiceUserId(userId)
			.setUserId(voiceUserId);
		chatRoom = baseMapper.selectOne(new QueryWrapper<>(voiceRoom));
		if (chatRoom == null) {
			chatRoom = voiceRoom;
			chatRoom.setCreateTime(LocalDateTime.now());
		}
		chatRoom.setUpdateTime(LocalDateTime.now());
		saveOrUpdate(chatRoom);

	}

	@Override
	public boolean deleteRecord(Long id) throws IOException {
		VoiceChatRoom record = getById(id);
		if (record != null) {
			boolean success = removeById(record);
			if (success) {
				// 角标更新
				voiceChatCacheManger.deleteSessionCount(record.getUserId(), record.getVoiceUserId());

				// 删除聊天记录
				cleanCloudMessage(record.getUserId(), record.getVoiceUserId());

				// 删除离线消息
				voiceChatCacheManger.deleteOfflineStartMsg(record.getUserId(), record.getVoiceUserId());
				voiceChatCacheManger.deleteNewMsg(record.getUserId(), record.getVoiceUserId());

				int sessionCount = voiceChatCacheManger.getSessionCount(record.getUserId());
				ImMessage message = messageFactory.voiceMsgCountNotice(record.getUserId(), sessionCount);
				producerManger.sendForwardMsg(message, record.getUserId());


			}
		}
		return true;
	}

	/**
	 * 接待我的主播
	 */
	@Override
	public List<VoiceChatUserAppVO> getVoiceRecords(PageDTO pageDTO, Long userId) {
		// 获取会话角标
		IPage<VoiceChatUserAppVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<VoiceChatUserAppVO> list = baseMapper.selectVoiceRecord(page, userId);
		List<Long> voiceUserIdList = new ArrayList<>();
		for (VoiceChatUserAppVO vo : list) {
			voiceUserIdList.add(vo.getVoiceUserId());
		}
		// 获取红点数量
		Map<Long, Integer> sessionCountMap = voiceChatCacheManger.getSessionCount(userId, voiceUserIdList);
		// 获取会话列表，保存的是最后一条消息
		Map<Long, String> newMsgMap = voiceChatCacheManger.getNewMsgList(userId, voiceUserIdList);
		// 红点数量
		for (VoiceChatUserAppVO vo : list) {
			int destCount = sessionCountMap.getOrDefault(vo.getVoiceUserId(), 0);
			vo.setMsgCount(destCount);

			String str = newMsgMap.get(vo.getVoiceUserId());
			ImMessage message = JSONObject.parseObject(str, ImMessage.class);
			if (message != null) {
				vo.setLastMsg(getMessageText(message));
				vo.setLastTime(message.getSendTime() + "");
			}
		}
		return list;
	}

	@Override
	public List<VoiceChatRoom> getVoiceChatRoomList(Long userId) {
		return baseMapper.selectList(new QueryWrapper<>(new VoiceChatRoom().setVoiceUserId(userId)));
	}

	@Override
	public Map<String, Object> getFreeVoiceInfo(Long userId) {
		Map<String, Object> data = new HashMap<>();
		boolean hasPopRecord = voiceChatCacheManger.hasPopRecord(userId);
		int voiceFreeSeconds = 0;
		if (!hasPopRecord) { // 没有有弹框
			voiceFreeSeconds = voiceChatCacheManger.getVoiceFreeSeconds();
			if (voiceFreeSeconds > 0) { //有免费时间
				boolean hasOrderRecords = voiceChatRecordService.hasRecords(userId, VoiceChatType.AUDIO.value);
				if (!hasOrderRecords) {
					voiceChatCacheManger.updatePopRecord(userId);
				} else {
					voiceFreeSeconds = 0;
				}
			}
		}
		data.put("voiceFreeSeconds", voiceFreeSeconds);
		return data;
	}

	@Override
	public boolean setTop(Long userId, Long voiceUserId, int type) {
		VoiceChatRoom one = getOne(new QueryWrapper<>(new VoiceChatRoom().setUserId(userId).setVoiceUserId(voiceUserId)));
		if (one == null) {
			return false;
		}
		if (type == 1) {
			one.setTopTime(1L);
		} else {
			one.setTopTime(0L);
		}
		return updateById(one);

	}

	@Override
	public VoiceChatRoom getVoiceChatRoom(Long userId, Long voiceUserId) {
		VoiceChatRoom room = new VoiceChatRoom().setUserId(userId).setVoiceUserId(voiceUserId);
		return getOne(new QueryWrapper<>(room));
	}

	private void saveWalletHistory(BigDecimal amount, Long userId, Long destId, Integer fromMoneyType, Integer destMoneyType, Integer chatType, String orderNumber) {
		//保存到交易记录
		VoiceChatType voiceChatType = VoiceChatType.getByCode(chatType);
		String content = voiceChatType.name + "聊天";
		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(destId);
		transactionDTO.setAmount(amount);
		transactionDTO.setContent(content);
		transactionDTO.setRecordId(orderNumber);
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(fromMoneyType);
		transactionDTO.setFromWalletType(WalletAccountEnum.钻石账户.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(destMoneyType);
		transactionDTO.setDestWalletType(WalletAccountEnum.声聊账户.getCode());
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
	}

	private VoiceOrderInfo getVideoAndAudioOrderInfo(BigDecimal price, BigDecimal balance, Integer userStatus, Long userId, Integer chatType,
													 Boolean openStatus, Boolean openText, Boolean openAudio, Boolean openVideo, Integer chatStatus, Boolean openVoiceChat) {
		int freeSeconds = 0;
		if (chatType == VoiceChatType.AUDIO.value) {
			boolean hasAudioAndVideoRecords = voiceChatRecordService.hasRecords(userId, chatType);
			if (!hasAudioAndVideoRecords) {
				freeSeconds = voiceChatCacheManger.getVoiceFreeSeconds();
			}
		}
		int status;
		int minutes = 0;
		if (price.compareTo(BigDecimal.ZERO) > 0) {
			status = VoiceOrderInfo.Status.Normal.code;
			minutes = BigDecimalUtil.divide(balance, price).intValue();
			if (minutes < 1) {
				if (freeSeconds == 0) {
					status = VoiceOrderInfo.Status.BalanceNotEnough.code;
				}
			}
		} else {
			status = VoiceOrderInfo.Status.Free.code;
		}
		VoiceOrderInfo voiceOrderInfo = new VoiceOrderInfo();
		voiceOrderInfo.setStatus(status);
		voiceOrderInfo.setPrice(price);
		voiceOrderInfo.setSeconds(minutes * 60);
		voiceOrderInfo.setFreeSeconds(freeSeconds);
		voiceOrderInfo.setUserStatus(userStatus);
		voiceOrderInfo.setOpenStatus(openStatus ? 1 : 0);
		voiceOrderInfo.setOpenText(openText ? 1 : 0);
		voiceOrderInfo.setOpenVideo(openVideo ? 1 : 0);
		voiceOrderInfo.setOpenAudio(openAudio ? 1 : 0);
		voiceOrderInfo.setChatStatus(chatStatus);
		voiceOrderInfo.setOpenVoiceChat(openVoiceChat ? 1 : 0);
		return voiceOrderInfo;
	}

	private VoiceOrderInfo getTextOrderInfo(BigDecimal price, BigDecimal balance, Integer userStatus,
											Boolean openText, Boolean openAudio, Boolean openVideo,
											Integer chatStatus, Boolean openVoiceChat) {
		int status = VoiceOrderInfo.Status.Free.code;
		int times = 0;
		if (price.compareTo(BigDecimal.ZERO) > 0) {
			status = VoiceOrderInfo.Status.Normal.code;
			times = balance.intValue() / price.intValue();
			if (times == 0) {
				status = VoiceOrderInfo.Status.BalanceNotEnough.code; //余额不足
			}
		}
		VoiceOrderInfo voiceOrderInfo = new VoiceOrderInfo();
		voiceOrderInfo.setStatus(status);
		voiceOrderInfo.setPrice(price);
		voiceOrderInfo.setSeconds(times);
		voiceOrderInfo.setUserStatus(userStatus);
		voiceOrderInfo.setOpenStatus(openText ? 1 : 0);
		voiceOrderInfo.setOpenText(openText ? 1 : 0);
		voiceOrderInfo.setOpenVideo(openVideo ? 1 : 0);
		voiceOrderInfo.setOpenAudio(openAudio ? 1 : 0);
		voiceOrderInfo.setChatStatus(chatStatus);
		voiceOrderInfo.setOpenVoiceChat(openVoiceChat ? 1 : 0);
		return voiceOrderInfo;
	}

	private void sendMessageToVoiceUser(ImUser user, VoiceTextDTO voiceTextDTO) {

		updateRoom(user.getId(), voiceTextDTO.getVoiceChatUserId(), true);

		ImMessage message = messageFactory.voiceTextMsg(user, voiceTextDTO);
		// 消息转发
		producerManger.sendForwardMsg(message, voiceTextDTO.getVoiceChatUserId());
		// 消息存储
		producerManger.sendStoreMsgByGroup(message);
	}

	private String getMessageText(ImMessage message) {
		switch (message.getMessageType()) {
			case IMConstants.MSG_TYPE_VOICE_IMAGE:
				JSONObject jsonObject = new JSONObject();
				jsonObject.put("msgString", "[圖片]");
				return jsonObject.toJSONString();
			case IMConstants.MSG_TYPE_VOICE_VOICE:
				jsonObject = new JSONObject();
				jsonObject.put("msgString", "[語音]");
				return jsonObject.toJSONString();
			case IMConstants.VOICE_HANG_UP_THE_CALL:
				jsonObject = JSONObject.parseObject(message.getContent());
				String msgString = jsonObject.getString("msgString");
				return new JSONObject().fluentPut("msgString", msgString).toJSONString();
			default:
				return message.getContent();
		}
	}


	/**
	 * 声聊文字消息
	 *
	 * @param message 消息
	 * @param userId  用户id
	 */
	public void updateNewMsg(ImMessage message, long userId, long voiceUserId) {
		voiceChatCacheManger.updateNewMsg(userId, voiceUserId, JSONObject.toJSONString(message));//更新接收者的最后一条消息
	}

	/**
	 * 清空会话消息
	 *
	 * @param fromId
	 * @param destId
	 */
	private void cleanCloudMessage(Long fromId, Long destId) throws IOException {
		Criteria fromCriteria = Criteria.where("fromId").is(fromId).and("destId").is(destId).and("fromType").is(IMConstants.MSG_FROM_VOICE);
		Criteria destCriteria = Criteria.where("fromId").is(destId).and("destId").is(fromId).and("fromType").is(IMConstants.MSG_FROM_VOICE);
		Query query = Query.query(Criteria.where("belongUserId").is(fromId).orOperator(fromCriteria, destCriteria));
		mongoTemplate.updateMulti(query, Update.update("isDelete", 1), MessageObject.class);
	}

	@Override
	@RedisLock(value = "VoiceChat:", param = "#channelName")
	public void handlingVoiceChat(Integer eventType, Long uid, String channelName, Integer ts) {
		if (AgoraRealTimeMessageEventType.USER_JOIN_CHANNEL_WITH_COMMUNICATION_MODE.getType().equals(eventType)) {
			voiceChatRoomService.joinAudioVideoChat(channelName, uid, ts);
		} else {
			voiceChatRoomService.stopAudioVideoChat(null, channelName, ts);
		}
	}
}
