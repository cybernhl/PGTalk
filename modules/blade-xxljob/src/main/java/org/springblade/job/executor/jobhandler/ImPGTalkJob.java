package org.springblade.job.executor.jobhandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import com.xxl.job.core.log.XxlJobLogger;
import lombok.AllArgsConstructor;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.core.sms.enums.SmsEnum;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.feign.IActivityClient;
import org.springblade.im.activity.feign.IConcertClient;
import org.springblade.im.activity.feign.IGameActivityClient;
import org.springblade.im.activity.feign.IHoldingCurrencyCashBackClient;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.finance.entity.Withdraw;
import org.springblade.im.finance.feign.*;
import org.springblade.im.live.feign.ILiveClient;
import org.springblade.im.live.feign.ILiveMessageClient;
import org.springblade.im.live.feign.ILiveWithdrawClient;
import org.springblade.im.live.feign.IVoiceUserClient;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.feign.IAnnouncementClient;
import org.springblade.im.third.feign.ICallTaxiClient;
import org.springblade.im.third.feign.IPgPayClient;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.user.feign.IBusinessWithdrawClient;
import org.springblade.im.user.feign.IUserAlertClient;
import org.springblade.im.user.feign.IUserStatisticsClient;
import org.springblade.job.executor.cache.WarningCache;
import org.springblade.resource.feign.ISmsClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

/**
 * im pg 定時任務
 *
 * @author Tyd
 * @date 2020/5/6 19:12
 */
@Component
@AllArgsConstructor
public class ImPGTalkJob {

	private static final Logger logger = LoggerFactory.getLogger(ImPGTalkJob.class);

	private final StringRedisTemplate stringRedisTemplate;

	private final IWithdrawClient withdrawClient;

	private final ISmsClient smsClient;

	private final IWalletClient walletClient;

	private final IHoldingCurrencyCashBackClient holdingCurrencyCashBackClient;

	private final IUserStatisticsClient userStatisticsClient;

	private final ILineRechargeClient lineRechargeClient;

	private final IAnnouncementClient announcementClient;

	private final ITaxiClient taxiClient;

	private final IVoiceUserClient voiceUserClient;

	private final IPgPayClient pgPayClient;

	private final IUserAlertClient userAlertClient;

	private final IRedPacketClient redPacketClient;

	private final ITransReturnClient transReturnClient;

	private final ILiveClient liveClient;

	private final IActivityClient activityClient;

	private final ILiveWithdrawClient liveWithdrawClient;

	private final IBusinessWithdrawClient businessWithdrawClient;

	private final ICreditCardClient creditCardClient;

	private final IElectronInvoiceClient electronInvoiceClient;

	private final ILiveMessageClient liveMessageClient;

	private final ICallTaxiClient callTaxiClient;

	private final IConcertClient concertClient;

	private final IAdverClient adverClient;

	private final IAppUserClient appUserClient;

	private final IGameActivityClient gameActivityClient;

	/**
	 * 活動推送定時任務
	 */
	@XxlJob("activityPushJobHandler")
	public ReturnT<String> activityPushJobHandler(String param) {
		XxlJobLogger.log("PGTalk-JOB, 活動推送定時任務");
		R sendActivityStartNotice = activityClient.sendActivityStartNotice(param);
		if (sendActivityStartNotice.isSuccess()) {
			return new ReturnT<>(ReturnT.SUCCESS_CODE, sendActivityStartNotice.getMsg());
		}
		return new ReturnT<>(ReturnT.FAIL_CODE, sendActivityStartNotice.getMsg());
	}

	/**
	 * 提现通知推送定時任務
	 */
	@XxlJob("withdrawJobHandler")
	public ReturnT<String> withdrawJobHandler(String param) {
		XxlJobLogger.log("PGTalk-JOB, 提现通知推送定時任務");
		R<List<Withdraw>> r = withdrawClient.withdrawList(0);
		if (r.isSuccess()) {
			List<Withdraw> data = r.getData();
			int size = data.size();
			if (size > 0) {
				HashMap<Object, Object> map = Maps.newHashMap();
				map.put("number", size);
				String withdrawNotice = ParamCache.getValue("WithdrawNotice");
				//判断是否启用 善意短信
				String shanyiSmsFlag = ParamCache.getValue("ShanyiSmsFlag");
				String code = "sanzhu";
				if ("true".equalsIgnoreCase(shanyiSmsFlag)) {
					code = SmsEnum.SHANYI.getName();
				}
				smsClient.sendMessage(code, Func.toJson(map), withdrawNotice);
			}
		}
		return ReturnT.SUCCESS;
	}

