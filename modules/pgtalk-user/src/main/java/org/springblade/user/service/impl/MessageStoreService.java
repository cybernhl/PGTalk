package org.springblade.user.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.model.MongoPage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.mongo.model.document.MessageObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * * 使用mongodb存储聊天消息
 *
 * @author Administrator
 */
@Slf4j
@Service
public class MessageStoreService {

	@Autowired
	private MongoTemplate mongoTemplate;
	@Autowired
	private MsgManager msgManager;
	@Autowired
	private BladeStringRedis bladeStringRedis;

	//	历史消息网络保存只存七天
	public MongoPage<MessageObject> getCloudMessage(long userId, long fromId, int fromType, String lastMsgId, int pageNo, int pageSize, Integer type, boolean isAtMsg) {
		MongoPage<MessageObject> page = new MongoPage<>();
		page.setPageNo(pageNo);
		page.setPageSize(pageSize);
		//	将会话离线消息存储
		log.debug("======开始查询云端消息======");
		long startTime = System.currentTimeMillis();
		cleanSessionCount(userId, fromId, fromType,type);
		Pageable pageable = PageRequest.of(pageNo, pageSize, Direction.DESC, "sendTime");
		//		将会话离线消息存储
		Calendar cal = Calendar.getInstance();
		int day = cal.get(Calendar.DATE);
		int month = cal.get(Calendar.MONTH) + 1;
		int year = cal.get(Calendar.YEAR);
		String date = year + "-" + month + "-" + day;
		String timestamp = DateUtils.date2TimeStamp(date, "yyyy-MM-dd");
		Long timestampBase = Long.parseLong(timestamp) - 86400L * 365L;
		Query query = new Query();
		Criteria where = Criteria.where("isDelete").is(0);
		if (StringUtils.isNotBlank(lastMsgId)) {
			Query queryOne = Query.query(Criteria.where("belongUserId").is(userId).and("msgId").is(lastMsgId));
			MessageObject lastMessage = mongoTemplate.findOne(queryOne, MessageObject.class);
			if (lastMessage != null) {
				if (isAtMsg) {
					where = Criteria.where("sendTime").gte(lastMessage.getSendTime());
				} else {
					where = Criteria.where("sendTime").lt(lastMessage.getSendTime());
				}
			}
		}
		Criteria normal = Criteria.where("isSnapChat").is(0);
		Criteria snapChat = Criteria.where("isSnapChat").is(1).and("isRead").is(0);
		where = where.orOperator(normal, snapChat);
		if (fromType == IMConstants.MSG_FROM_P2P) {
			Criteria fromCriteria = Criteria.where("fromId").is(userId).and("destId").is(fromId).and("fromType").is(1).and("sendTime").gte(Long.parseLong(timestampBase + "000"));
			Criteria destCriteria = Criteria.where("fromId").is(fromId).and("destId").is(userId).and("fromType").is(1).and("sendTime").gte(Long.parseLong(timestampBase + "000"));
			query = Query.query(Criteria.where("belongUserId").is(userId).and("isDelete").is(0).orOperator(fromCriteria, destCriteria).andOperator(where));
		} else if (fromType == IMConstants.MSG_FROM_GROUP) {
			query = Query.query(Criteria.where("belongUserId").is(userId).and("destId").is(fromId).and("fromType").is(2).and("sendTime").gte(Long.parseLong(timestampBase + "000")).and("isDelete").is(0).andOperator(where));
		} else if (fromType == IMConstants.MSG_FROM_VOICE) {
			Criteria fromCriteria = Criteria.where("fromId").is(userId).and("destId").is(fromId).and("fromType").is(IMConstants.MSG_FROM_VOICE).and("sendTime").gte(Long.parseLong(timestampBase + "000"));
			Criteria destCriteria = Criteria.where("fromId").is(fromId).and("destId").is(userId).and("fromType").is(IMConstants.MSG_FROM_VOICE).and("sendTime").gte(Long.parseLong(timestampBase + "000"));
			query = Query.query(Criteria.where("belongUserId").is(userId).and("isDelete").is(0).orOperator(fromCriteria, destCriteria).andOperator(where));
		}
		query.with(pageable);
		log.info("云端消息查询条件==={}", JSONObject.toJSONString(query.getQueryObject()));
		List<MessageObject> list = mongoTemplate.find(query, MessageObject.class);
		long endTime = System.currentTimeMillis();
		log.info("云端消息查询结束耗时：{}, 查询结果数据量：{}", endTime - startTime, list.size());
		log.debug("云端消息查询结果：{}", JSONObject.toJSONString(list));
		for (MessageObject message : list) {
			if (message.getFromType() == IMConstants.MSG_FROM_VOICE) {
				message.setId(IdWorker.getId() + "");
			}
		}
		page.setList(list);
		return page;
	}

	/**
	 * 消息已讀
	 *
	 * @param userId
	 * @param fromId
	 * @param fromType
	 */
	private void cleanSessionCount(long userId, long fromId, int fromType, Integer type) {
		if (type == 0) {
			String key = fromId + "-" + fromType;
			// 移除離線消息數量
			msgManager.updateSessionCount(userId, key);
			// 移除在線消息數量
			msgManager.updateOnlineCount(userId, key);
			if (IMConstants.MSG_FROM_GROUP == fromType) {
				msgManager.delGroupAtUser(userId, fromId);
			}
		}
	}


