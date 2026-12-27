package org.springblade.live.consumer;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.ehcache.impl.internal.concurrent.ConcurrentHashMap;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.AbstractBizConsumer;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.live.entity.LiveRobotTalkTemplate;
import org.springblade.im.live.entity.LiveRobotTalkTemplateContent;
import org.springblade.im.live.entity.LiveRobotTask;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.enums.RobotMessageType;
import org.springblade.im.user.dto.RandomUserDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.live.cache.LiveRobotCacheManager;
import org.springblade.live.model.LiveRobotMessage;
import org.springblade.live.model.LiveRobotTaskMessage;
import org.springblade.live.model.LiveRobotTaskRule;
import org.springblade.live.sender.FanoutSender;
import org.springblade.live.service.*;
import org.springblade.system.cache.ParamCache;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * 監控直播結束消費者
 * @author Tyd
 * @date 2021/12/13 16:24
 */
@Slf4j
@Component
@RabbitListener(bindings = {@QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_LIVE_ROBOT_TASKS),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_LIVE_ROBOT_TASKS,type = "x-delayed-message",arguments = {@Argument(name="x-delayed-type",value = "direct")}),
	key = {RabbitConstant.ROUTING_KEY_LIVE_ROBOT_TASKS})},
	concurrency = "2-5"
)
public class LiveRobotTaskConsumer extends AbstractBizConsumer<LiveRobotTaskMessage> {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private RabbitAdmin rabbitAdmin;
	@Autowired
	private CustomizeDynamicConsumerContainer consumerContainer;
	@Autowired
	private LiveRobotMessageMessageListener liveRobotMessageMessageListener;
	@Autowired
	private ConnectionFactory connectionFactory;
	@Autowired
	private ILiveRobotTalkTemplateService liveRobotTalkTemplateService;
	@Autowired
	private ILiveRobotTalkTemplateContentService liveRobotTalkTemplateContentService;
	@Autowired
	private LiveRoomRecordService liveRoomRecordService;

	@Autowired
	private LiveRobotCacheManager liveRobotCacheManager;

	@Autowired
	private LiveKickService liveKickService;

	@Autowired
	private LiveMuteService liveMuteService;

	@Autowired
	private LiveRoomService liveRoomService;

	private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();

	/**
	 * 分批限制
	 */
	public static final int GROUP_LIMIT = 500;