	/**
	 * 统计持仓定時任務
	 */
	@XxlJob("statisticsHoldingCurrencyJobHandler")
	public ReturnT<String> statisticsHoldingCurrencyJobHandler(String param) {

		XxlJobLogger.log("PGTalk-JOB, 统计持仓定時任務");

		R<List<Wallet>> result = walletClient.walletList();

		if (result.isSuccess()) {

			List<Wallet> walletList = result.getData();

			String holdingCurrency = "HoldingCurrency";

			String holdingCurrencyUser = "HoldingCurrencyUser";

			Boolean hasKey = stringRedisTemplate.hasKey(holdingCurrency);

			HashOperations<String, String, String> hashOperations = stringRedisTemplate.opsForHash();

			SetOperations<String, String> setOperations = stringRedisTemplate.opsForSet();

			if (hasKey) {

				String holdingCurrencyUserTemp = "HoldingCurrencyUserTemp";

				for (Wallet wallet : walletList) {

					String money = hashOperations.get(holdingCurrency, wallet.getUserId().toString());

					if (Func.isBlank(money)) {
						continue;
					} else {
						if (wallet.getMoney().compareTo(new BigDecimal(money)) < 0) {
							hashOperations.put(holdingCurrency, wallet.getUserId().toString(), wallet.getMoney().stripTrailingZeros().toPlainString());
						}
					}
					setOperations.add(holdingCurrencyUserTemp, wallet.getUserId().toString());
				}
				Set<String> difference = setOperations.difference(holdingCurrencyUser, holdingCurrencyUserTemp);
				if (difference.size() > 0) {
					hashOperations.delete(holdingCurrency, difference.toArray());
					setOperations.remove(holdingCurrencyUser, difference.toArray());
				}
				stringRedisTemplate.delete(holdingCurrencyUserTemp);
			} else {
				Map<String, String> moneyMap = Maps.newHashMap();
				List<String> userList = Lists.newLinkedList();
				for (Wallet wallet : walletList) {
					moneyMap.put(wallet.getUserId().toString(), wallet.getMoney().stripTrailingZeros().toPlainString());
					userList.add(wallet.getUserId().toString());
				}
				setOperations.add(holdingCurrencyUser, userList.toArray(new String[userList.size()]));
				hashOperations.putAll(holdingCurrency, moneyMap);
			}

			return ReturnT.SUCCESS;
		}

		return new ReturnT(ReturnT.FAIL_CODE, result.getMsg());
	}

	/**
	 * 生成持仓返利定時任務
	 */
	@XxlJob("holdingCurrencyCashBackJobHandler")
	public ReturnT<String> holdingCurrencyCashBackJobHandler(String param) {
		XxlJobLogger.log("PGTalk-JOB, 生成持仓返利定時任務");
		R generateRebatesRecord = holdingCurrencyCashBackClient.generateRebatesRecord();
		if (generateRebatesRecord.isSuccess()) {
			return new ReturnT<>(ReturnT.SUCCESS_CODE, generateRebatesRecord.getMsg());
		}
		return new ReturnT<>(ReturnT.FAIL_CODE, generateRebatesRecord.getMsg());
	}

	/**
	 * 发放持仓返利定時任務
	 */
	@XxlJob("grantHoldingCurrencyRebatesJobHandler")
	public ReturnT<String> grantHoldingCurrencyRebates(String param) {
		XxlJobLogger.log("PGTalk-JOB, 发放持仓返利定時任務");
		R grantHoldingCurrencyRebates = holdingCurrencyCashBackClient.grantHoldingCurrencyRebates();
		if (grantHoldingCurrencyRebates.isSuccess()) {
			return new ReturnT<>(ReturnT.SUCCESS_CODE, grantHoldingCurrencyRebates.getMsg());
		}
		return new ReturnT<>(ReturnT.FAIL_CODE, grantHoldingCurrencyRebates.getMsg());
	}