	/**
	 * 清空会话消息
	 *
	 * @param fromId
	 * @param destId
	 * @param fromType
	 */
	public void cleanCloudMessage(Long fromId, Long destId, Integer fromType) throws IOException {
		if (fromType == 1) {
			Criteria fromCriteria = Criteria.where("fromId").is(fromId).and("destId").is(destId).and("fromType").is(1);
			Criteria destCriteria = Criteria.where("fromId").is(destId).and("destId").is(fromId).and("fromType").is(1);
			Query query = Query.query(Criteria.where("belongUserId").is(fromId).orOperator(fromCriteria, destCriteria));
			mongoTemplate.updateMulti(query, Update.update("isDelete", 1), MessageObject.class);
		} else if (fromType == 2) {
			Query query = Query.query(Criteria.where("belongUserId").is(fromId).and("destId").is(destId).and("fromType").is(2));
			mongoTemplate.updateMulti(query, Update.update("isDelete", 1), MessageObject.class);
			// 清理@消息
			msgManager.delGroupAtUser(fromId, destId);
		}
		// 清空离线会话
		msgManager.cleanSession(fromId, destId, fromType);
	}

	/**
	 * 删除消息
	 *
	 * @param userId
	 * @param msgId
	 */
	public void delMessage(Long userId, String msgId) {
		String[] msgIds = msgId.split(",");
		List<String> removeIds = new ArrayList<String>();
		if (msgIds.length > 0) {
			for (String tempId : msgIds) {
				removeIds.add(tempId);
				String msgCachekey = "MessageCache:msgId_" + tempId;
				String msgByte = bladeStringRedis.get(msgCachekey);
				if (msgByte != null) {
					System.out.println("消息还在缓存中，清除缓存");
					bladeStringRedis.del(msgCachekey);
				}
			}
		}
		mongoTemplate.updateMulti(Query.query(Criteria.where("belongUserId").is(userId).and("msgId").in(removeIds)), Update.update("isDelete", 1), MessageObject.class);
	}


	public MongoPage searchSessionMessage(Long userId, Long destId, Integer destType, Long memberId, Integer messageType, Long beginTime, Long endTime, Integer pageNo, Integer pageSize) {
		MongoPage page = new MongoPage();
		page.setPageNo(pageNo);
		page.setPageSize(pageSize);
		List<MessageObject> datas = new ArrayList<>();
		Query query = new Query();
		Criteria where = new Criteria();
		List<Integer> messageTypes = new ArrayList<>();
		Integer[] types = {3, 4, 16, 17, 18, 28, 29, 30, 34, 40};
		for (Integer integer : types) {
			messageTypes.add(integer);
		}
		if (destType == 2 && memberId > 0L) {
			where = Criteria.where("fromId").is(memberId);
			if (beginTime > 0L && endTime > 0L) {
				where.and("sendTime").gte(beginTime).lte(endTime);
			} else if (beginTime > 0L) {
				where.and("sendTime").gte(beginTime);
			} else if (endTime > 0L) {
				where.and("sendTime").lte(endTime);
			}
			if (messageType > 0) {
				where.and("messageType").is(messageType);
			}
		} else if (destType == 1) {
			where = Criteria.where("fromType").is(1);
			if (beginTime > 0L && endTime > 0L) {
				where.and("sendTime").gte(beginTime).lte(endTime);
			} else if (beginTime > 0L) {
				where.and("sendTime").gte(beginTime);
			} else if (endTime > 0L) {
				where.and("sendTime").lte(endTime);
			}
			if (messageType > 0) {
				where.and("messageType").is(messageType);
			}
		}

		if (destType == 1) {
			Criteria fromCriteria = Criteria.where("fromId").is(userId).and("destId").is(destId).and("fromType").is(1);
			Criteria destCriteria = Criteria.where("fromId").is(destId).and("destId").is(userId).and("fromType").is(1);
			query = Query.query(Criteria.where("belongUserId").is(userId).and("messageType").in(messageTypes).orOperator(fromCriteria, destCriteria).andOperator(where));
			int count = (int) mongoTemplate.count(query, MessageObject.class);
			page.setTotalCount(count);
			// 排序
			//query.with(new Sort(Direction.DESC, "sendTime"));
			query.with(Sort.by(Direction.DESC, "sendTime"));
			query.skip(page.getSkip()).limit(page.getPageSize());

		} else if (destType == 2) {
			query = Query.query(Criteria.where("belongUserId").is(userId).and("destId").is(destId).and("messageType").in(messageTypes).and("fromType").is(2).andOperator(where));
			int count = (int) mongoTemplate.count(query, MessageObject.class);
			page.setTotalCount(count);
			// 排序
			//query.with(new Sort(Direction.DESC, "sendTime"));
			query.with(Sort.by(Direction.DESC, "sendTime"));
			query.skip(page.getSkip()).limit(page.getPageSize());
		}
		System.out.println(JSONObject.toJSONString(query));
		datas = mongoTemplate.find(query, MessageObject.class);
		page.setList(datas);
		return page;
	}