	@Override
	public boolean execute(LiveRobotTaskMessage liveRobotTaskMessage) {
		Long anchorId = liveRobotTaskMessage.getAnchorId();
		Long recordId = liveRobotTaskMessage.getRecordId();
		Long lastLiveRoomRecord = Optional.ofNullable(liveRoomRecordService.getLastLiveRoomRecord(anchorId)).map(LiveRoomRecord::getId).orElse(0L);
		log.info("主播：{}, 任務記錄：{}收到生成機器人任務", anchorId, recordId);
		if (!lastLiveRoomRecord.equals(recordId)) {
			log.error("主播：{}, 任務記錄：{}, 當前記錄：{}, 直播場次不匹配不執行任務", anchorId, recordId, lastLiveRoomRecord);
			return true;
		}
		LiveRobotTask liveRobotTask = liveRobotTaskMessage.getLiveRobotTask();
		String taskRule = liveRobotTask.getTaskRule();
		List<LiveRobotTaskRule> rules = JSON.parseArray(taskRule, LiveRobotTaskRule.class);
		if (rules.size() == 0) {
			log.error("主播：{},未設置機器人規則", anchorId);
			return true;
		}
		StopWatch stopWatch = new StopWatch(String.format("主播：%s, 生成機器人任務", anchorId));

		stopWatch.start("獲取隨機機器人用戶");

		List<Long> filterUser = filterUser(anchorId);
		String value = ParamCache.getValue(SysConfigEnum.直播機器人用戶.getCode());
		Long[] interval = Func.toLongArray(StringPool.DASH,value);
		R<List<ImUser>> randomUserList = appUserClient.getRandomUserList(new RandomUserDTO()
			.setMinUserId(interval[0])
			.setMaxUserId(interval[1])
			.setLimit(liveRobotTask.getRobotNum())
			.setFilterUserIds(filterUser)
		);
		if (!randomUserList.isSuccess()) {
			log.error("主播：{},獲取隨機機器人失敗===={}", anchorId, randomUserList.getMsg());
			return true;
		}
		stopWatch.stop();


		Integer roleNum = 0;
		Long templateId = 0L;

		// 獲取對話模板
		stopWatch.start("獲取對話模板");
		Optional<LiveRobotTaskRule> liveRobotTaskChatRule = rules.stream().filter(item -> RobotMessageType.Chat.getMessageType() == item.getMessageType()).findFirst();
		if (liveRobotTaskChatRule.isPresent()) {
			LiveRobotTaskRule liveRobotTaskRule = liveRobotTaskChatRule.get();
			LiveRobotTalkTemplate liveRobotTalkTemplate = liveRobotTalkTemplateService.getLiveRobotTalkTemplate(Func.toLong(liveRobotTaskRule.getContent()));
			if (Func.isNotEmpty(liveRobotTalkTemplate)) {
				roleNum = liveRobotTalkTemplate.getRoleNum();
				templateId = liveRobotTalkTemplate.getId();
			}
		}
		stopWatch.stop();

		// 隨機用戶
		List<ImUser> userList = randomUserList.getData();
		if (userList.size() == 0) {
			log.error("主播：{},已無可用機器人", anchorId);
			return true;
		}

		// 隨機角色扮演用戶
		stopWatch.start("獲取隨機角色扮演用戶");
		List<ImUser> talkUserList = randomUser(anchorId, userList, roleNum);
		stopWatch.stop();

		// 分組
		stopWatch.start("用戶分組");
		List<List<ImUser>> list = Lists.partition(userList, GROUP_LIMIT);
		stopWatch.stop();

		// 創建隊列
		stopWatch.start("創建隊列");
		String queueKey = RabbitConstant.QUEUE_LIVE_ROBOT_MESSAGE  + recordId;
		String routingKey = RabbitConstant.ROUTING_KEY_LIVE_ROBOT_MESSAGE  + recordId;
		String exchangeKey = RabbitConstant.EXCHANGE_LIVE_ROBOT_MESSAGE + recordId;
		createQueue(queueKey, routingKey, exchangeKey);
		stopWatch.stop();

		// 分組數量
		int groupSize = list.size();

		// 角色數量
		int talkUserSize = talkUserList.size();

		// 執行機器人對話模板
		boolean executeBotTalkTemplate = talkUserSize > 0 && roleNum > 0 && talkUserSize >= roleNum;

		int count = executeBotTalkTemplate ? groupSize + 1 : groupSize;

		CountDownLatch countDownLatch = new CountDownLatch(count);

		stopWatch.start("生成機器人任務");

		// 對話用戶ID
		List<Long> userIds;
		// 處理對話
		if (executeBotTalkTemplate) {
			Long finalTemplateId = templateId;
			userIds = talkUserList.stream().map(ImUser::getId).collect(Collectors.toList());
			List<LiveRobotTaskRule> finalRules = rules.stream().sorted(Comparator.comparing(LiveRobotTaskRule::getMessageType)).collect(Collectors.toList());
			asyncTaskExecutor.execute(() -> {
				log.info("主播：{}, 任務記錄：{}生成機器人劇情任務開始", anchorId, recordId);
				try {
					constructBotTalkTemplate(anchorId, recordId, finalTemplateId, talkUserList, finalRules);
				} catch (Exception e) {
					log.error("主播：{},直播機器人生成對話失敗：{}", anchorId, e.getMessage(), e);
				} finally {
					countDownLatch.countDown();
				}
				log.info("主播：{}, 任務記錄：{}生成機器人劇情任務結束", anchorId, recordId);
			});
		} else {
			log.info("主播：{},直播機器人角色扮演人數不足,需要人數：{},實際人數：{}", anchorId, roleNum, talkUserList.size());
			userIds = new ArrayList<>();
		}

		// 任務規則排序
		List<LiveRobotTaskRule> finalRules = rules.stream().filter(item -> RobotMessageType.Chat.getMessageType() != item.getMessageType()).sorted(Comparator.comparing(LiveRobotTaskRule::getMessageType)).collect(Collectors.toList());

		// 處理機器人任務
		List<Long> finalUserIds = userIds;
		log.info("主播：{}, 任務記錄：{}生成機器人模擬真人進出任務開始", anchorId, recordId);
		for (List<ImUser> users : list) {
			asyncTaskExecutor.execute(() -> {
				try {
					users.parallelStream().filter(item -> !finalUserIds.contains(item.getId())).forEach(user -> constructBotMessages(anchorId, recordId, user, finalRules));
				} catch (Exception e) {
					log.error("主播：{},直播機器人生成模擬真人進出任務失敗：{}", anchorId, e.getMessage(), e);
				} finally {
					countDownLatch.countDown();
				}
			});
		}
		log.info("主播：{}, 任務記錄：{}生成機器人模擬真人進出任務結束", anchorId, recordId);
		stopWatch.stop();

		try {
			boolean await = countDownLatch.await(5, TimeUnit.SECONDS);
			if (!await) {
				log.error("主播：{}, 任務記錄：{}, 生成機器人任務超時", anchorId, recordId);
				return false;
			}
		} catch (InterruptedException e) {
			return false;
		}

		// 存儲執行任務直播機器人
		stopWatch.start("存儲執行任務直播機器人");
		log.info("主播：{},當前執行任務機器人數量：{}", anchorId, userList.size());
		liveRobotCacheManager.saveLiveRobotUser(anchorId, userList.stream().map(item -> item.getId() + "").toArray(String[]::new));
		stopWatch.stop();

		log.info(stopWatch.prettyPrint());
		log.info("{} ：{}", stopWatch.getId(), stopWatch.getTotalTimeMillis());
		return true;
	}