	/**
	 * 批量结账定時任務
	 */
	@XxlJob("batchBillPlease")
	public ReturnT<String> batchBillPlease(String param) {
		XxlJobLogger.log("PGTalk-JOB, 批量结账定時任務");
		R withdraw = withdrawClient.withdraw(Integer.parseInt(param));
		if (withdraw.isSuccess()) {
			return new ReturnT<>(ReturnT.SUCCESS_CODE, withdraw.getMsg());
		}
		return new ReturnT<>(ReturnT.FAIL_CODE, withdraw.getMsg());
	}

	/**
	 * 定時统计任務
	 */
	@XxlJob("statistics")
	public ReturnT<String> statistics(String param) {
		XxlJobLogger.log("PGTalk-JOB, 定時统计任務");
		R loginCount = userStatisticsClient.statistics(Integer.parseInt(param));
		if (loginCount.isSuccess()) {
			return new ReturnT<>(ReturnT.SUCCESS_CODE, loginCount.getMsg());
		}
		return new ReturnT<>(ReturnT.FAIL_CODE, loginCount.getMsg());
	}

	/**
	 * 定时取消过期汇款订单任務
	 */
	@XxlJob("cancelRemittanceOrder")
	public ReturnT<String> cancelRemittanceOrder(String param) {
		XxlJobLogger.log("PGTalk-JOB, 定时取消过期汇款订单任務");
		R cancelRemittanceOrder = lineRechargeClient.cancelRemittanceOrder();
		if (cancelRemittanceOrder.isSuccess()) {
			return new ReturnT<>(ReturnT.SUCCESS_CODE, cancelRemittanceOrder.getMsg());
		}
		return new ReturnT<>(ReturnT.FAIL_CODE, cancelRemittanceOrder.getMsg());
	}

	/**
	 * 官方消息推送
	 */
	@XxlJob("officialAnnouncementMessage")
	public ReturnT<String> officialAnnouncementMessage(String param) {
		XxlJobLogger.log("PGTalk-JOB, 官方消息推送");
		List<Announcement> announcementList = announcementClient.getAnnouncementList(1, 1, 0);
		if (announcementList.size() == 0) {
			logger.error("没有预约发送的消息公告");
		}
		Date now = new Date();
		for (Announcement announcement : announcementList) {
			if (announcement.getSendTime().before(now) || announcement.getSendTime().equals(now)) {
				boolean isOfficial = announcement.getIsOfficial() != null && announcement.getIsOfficial() == 1;
				R<Boolean> r = announcementClient.doSendMsg(announcement.getId(), true, isOfficial);
				if (r.isSuccess()) {
					logger.info("预约发送消息公告成功：{}", announcement);
				}
			}
		}
		return ReturnT.SUCCESS;
	}