	public void cleanAllSession(long userId) {
		Query query = Query.query(Criteria.where("belongUserId").is(userId));
		mongoTemplate.updateMulti(query, Update.update("isDelete", 1), MessageObject.class);
	}


	public List<MessageObject> getAiteMessage(long userId, long fromId, int fromType) throws IOException {
		List<MessageObject> datasTemp = new ArrayList<>();
//		将会话离线消息存储
		cleanSessionCount(userId, fromId, fromType, 0);
		//		将会话离线消息存储
		Calendar cal = Calendar.getInstance();
		int day = cal.get(Calendar.DATE);
		int month = cal.get(Calendar.MONTH) + 1;
		int year = cal.get(Calendar.YEAR);
		String date = year + "-" + month + "-" + day;
		String timestamp = DateUtils.date2TimeStamp(date, "yyyy-MM-dd");
		Long timestampBase = Long.parseLong(timestamp) - 86400L * 365L;
		Integer[] saveCountType = {3, 4, 16, 17, 18, 19, 20, 21, 22, 28, 29, 30, 31, 34, 40, 70};
		Set<Integer> saveSet = new HashSet<Integer>(Arrays.asList(saveCountType));
		String regex = ".*?\"aiteId\".*?\\[.*?" + userId + ".*?\\].*?";
		Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
		Query query = new Query();
		Criteria where = Criteria.where("isDelete").is(0).and("messageType").in(saveSet).and("content").regex(pattern);
		List<MessageObject> datas = new ArrayList<>();
		if (fromType == 1) {
			Criteria fromCriteria = Criteria.where("fromId").is(userId).and("destId").is(fromId).and("fromType").is(1);
			Criteria destCriteria = Criteria.where("fromId").is(fromId).and("destId").is(userId).and("fromType").is(1);
			query = Query.query(Criteria.where("belongUserId").is(userId).and("sendTime").gte(Long.parseLong(timestampBase + "000")).and("isDelete").is(0).orOperator(fromCriteria, destCriteria).andOperator(where));

		} else if (fromType == 2) {
			query = Query.query(Criteria.where("belongUserId").is(userId).and("destId").is(fromId).and("fromType").is(2).and("sendTime").gte(Long.parseLong(timestampBase + "000")).and("isDelete").is(0).andOperator(where));
		}
		//query.with(new Sort(Direction.DESC, "sendTime"));
		query.with(Sort.by(Direction.DESC, "sendTime"));
		System.out.println(JSONObject.toJSONString(query));
		datas = mongoTemplate.find(query, MessageObject.class);
		if (datas.size() > 0) {
			// 更新aite消息已经获取
			mongoTemplate.updateMulti(query, Update.update("isFired", 1), MessageObject.class);
			for (Iterator iterator = datas.iterator(); iterator.hasNext(); ) {
				MessageObject message = (MessageObject) iterator.next();
				message.setGeoId(message.getGeoId() == null ? 0 : message.getGeoId());
				message.setVersion(message.getVersion() == null ? 0 : message.getVersion());
				message.setStatus(message.getStatus() == null ? 0 : message.getStatus());
				if (message.getReadCount() != null && message.getReadCount() > 0) {
					message.setIsRead(1);
				} else {
					message.setIsRead(0);
				}
				if (message.getIsFired() == null || message.getIsFired() != 1) {
					message.setIsFired(0);
				}
				datasTemp.add(message);
			}
		}
		return datasTemp;
	}

	public static void main(String[] args) {
		String mString = "有福同享，有难同当";
		System.out.println(mString);
		System.out.println(new String(mString));
		Pattern pattern = Pattern.compile("^((?!isSnapChat).)*$", Pattern.CASE_INSENSITIVE);

		mString = "sssisSnapChat99";
		Matcher m = pattern.matcher(mString);
		System.out.println(m.find());

		String content = "{\n  \"MessageBubbleName\" : \"\",\n  \"aiteId\" : [\n    \"17252\"\n  ],\n  \"msgString\" : \"@pang09\"\n}";//"{\"MessageBubbleName\" : \"\",\"aiteId\":[\"17252\"],\"msgString\":\"@pang09\"}";
		System.out.println(content.replaceAll("(\r\n|\r|\n|\n\r)", ""));
		String regex = ".*?\"aiteId\".*?\\[.*?17252.*?\\].*?";
		pattern = Pattern.compile(regex, Pattern.DOTALL);
		Matcher m2 = pattern.matcher(content);
		System.out.println(m2.find());
	}

	/**
	 * 更新消息阅后即焚
	 *
	 * @param userId
	 * @param msgId
	 * @throws IOException
	 */
	public void updateMessageOneFired(Long userId, String msgId) {
		Query query = Query.query(Criteria.where("msgId").is(msgId).and("belongUserId").is(userId));
		mongoTemplate.updateMulti(query, Update.update("isFired", 1), MessageObject.class);
	}
}