	public void createQueue(String queueKey, String routingKey, String exchangeKey) {
		if (!consumerContainer.customizeDynamicConsumerContainer.containsKey(queueKey)) {
			org.springframework.amqp.core.Queue queue = QueueBuilder.nonDurable(queueKey)
				.withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
				.build();
			org.springframework.amqp.core.Exchange exchange = new ExchangeBuilder(exchangeKey, "x-delayed-message")
				.durable(false)
				.withArgument("x-delayed-type", "direct")
				.build();
			rabbitAdmin.declareQueue(queue);
			rabbitAdmin.declareExchange(exchange);
			rabbitAdmin.declareBinding(BindingBuilder.bind(queue).to(exchange).with(routingKey).noargs());
			SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
			container.setConnectionFactory(connectionFactory);
			container.setConcurrentConsumers(2);
			container.setMaxConcurrentConsumers(5);
			container.setDefaultRequeueRejected(true);
			container.setAcknowledgeMode(AcknowledgeMode.AUTO);
			container.setExposeListenerChannel(true);
			container.setMessageListener(liveRobotMessageMessageListener);
			container.setQueues(queue);
			container.start();
			consumerContainer.customizeDynamicConsumerContainer.put(queueKey, container);
		}
	}

	public void constructBotTalkTemplate(Long anchorId, Long recordId, Long templateId, List<ImUser> userList, List<LiveRobotTaskRule> rules) {
		Map<Long, Integer> userTimeMap = new ConcurrentHashMap<>();

		StopWatch stopWatch = new StopWatch(String.format("主播：%s, 生成機器人模擬對話任務", anchorId));

		stopWatch.start("隨機機器人用戶執行基礎任務");
		List<LiveRobotTaskRule> start = rules.stream()
			.filter(item -> RobotMessageType.Join.getMessageType() == item.getMessageType() || RobotMessageType.Like.getMessageType() == item.getMessageType())
			.sorted(Comparator.comparing(LiveRobotTaskRule::getMessageType))
			.collect(Collectors.toList());
		userList.forEach(user -> userTimeMap.put(user.getId(), constructBotMessages(anchorId, recordId, user, start)));
		stopWatch.stop();

		stopWatch.start("隨機機器人用戶生成對話任務");
		Map<Long, ImUser> userMap = userList.parallelStream().collect(Collectors.toMap(ImUser::getId, k -> k));
		int chatMessageType = RobotMessageType.Chat.getMessageType();
		Optional<LiveRobotTaskRule> liveRobotTaskChatRule = rules.stream().filter(item -> chatMessageType == item.getMessageType()).findFirst();
		if (liveRobotTaskChatRule.isPresent() && templateId > 0) {

			LiveRobotTaskRule liveRobotTaskRule = liveRobotTaskChatRule.get();

			// 獲取對話模板
			List<LiveRobotTalkTemplateContent> liveRobotTalkTemplateContentList = liveRobotTalkTemplateContentService.getLiveRobotTalkTemplateContent(templateId);

			if (liveRobotTalkTemplateContentList.size() > 0) {

				// 提取角色
				List<String> roleList = liveRobotTalkTemplateContentService.getLiveRobotTalkTemplateContentRoleName(templateId);

				// 分配角色
				Map<String, Long> roleMap = actRole(userTimeMap, userMap, roleList);

				log.info("主播：{}, 記錄：{},分配角色====={}", anchorId, recordId, Func.toJson(roleMap));

				// 保存直播機器人
				liveRobotCacheManager.saveLiveRobotActor(anchorId, Lists.newArrayList(roleMap.values()));

				// 創建機器人劇本隊列
				String queueKey = RabbitConstant.QUEUE_LIVE_ROBOT_DRAMA_MESSAGE  + recordId;
				String routingKey = RabbitConstant.ROUTING_KEY_LIVE_ROBOT_DRAMA_MESSAGE  + recordId;
				String exchangeKey = RabbitConstant.EXCHANGE_LIVE_ROBOT_DRAMA_MESSAGE + recordId;
				createQueue(queueKey, routingKey, exchangeKey);

				int time, lastTime = 0;
				for (LiveRobotTalkTemplateContent item : liveRobotTalkTemplateContentList) {
					Long userId = roleMap.get(item.getRoleName());
					ImUser user = userMap.get(userId);
					if (Func.isEmpty(user)) {
						log.error("用戶：{}不存在", userId);
						continue;
					}
					if (Func.isBlank(item.getContent())) {
						continue;
					}
					time = getRandomTime(liveRobotTaskRule.getMinTime(), liveRobotTaskRule.getMaxTime());
					LiveRobotMessage liveRobotMessage = new LiveRobotMessage();
					liveRobotMessage.setAnchorId(anchorId);
					liveRobotMessage.setRecordId(recordId);
					liveRobotMessage.setMessageType(chatMessageType);
					liveRobotMessage.setUserId(user.getId());
					liveRobotMessage.setUserName(user.getNickName());
					liveRobotMessage.setHeadUrl(user.getHeadUrl());
					liveRobotMessage.setContent(item.getContent());
					int userTime = userTimeMap.get(userId);
					int delayTime;
					if (lastTime > userTime) {
						delayTime = lastTime + time;
					} else {
						delayTime = userTime + time;
					}
					fanoutSender.sendLiveRobotDramaMsg(liveRobotMessage, recordId, delayTime);
					userTimeMap.put(userId, delayTime);
					lastTime = delayTime;
					log.info("用戶：{}, 發送時間：{}, 發送內容：{}", userId, delayTime, item.getContent());
				}
			}
		}
		stopWatch.stop();

		stopWatch.start("隨機機器人用戶退出直播間任務");
		Optional<LiveRobotTaskRule> liveRobotTaskQuitRule = rules.stream().filter(item -> RobotMessageType.Quit.getMessageType() == item.getMessageType()).findFirst();
		if (liveRobotTaskQuitRule.isPresent()) {
			LiveRobotTaskRule liveRobotTaskRule = liveRobotTaskQuitRule.get();
			Integer quitMessageType = liveRobotTaskRule.getMessageType();
			userList.parallelStream().forEach(user -> {
				LiveRobotMessage liveRobotMessage = new LiveRobotMessage();
				Integer time = getRandomTime(liveRobotTaskRule.getMinTime(), liveRobotTaskRule.getMaxTime());
				liveRobotMessage.setAnchorId(anchorId);
				liveRobotMessage.setRecordId(recordId);
				liveRobotMessage.setMessageType(quitMessageType);
				liveRobotMessage.setUserId(user.getId());
				liveRobotMessage.setUserName(user.getNickName());
				liveRobotMessage.setHeadUrl(user.getHeadUrl());
				liveRobotMessage.setContent(liveRobotTaskRule.getContent());
				fanoutSender.sendLiveRobotMsg(liveRobotMessage, recordId, userTimeMap.get(user.getId()) + time);
			});
		}
		stopWatch.stop();

		log.info(stopWatch.prettyPrint());
		log.info("{} ：{}", stopWatch.getId(), stopWatch.getTotalTimeMillis());
	}