	/**
	 * Rabbitmq监控
	 */
	@XxlJob("rabbitMonitorHandler")
	public ReturnT<String> rabbitMonitorHandler(String param) throws Exception {
		// request
		HttpURLConnection connection = null;
		BufferedReader bufferedReader = null;
		try {
			// connection
			JSONObject paramObject = JSONObject.parseObject(param);
			String address = paramObject.getString("url");
			String username = paramObject.getString("username");
			String password = paramObject.getString("password");
			String phone = paramObject.getString("phone");
			Integer unAcklimit = paramObject.getInteger("unAcklimit");
			Integer readyLimit = paramObject.getInteger("readyLimit");
			Integer timeInterval = paramObject.getInteger("timeInterval");
			Integer times = paramObject.getInteger("times");

			URL realUrl = new URL(address);
			connection = (HttpURLConnection) realUrl.openConnection();

			String auth = username + ":" + password;
			byte[] rel = Base64.encodeBase64(auth.getBytes());
			String res = new String(rel);

			// connection setting
			connection.setRequestMethod("GET");
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setUseCaches(false);
			connection.setReadTimeout(5 * 1000);
			connection.setConnectTimeout(3 * 1000);
			connection.setRequestProperty("connection", "Keep-Alive");
			connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
			connection.setRequestProperty("Accept-Charset", "application/json;charset=UTF-8");
			connection.setRequestProperty("Authorization", "Basic " + res);

			// do connection
			connection.connect();

			int statusCode = connection.getResponseCode();
			if (statusCode != HttpStatus.SC_OK) {
				throw new RuntimeException("Http Request StatusCode(" + statusCode + ") Invalid.");
			}

			// result
			bufferedReader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
			StringBuilder result = new StringBuilder();
			String line;
			while ((line = bufferedReader.readLine()) != null) {
				result.append(line);
			}
			String responseMsg = result.toString();
			JSONArray jsonArray = JSONArray.parseArray(responseMsg);
			for (int i = 0; i < jsonArray.size(); i++) {
				JSONObject jsonObject = jsonArray.getJSONObject(i);
				String queueName = jsonObject.getString("name");
				Integer messagesReady = jsonObject.getInteger("messages_ready");
				Integer messagesUnacknowledged = jsonObject.getInteger("messages_unacknowledged");
				processReady(queueName, messagesReady, readyLimit, times, timeInterval, phone);
				processUnAck(queueName, messagesUnacknowledged, unAcklimit, times, timeInterval, phone);
			}
			XxlJobLogger.log(responseMsg);
			return ReturnT.SUCCESS;
		} catch (Exception e) {
			XxlJobLogger.log(e);
			return ReturnT.FAIL;
		} finally {
			try {
				if (bufferedReader != null) {
					bufferedReader.close();
				}
				if (connection != null) {
					connection.disconnect();
				}
			} catch (Exception e2) {
				XxlJobLogger.log(e2);
			}
		}
	}


	private void processReady(String queueName, Integer messagesReady, Integer readyLimit, Integer times, Integer timeInterval, String phone) {
		Integer readyCount = WarningCache.READY_COUNT_CACHE.get(queueName);
		readyCount = readyCount == null ? 0 : readyCount;
		if (messagesReady >= readyLimit) {
			LocalDateTime lastTime = WarningCache.READY_LAST_SEND_TIME.get(queueName);
			LocalDateTime now = LocalDateTime.now();
			if (readyCount >= times) {
				if (lastTime == null || now.isAfter(lastTime.plusMinutes(timeInterval))) {
					WarningCache.READY_COUNT_CACHE.put(queueName, 0);
					WarningCache.READY_LAST_SEND_TIME.put(queueName, LocalDateTime.now());
					JSONObject params = new JSONObject();
					params.put("name", queueName);
					params.put("time", String.valueOf(messagesReady));
					sendMsg(phone, params, SmsEnum.ALI.getName());
				} else {
					logger.info("{} 堆积数量： {}, 警告次数： {}", queueName, messagesReady, ++readyCount);
					WarningCache.READY_COUNT_CACHE.put(queueName, ++readyCount);
				}
			} else {
				logger.info("{} 堆积数量： {}, 警告次数： {}", queueName, messagesReady, ++readyCount);
				WarningCache.READY_COUNT_CACHE.put(queueName, readyCount);
			}
		}
	}

	private void processUnAck(String queueName, Integer messagesUnacknowledged, Integer unAcklimit, Integer times, Integer timeInterval, String phone) {
		Integer unAckCount = WarningCache.UN_ACK_COUNT_CACHE.get(queueName);
		unAckCount = unAckCount == null ? 0 : unAckCount;
		if (messagesUnacknowledged >= unAcklimit) {
			LocalDateTime lastTime = WarningCache.UN_ACK_LAST_SEND_TIME.get(queueName);
			LocalDateTime now = LocalDateTime.now();
			if (unAckCount >= times) {
				if (lastTime == null || now.isAfter(lastTime.plusMinutes(timeInterval))) {
					WarningCache.UN_ACK_COUNT_CACHE.put(queueName, 0);
					WarningCache.UN_ACK_LAST_SEND_TIME.put(queueName, LocalDateTime.now());
					JSONObject params = new JSONObject();
					params.put("name", queueName);
					params.put("time", String.valueOf(messagesUnacknowledged));
					sendMsg(phone, params, "ali_2");
				} else {
					logger.info("{} 未确认数量： {}, 警告次数： {}", queueName, messagesUnacknowledged, ++unAckCount);
					WarningCache.UN_ACK_COUNT_CACHE.put(queueName, ++unAckCount);
				}
			} else {
				logger.info("{} 未确认数量： {}, 警告次数： {}", queueName, messagesUnacknowledged, ++unAckCount);
				WarningCache.UN_ACK_COUNT_CACHE.put(queueName, unAckCount);
			}
		}
	}