	private List<ImUser> randomUser(Long anchorId, List<ImUser> list, Integer count) {
		if (count == 0) {
			return new ArrayList<>();
		}
		if (list.size() == count) {
			return list;
		}
		List<Long> liveRoomMuteList = liveMuteService.getLiveRoomMuteList(anchorId);
		return list.stream().filter(userId -> !liveRoomMuteList.contains(userId.getId())).limit(count).collect(Collectors.toList());
	}

	public Map<String, Long> actRole(Map<Long, Integer> userTimeMap, Map<Long, ImUser> userMap, List<String> roleList) {
		LinkedHashMap<Long, Integer> sorted = userTimeMap.entrySet().stream()
			.sorted(Map.Entry.comparingByValue())
			.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
				(oldV, newV) -> oldV, LinkedHashMap::new));
		Map<String, Long> roleMap = new LinkedHashMap<>();
		int index = 0;
		for (Map.Entry<Long, Integer> entry : sorted.entrySet()) {
			ImUser user = userMap.get(entry.getKey());
			String roleName = roleList.get(index);
			roleMap.put(roleName, user.getId());
			index++;
			if (index == roleList.size()) {
				break;
			}
		}
		return roleMap;
	}

	public int constructBotMessages(Long anchorId, Long recordId, ImUser user, List<LiveRobotTaskRule> rules) {
		int time = 0;
		LiveRobotMessage liveRobotMessage = null;
		for (LiveRobotTaskRule rule : rules) {
			time += getRandomTime(rule.getMinTime(), rule.getMaxTime());
			liveRobotMessage = new LiveRobotMessage();
			liveRobotMessage.setAnchorId(anchorId);
			liveRobotMessage.setRecordId(recordId);
			liveRobotMessage.setMessageType(rule.getMessageType());
			liveRobotMessage.setUserId(user.getId());
			liveRobotMessage.setUserName(user.getNickName());
			liveRobotMessage.setHeadUrl(user.getHeadUrl());
			liveRobotMessage.setContent(rule.getContent());
			fanoutSender.sendLiveRobotMsg(liveRobotMessage, recordId, time);
		}
		return time;
	}

	private Integer getRandomTime(Integer minTime, Integer maxTime) {
		return RANDOM.nextInt(maxTime) + minTime;
	}

	public List<Long> filterUser(Long anchorId) {
		Set<Long> liveRoomBlackList = liveKickService.getLiveRoomBlackList(anchorId);
		Set<Long> inTaskRobotUser = inTaskRobotUser();
		if (inTaskRobotUser.size() > 0) {
			liveRoomBlackList.addAll(inTaskRobotUser);
		}
		return new ArrayList<>(liveRoomBlackList);
	}

	private Set<Long> inTaskRobotUser() {
		List<Long> anchorIds = liveRoomService.getOpenLiveAnchorIds();
		if (anchorIds.size() == 0) {
			return new HashSet<>();
		}
		return liveRobotCacheManager.getLiveRobotUserAll(anchorIds);
	}

	@Override
	public LiveRobotTaskMessage getContext(String msg) {
		return JSONObject.parseObject(msg, LiveRobotTaskMessage.class);
	}

	@Override
	public String getConsumerType() {
		return "直播機器人任務生成";
	}

}