	private void sendMsg(String phone, JSONObject params, String code) {
		String[] phones = phone.split(",");
		for (String tel : phones) {
			R<SmsResponse> response = smsClient.sendMessage(code, params.toJSONString(), tel);
			logger.info("message:{}", response.getMsg());
			logger.info("code:{} ", response.getCode());
		}
	}

	/**
	 * 大巴士交易定時回调任務
	 */
	@XxlJob("taxiTransactionCallback")
	public ReturnT<String> taxiTransactionCallback(String param) {
		XxlJobLogger.log("PGTalk-JOB, 大巴士交易定時回调任務");
		R<List<TaxiTransactionRecord>> data = taxiClient.getTaxiTransactionRecord(Integer.valueOf(param));
		if (data.isSuccess()) {
			List<TaxiTransactionRecord> list = data.getData();
			for (TaxiTransactionRecord taxiTransactionRecord : list) {
				R callback = taxiClient.callback(taxiTransactionRecord);
				logger.info(callback.getMsg());
			}
		}
		return ReturnT.SUCCESS;
	}

	/**
	 * 大巴士交易结算定時任務
	 */
	@XxlJob("taxiTransactionSettlement")
	public ReturnT<String> taxiTransactionSettlement(String param) {
		XxlJobLogger.log("PGTalk-JOB, 大巴士交易结算定時任務");
		Map map = JSONObject.parseObject(param, Map.class);
		Date date = DateUtil.plusDays(DateUtil.now(), -1);
		map.putIfAbsent("createTime_datege", getStartTime(date));
		map.putIfAbsent("createTime_datele", getEndTime(date));
		R settlement = taxiClient.settlement(map);
		if (settlement.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 统计声聊主播昨日收益定時任務
	 */
	@XxlJob("voiceYesterdayIncome")
	public ReturnT<String> voiceYesterdayIncome(String param) {
		XxlJobLogger.log("PGTalk-JOB, 统计声聊主播昨日收益定時任務");
		voiceUserClient.updateYesterdayIncome();
		return ReturnT.SUCCESS;
	}

	/**
	 * 获取某天开始时间
	 *
	 * @author Tyd
	 * @date 2019/6/28 18:24
	 */
	public static Date getStartTime(Date date) {
		Calendar todayStart = Calendar.getInstance();
		todayStart.setTime(date);
		todayStart.set(Calendar.HOUR_OF_DAY, 0);
		todayStart.set(Calendar.MINUTE, 0);
		todayStart.set(Calendar.SECOND, 0);
		todayStart.set(Calendar.MILLISECOND, 0);
		return todayStart.getTime();
	}

	/**
	 * 获取某天结束时间
	 *
	 * @author Tyd
	 * @date 2019/6/28 18:24
	 */
	public static Date getEndTime(Date date) {
		Calendar todayEnd = Calendar.getInstance();
		todayEnd.setTime(date);
		todayEnd.set(Calendar.HOUR_OF_DAY, 23);
		todayEnd.set(Calendar.MINUTE, 59);
		todayEnd.set(Calendar.SECOND, 59);
		todayEnd.set(Calendar.MILLISECOND, 999);
		return todayEnd.getTime();
	}

	@XxlJob("taxiCancelExpiredOrder")
	public ReturnT<String> taxiCancelExpiredOrder(String param) {
		XxlJobLogger.log("PGTalk-JOB, 大巴士取消过期订单定時任務");
		String hours = StringUtils.defaultIfBlank(param, "24");
		taxiClient.cancel(Integer.parseInt(hours));
		return ReturnT.SUCCESS;
	}

	@XxlJob("pgPayCancelExpiredOrder")
	public ReturnT<String> pgPayCancelExpiredOrder(String param) {
		XxlJobLogger.log("PGTalk-JOB, PG支付取消过期订单定時任務");
		pgPayClient.cancelExpiredPaymentOrder();
		return ReturnT.SUCCESS;
	}

	@XxlJob("sendAppointmentBroadcastMessage")
	public ReturnT<String> sendAppointmentBroadcastMessage(String param) {
		XxlJobLogger.log("PGTalk-JOB, 发送预约广播消息定時任務");
		R sendBroadcastMessage = announcementClient.sendBroadcastMessage();
		if (sendBroadcastMessage.isSuccess()) {
			return ReturnT.SUCCESS;
		} else {
			return ReturnT.FAIL;
		}
	}

	@XxlJob("sendAlert")
	public ReturnT<String> sendAlert(String param) {
		XxlJobLogger.log("PGTalk-JOB, 用户提醒任务");
		R alert = userAlertClient.sendAlert();
		if (alert.isSuccess()) {
			return ReturnT.SUCCESS;
		} else {
			return ReturnT.FAIL;
		}
	}

	@XxlJob("checkAndReturnRed")
	public ReturnT<String> checkAndReturnRed(String param) {
		XxlJobLogger.log("PGTalk-JOB, 红包退回任务");
		int time = Func.toInt(param, 1000 * 60 * 60 * 24 );
		R result = redPacketClient.checkAndReturnRed(time);
		if (result.isSuccess()) {
			return ReturnT.SUCCESS;
		} else {
			return ReturnT.FAIL;
		}
	}

	@XxlJob("aaTransReturn")
	public ReturnT<String> aaTransReturn(String param) {
		XxlJobLogger.log("PGTalk-JOB, AA转账退回任务");
		R result = transReturnClient.aaTransReturn();
		if (result.isSuccess()) {
			return ReturnT.SUCCESS;
		} else {
			return ReturnT.FAIL;
		}
	}

	@XxlJob("transReturn")
	public ReturnT<String> transReturn(String param) {
		XxlJobLogger.log("PGTalk-JOB, 转账退回任务");
		R result = transReturnClient.transReturn();
		if (result.isSuccess()) {
			return ReturnT.SUCCESS;
		} else {
			return ReturnT.FAIL;
		}
	}

	@XxlJob("updateAchievementValue")
	public ReturnT<String> updateAchievementValue(String param) {
		XxlJobLogger.log("PGTalk-JOB, 更新直播成就值");
		R result = liveClient.updateAchievementValue();
		if (result.isSuccess()) {
			return ReturnT.SUCCESS;
		} else {
			return ReturnT.FAIL;
		}
	}

	@XxlJob("processingConsumptionAward")
	public ReturnT<String> processingConsumptionAward(String param) {
		XxlJobLogger.log("PGTalk-JOB, 处理TalkMoney消费活动");
		R result = activityClient.processingConsumptionAward(param);
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	@XxlJob("settlementPopularizeReward")
	public ReturnT<String> settlementPopularizeReward(String param) {
		XxlJobLogger.log("PGTalk-JOB, 处理铁粉计划活动结算");
		R result = activityClient.settlementPopularizeReward(param);
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	@XxlJob("giveOutRewards")
	public ReturnT<String> giveOutRewards(String param) {
		XxlJobLogger.log("PGTalk-JOB, 处理铁粉计划活动结算奖励发放");
		R result = activityClient.giveOutRewards();
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	@XxlJob("automaticLiveSettlement")
	public ReturnT<String> automaticLiveSettlement(String param) {
		XxlJobLogger.log("PGTalk-JOB, 处理直播钻石自动提现定时任务");
		R result = liveWithdrawClient.automaticLiveSettlement(param);
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	@XxlJob("automaticVoiceChatSettlement")
	public ReturnT<String> automaticVoiceChatSettlement(String param) {
		XxlJobLogger.log("PGTalk-JOB, 处理声聊钻石自动提现定时任务");
		R result = liveWithdrawClient.automaticVoiceChatSettlement(param);
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	@XxlJob("automaticAgentLiveSettlement")
	public ReturnT<String> automaticAgentLiveSettlement(String param) {
		XxlJobLogger.log("PGTalk-JOB, 处理直播/声聊代理商钻石自动提现定时任务");
		JSONObject jsonObject = JSONObject.parseObject(param);
		Integer withdrawType = jsonObject.getInteger("withdrawType");
		Integer checkoutPeriod = jsonObject.getInteger("checkoutPeriod");
		String date = jsonObject.getString("date");
		R result = liveWithdrawClient.automaticAgentLiveSettlement(withdrawType, checkoutPeriod, date);
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	@XxlJob("automaticBusinessAgentSettlement")
	public ReturnT<String> automaticBusinessAgentSettlement(String param) {
		XxlJobLogger.log("PGTalk-JOB, 处理商家代理商自动提现定时任务");
		JSONObject jsonObject = JSONObject.parseObject(param);
		Integer checkoutPeriod = jsonObject.getInteger("checkoutPeriod");
		String date = jsonObject.getString("date");
		R result = businessWithdrawClient.automaticBusinessSettlement(checkoutPeriod, date);
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	/**
	 * 定时取消过期汇款订单任務
	 */
	@XxlJob("cancelExpiredRemittanceOrder")
	public ReturnT<String> cancelExpiredRemittanceOrder(String param) {
		XxlJobLogger.log("PGTalk-JOB, 定时取消过期汇款订单任務");
		Map<String, String> map = JSON.parseObject(param, Map.class);
		String type = map.getOrDefault("type", "linePay");
		Integer minute = Func.toInt(map.getOrDefault("minute", "20"));
		R cancelRemittanceOrder = lineRechargeClient.cancelExpiredRemittanceOrder(type, minute);
		if (cancelRemittanceOrder.isSuccess()) {
			return new ReturnT<>(ReturnT.SUCCESS_CODE, cancelRemittanceOrder.getMsg());
		}
		return new ReturnT<>(ReturnT.FAIL_CODE, cancelRemittanceOrder.getMsg());
	}

	/**
	 * 信用卡自动生成结算
	 */
	@XxlJob("automaticGenerateSettlement")
	public ReturnT<String> automaticGenerateSettlement(String param) {
		XxlJobLogger.log("PGTalk-JOB, 信用卡自动生成结算定時任務");
		Map<String,String> map = JSONObject.parseObject(param, Map.class);
		String date = map.get("date");
		String creditCardType = map.get("creditCardType");
		Integer day = Func.toInt(map.get("day"), 7);
		R settlement = creditCardClient.automaticGenerateSettlement(date, creditCardType, day);
		if (settlement.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 信用卡交易结算档案生成定時任務
	 */
	@XxlJob("creditCardTransactionSettlement")
	public ReturnT<String> creditCardTransactionSettlement(String param) {
		XxlJobLogger.log("PGTalk-JOB, 信用卡交易结算档案生成定時任務");
		Map map = JSONObject.parseObject(param, Map.class);
		R settlement = creditCardClient.settlement(map);
		if (settlement.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}


	/**
	 * 信用卡交易退款定時任務
	 */
	@XxlJob("processCreditCardRefund")
	public ReturnT<String> processCreditCardRefund(String param) {
		XxlJobLogger.log("PGTalk-JOB, 信用卡交易退款定時任務");
		R settlement = creditCardClient.processCreditCardRefund(param);
		if (settlement.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 信用卡交易结算修復档案生成定時任務
	 */
	@XxlJob("creditCardTransactionSettlementRepair")
		public ReturnT<String> creditCardTransactionSettlementRepair(String param) {
		XxlJobLogger.log("PGTalk-JOB, 信用卡交易结算修復档案生成定時任務");
		Map map = JSONObject.parseObject(param, Map.class);
		R settlement = creditCardClient.settlementRepair(map);
		if (settlement.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 匯款充值后生成發票的定時任務
	 * @param param
	 * @return
	 */
	@XxlJob("generateInvoiceAfterRemittanceRecharge")
	public ReturnT<String> generateInvoiceAfterRemittanceRecharge(String param) {
		XxlJobLogger.log("PGTalk-JOB, 匯款充值后生成發票的定時任務");
		JSONObject jsonObject = JSONObject.parseObject(param);
		String date = jsonObject.getString("date");
		R result = null;
		try {
			result = electronInvoiceClient.createYesterdayInvoice(date);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return new ReturnT<>(result.getCode(), result.getMsg());
	}

	/**
	 * 拉取聲網直播聊天歷史消息定時任務
	 */
	@XxlJob("pullAgoraLiveHistoryMessage")
	public ReturnT<String> pullAgoraLiveHistoryMessage(String param) {
		XxlJobLogger.log("PGTalk-JOB, 拉取聲網直播聊天歷史消息定時任務");
		R settlement = liveMessageClient.pullLiveMessage(Func.toInt(param));
		if (settlement.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 更新叫車服務輪訓狀態定時任務
	 */
	@XxlJob("updateDispatchQuery")
	public ReturnT<String> updateDispatchQuery(String param) {
		XxlJobLogger.log("PGTalk-JOB, 更新叫車服務輪訓狀態定時任務");
		R updateDispatchQuery = callTaxiClient.updateDispatchQuery(Func.toLong(param));
		if (updateDispatchQuery.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 新年活動PT清零
	 */
	@XxlJob("newYearRedEnvelopesClear")
	public ReturnT<String> newYearRedEnvelopesClear(String param) {
		XxlJobLogger.log("PGTalk-JOB, 新年活動PT清零定時任務");
		R newYearRedEnvelopesClear = redPacketClient.newYearRedEnvelopesClear();
		if (newYearRedEnvelopesClear.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 處理演唱會過期門票
	 */
	@XxlJob("handlingExpiredConcertTickets")
	public ReturnT<String> handlingExpiredConcertTickets(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理演唱會過期門票定時任務");
		R newYearRedEnvelopesClear = concertClient.handlingExpiredConcertTickets();
		if (newYearRedEnvelopesClear.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 下架到期廣告
	 */
	@XxlJob("handlingExpiredAdvert")
	public ReturnT<String> handlingExpiredAdvert(String param) {
		XxlJobLogger.log("PGTalk-JOB, 下架到期廣告定時任務");
		R handlingExpiredAdvert = adverClient.handlingExpiredAdvert();
		if (handlingExpiredAdvert.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}


	/**
	 * 處理過期大型演唱會
	 */
	@XxlJob("handlingExpiredBigConcertActivity")
	public ReturnT<String> handlingExpiredBigConcertActivity(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理過期大型演唱會");
		R handlingExpiredBigConcertActivity = activityClient.handlingExpiredBigConcertActivity();
		if (handlingExpiredBigConcertActivity.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 處理過期校園演唱會
	 */
	@XxlJob("handlingExpiredConcertActivity")
	public ReturnT<String> handlingExpiredConcertActivity(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理過期大型演唱會");
		R handlingExpiredConcertActivity = activityClient.handlingExpiredConcertActivity();
		if (handlingExpiredConcertActivity.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 更新機器人用戶信息
	 */
	@XxlJob("updateRandomUserInfo")
	public ReturnT<String> updateRandomUserInfo(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理更新機器人用戶信息");
		R updateRandomUserInfo = appUserClient.updateRandomUserInfo();
		if (updateRandomUserInfo.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 處理過期校園演唱會
	 */
	@XxlJob("handlingExpiredConcertOrder")
	public ReturnT<String> handlingExpiredConcertOrder(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理演唱會過期訂單");
		R handlingExpiredConcertOrder = activityClient.handlingExpiredConcertOrder();
		if (handlingExpiredConcertOrder.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}

	/**
	 * 遊戲計劃更新
	 */
	@XxlJob("updateGameActivityWorkPlan")
	public ReturnT<String> updateGameActivityWorkPlan(String param) {
		XxlJobLogger.log("PGTalk-JOB, 處理遊戲計劃更新");
		R updateGameActivityWorkPlan = gameActivityClient.updateGameActivityWorkPlan();
		if (updateGameActivityWorkPlan.isSuccess()) {
			return ReturnT.SUCCESS;
		}
		return ReturnT.FAIL;
	}
}
