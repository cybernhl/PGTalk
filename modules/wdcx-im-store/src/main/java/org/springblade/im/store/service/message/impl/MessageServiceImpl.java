package org.springblade.im.store.service.message.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.store.document.MessageObject;
import org.springblade.im.store.service.BatchInsertTask;
import org.springblade.im.store.service.group.GroupService;
import org.springblade.im.store.service.message.IMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.amqp.RabbitProperties;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 消息处理类
 *
 * @author Tyd
 * @date 2020/07/02 14:28
 */
@Service
@Slf4j
public class MessageServiceImpl implements IMessageService {

	@Autowired
	private GroupService groupService;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private RabbitProperties rabbitProperties;

	@Autowired
	private BatchInsertTask batchInsertTask;

	@Autowired
	private BladeStringRedis bladeRedis;

	public static final int BATCH_SIZE = 1000;

	@Override
	public boolean saveCloudMessage(List<ImMessage> msg) {
		try {
			return processSaveCloudMsg(msg);

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean saveCloudMessage(ImMessage msg) {
		try {
			return processSaveCloudMsg(msg);

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean updateCloudMessage(ImMessage msg, long userId) {
		List<String> readMsgIds = new ArrayList<>();
		String content = msg.getContent();
		JSONArray array = JSONObject.parseArray(content);
		for (int i = 0 ; i < array.size(); i++) {
			JSONObject jsonObject = array.getJSONObject(i);
			String readMsgId = jsonObject.getString("id");
			readMsgIds.add(readMsgId);
		}
		if (readMsgIds.size() > 0) {
			updateDatabase(readMsgIds);
			readMsgIds.clear();
		}
		return true;
	}

	@Override
	public boolean withdrawCloudMessage(ImMessage msg) {
		List<String> readMsgIds = new ArrayList<>();
		String content = msg.getContent();
		JSONObject jsonObject = JSONObject.parseObject(content);
		String msgId = jsonObject.getString("msgid");
		if (StringUtils.isNotBlank(msgId)) {
			readMsgIds.add(msgId);
		}
		if (readMsgIds.size() > 0) {
			withdrawDatabase(readMsgIds);
		}
		return true;

	}

	@Override
	public boolean withdrawCloudMessage(List<ImMessage> messages) {
		for (ImMessage message : messages) {
			List<String> readMsgIds = new ArrayList<>();
			String content = message.getContent();
			JSONObject jsonObject = JSONObject.parseObject(content);
			String msgId = jsonObject.getString("msgid");
			if (StringUtils.isNotBlank(msgId)) {
				readMsgIds.add(msgId);
			}
			if (readMsgIds.size() > 0) {
				withdrawDatabase(readMsgIds);
			}
		}
		return true;

	}

	@Override
	public boolean saveCloudSingleMessage(ImMessage msg, long userId) {
		try {
			if (msg == null) {
				log.error("消息已经不存在");
				return true;
			}
			if (!MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
				log.error("消息类型不存储：{}", msg.getMessageType());
				return true;
			}
			return processSaveCloudSingleMessage(msg, userId);

		} catch (Exception e) {
			log.error(e.getMessage(), e);
			return false;
		}
	}

	@Override
	public boolean saveVoiceMessage(ImMessage message) {
		MessageObject messageObject = buildBaseMsg(message);

		// 用户端
		messageObject.setBelongUserId(message.getDestId());
		mongoTemplate.insert(messageObject);
		if (message.getMessageType() == IMConstants.MSG_TYPE_VOICE_CONSUME
			|| message.getMessageType() == IMConstants.MSG_TYPE_VOICE_TEXT
			|| message.getMessageType() == IMConstants.MSG_TYPE_VOICE_IMAGE
			|| message.getMessageType() == IMConstants.MSG_TYPE_VOICE_VOICE
			|| message.getMessageType() == IMConstants.VOICE_HANG_UP_THE_CALL) {
			// 主播端
			messageObject.setId(null);
			messageObject.setBelongUserId(message.getFromId());
			mongoTemplate.insert(messageObject);
		}
		return true;
	}

	private boolean processSaveCloudMsg(ImMessage message) {
		Map<String, Object> extra = new HashMap<>();
		if (StringUtils.isNotBlank(message.getExtra())) {
			extra = JSONObject.parseObject(message.getExtra(), Map.class);
		}
		List<MessageObject> saveSingleList = new ArrayList<>();
		if (message.getFromType() == IMConstants.MSG_FROM_P2P) {
			MessageObject msg = buildBaseMsg(message);
			msg.setBelongUserId(message.getFromId());
			msg.setIsRead(checkMessageRead(message.getMsgId(), message.getDestId()));
			if (Integer.parseInt(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
				msg.setIsSnapChat(1);
				msg.setIsDelete(1);
			}
			saveSingleList.add(msg);
			MessageObject msgDest = buildBaseMsg(message);
			msgDest.setBelongUserId(message.getDestId());
			msgDest.setIsRead(checkMessageRead(message.getMsgId(), message.getDestId()));
			// 是否阅后即焚的消息
			if (Integer.parseInt(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
				msgDest.setIsSnapChat(1);
			}
			saveSingleList.add(msgDest);
		} else if (message.getFromType() == IMConstants.MSG_FROM_GROUP) {
			List<Map<String, Object>> members = groupService.getAllMemberFromCache(message.getDestId());
			log.info("开始扩散群消息,群组成员:{}", members.size());
			for (Map<String, Object> member : members) {
				long memberId = Long.parseLong(member.getOrDefault("userId", 0).toString());
				if (memberId != 0L) {
					MessageObject msgMember = buildBaseMsg(message);
					msgMember.setIsRead(checkMessageRead(message.getMsgId(), memberId));
					msgMember.setBelongUserId(memberId);
					if (Integer.parseInt(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
						msgMember.setIsSnapChat(1);
						if (memberId == message.getFromId()) {
							msgMember.setIsDelete(1);
						}
					}
					saveSingleList.add(msgMember);
				}
			}
		}
		if (saveSingleList.size() > 0) {
			log.info("实际存储聊天消息数量:{}", saveSingleList.size());
			saveDatabase(saveSingleList);
			return true;
		} else {
			return false;
		}
	}

	private boolean processSaveCloudMsg(List<ImMessage> messages) {
		List<MessageObject> saveSingleList = new ArrayList<>();
		for (ImMessage message : messages) {
			Map<String, Object> extra = new HashMap<>();
			if (StringUtils.isNotBlank(message.getExtra())) {
				extra = JSONObject.parseObject(message.getExtra(), Map.class);
			}
			if (message.getFromType() == IMConstants.MSG_FROM_P2P) {
				MessageObject msg = buildBaseMsg(message);
				msg.setBelongUserId(message.getFromId());
				msg.setIsRead(checkMessageRead(message.getMsgId(), message.getDestId()));
				if (Integer.parseInt(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
					msg.setIsSnapChat(1);
					msg.setIsDelete(1);
				}
				saveSingleList.add(msg);
				MessageObject msgDest = buildBaseMsg(message);
				msgDest.setBelongUserId(message.getDestId());
				msgDest.setIsRead(checkMessageRead(message.getMsgId(), message.getDestId()));
				// 是否阅后即焚的消息
				if (Integer.parseInt(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
					msgDest.setIsSnapChat(1);
				}
				saveSingleList.add(msgDest);
			} else if (message.getFromType() == IMConstants.MSG_FROM_GROUP) {
				List<Map<String, Object>> members = groupService.getAllMemberFromCache(message.getDestId());
				for (Map<String, Object> member : members) {
					long memberId = Long.parseLong(member.getOrDefault("userId", 0).toString());
					if (memberId != 0L) {
						MessageObject msgMember = buildBaseMsg(message);
						msgMember.setIsRead(checkMessageRead(message.getMsgId(), memberId));
						msgMember.setBelongUserId(memberId);
						if (Integer.parseInt(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
							msgMember.setIsSnapChat(1);
							if (memberId == message.getFromId()) {
								msgMember.setIsDelete(1);
							}
						}
						saveSingleList.add(msgMember);
					}
				}
			}
		}
		if (saveSingleList.size() > 0) {
			log.info("实际存储聊天消息数量:{}", saveSingleList.size());
			saveDatabase(saveSingleList);
			return true;
		} else {
			return false;
		}
	}

	private boolean processSaveCloudSingleMessage(ImMessage message, long userId) {
		List<MessageObject> saveSingleList = new ArrayList<>();
		if (message != null && MessageUtils.messageSaveType(message.getMessageType())) {
			MessageObject msg = new MessageObject();
			msg.setExtra(message.getExtra());
			msg.setContent(message.getContent());
			msg.setDestId(message.getDestId());
			msg.setDevType(message.getDevType());
			msg.setFromId(message.getFromId());
			msg.setFromName(message.getFromName());
			msg.setFromType(message.getFromType());
			msg.setGeoId(message.getGeoId());
			msg.setImageIconUrl(message.getImageIconUrl());
			msg.setMessageType(message.getMessageType());
			msg.setMsgId(message.getMsgId());
			msg.setReadCount(0);
			msg.setReceiveTime(message.getReceiveTime());
			msg.setSendTime(message.getSendTime());
			msg.setStatus(message.getStatus());
			msg.setVersion(message.getVersion());
			msg.setIsDelete(0);
			msg.setIsFired(0);
			msg.setIsSnapChat(0);
			if (message.getFromType() == IMConstants.MSG_FROM_P2P) {
				msg.setIsRead(checkMessageRead(message.getMsgId(), message.getDestId()));
			} else if (message.getFromType() == IMConstants.MSG_FROM_GROUP) {
				msg.setIsRead(checkMessageRead(message.getMsgId(), userId));
			}
			msg.setBelongUserId(userId);
			if (userId != 0L) {
				Map<String, Object> extra = new HashMap<>();
				if (StringUtils.isNotBlank(message.getExtra())) {
					extra = JSONObject.parseObject(message.getExtra(), Map.class);
				}
				if (Integer.parseInt(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
					msg.setIsSnapChat(1);
					//  是开启了阅后即焚的消息
					if (msg.getIsRead() == 1 || message.getFromId() == userId) {
						msg.setIsDelete(1);
					}
				}
				//  信息保存
				if ((message.getMessageType() == 17 || message.getMessageType() == 18) && message.getFromType() == IMConstants.MSG_FROM_P2P) {
					MessageObject msgDest = new MessageObject();
					msgDest.setExtra(message.getExtra());
					msgDest.setContent(message.getContent());
					msgDest.setDestId(message.getDestId());
					msgDest.setDevType(message.getDevType());
					msgDest.setFromId(message.getFromId());
					msgDest.setFromName(message.getFromName());
					msgDest.setFromType(message.getFromType());
					msgDest.setGeoId(message.getGeoId());
					msgDest.setImageIconUrl(message.getImageIconUrl());
					msgDest.setMessageType(message.getMessageType());
					msgDest.setMsgId(message.getMsgId());
					msgDest.setReadCount(0);
					msgDest.setReceiveTime(message.getReceiveTime());
					msgDest.setSendTime(message.getSendTime());
					msgDest.setStatus(message.getStatus());
					msgDest.setVersion(message.getVersion());
					msgDest.setIsDelete(0);
					msgDest.setIsSnapChat(0);
					if (Integer.valueOf(extra.getOrDefault("isSnapChat", "0").toString()) == 1) {
						msgDest.setIsDelete(1);
					}
					msgDest.setIsFired(0);
					msgDest.setIsRead(checkMessageRead(message.getMsgId(), message.getDestId()));
					msgDest.setBelongUserId(message.getFromId());
					saveSingleList.add(msgDest);
				}
				saveSingleList.add(msg);
			}
		} else {
			log.info("消息已被删除");
		}
		if (saveSingleList.size() > 0) {
			saveDatabaseSingle(saveSingleList);
			saveSingleList.clear();
		}
		return true;
	}

	private Integer checkMessageRead(String msgId, Long userId) {
		int isRead = 0;
		String checkKey = msgId + "@" + userId;
		List<String> mList = bladeRedis.lRange("MessageCache:mlistread", 0, -1);
		if (mList != null && mList.size() > 0) {
			for (int i = mList.size() - 1; i >= 0; i--) {
				String cacheReadString = mList.get(i);
				String[] cacheReadArr = cacheReadString.split("@");
				if (cacheReadArr.length == 2) {
					if (checkKey.compareToIgnoreCase(cacheReadString) == 0) {
						isRead = 1;
						break;
					}
				} else {
					if (msgId.compareToIgnoreCase(cacheReadString) == 0) {
						isRead = 1;
						break;
					}
				}
			}
		}
		return isRead;
	}

	private void saveDatabase(List<MessageObject> saveList) {
		int batchSize = BATCH_SIZE;
		if (saveList.size() > 0) {
			int p;
			if (saveList.size() % batchSize == 0) {
				p = saveList.size() / batchSize;
			} else {
				p = saveList.size() / batchSize + 1;
			}
			List<MessageObject> saveTemp = new ArrayList<>();
			for (int k = 1; k <= p; k++) {
				long beginTime = System.currentTimeMillis();
				if (k == p) {
					for (int l = (k - 1) * batchSize; l < saveList.size(); l++) {
						saveTemp.add(saveList.get(l));
						if (l == saveList.size() - 1) {
							try {
								Collection<MessageObject> messageObjects = mongoTemplate.insertAll(saveTemp);
								log.info("存储消息数量:{}, 实际存储数量:{}", saveTemp.size(), messageObjects.size());
								messageRemediation(saveTemp, messageObjects);
								saveTemp.clear();
							} catch (DuplicateKeyException e) {
								log.error("批量插入主键冲突异常：{}", e.getMessage(), e);
							}
						}
					}
				} else {
					log.info("第" + k + "批插入开始");
					for (int l = (k - 1) * batchSize; l < k * batchSize; l++) {
						saveTemp.add(saveList.get(l));
						if (l == k * batchSize - 1) {
							try {
								Collection<MessageObject> messageObjects = mongoTemplate.insertAll(saveTemp);
								log.info("存储消息数量:{}, 实际存储数量:{}", saveTemp.size(), messageObjects.size());
								messageRemediation(saveTemp, messageObjects);
								saveTemp.clear();
							} catch (DuplicateKeyException e) {
								log.error("批量插入主键冲突异常：{}", e.getMessage(), e);
							}
						}
					}
				}
				log.info("第{}批插入结束,耗时：{}", k, System.currentTimeMillis() - beginTime);
			}
		}
	}

	private void saveDatabaseSingle(List<MessageObject> saveList) {
		int batchSize = BATCH_SIZE;
		if (saveList.size() > 0) {
			log.info("个人会话消息存储到MONGODB");
			int p = 0;
			if (saveList.size() % batchSize == 0) {
				p = saveList.size() / batchSize;
			} else {
				p = saveList.size() / batchSize + 1;
			}

			List<MessageObject> saveTemp = new ArrayList<MessageObject>();
			for (int k = 1; k <= p; k++) {
				if (k == p) {
					long begTime = System.currentTimeMillis();
					for (int l = (k - 1) * batchSize; l < saveList.size(); l++) {
						saveTemp.add(saveList.get(l));
						if (l == saveList.size() - 1) {
							try {
								Collection<MessageObject> messageObjects = mongoTemplate.insertAll(saveTemp);
								log.info("存储消息数量:{}, 实际存储数量:{}", saveTemp.size(), messageObjects.size());
								messageRemediation(saveTemp, messageObjects);
								saveTemp.clear();
							} catch (DuplicateKeyException e) {
								log.error("批量插入主键冲突异常：{}", e.getMessage(), e);
							}
						}
					}
					log.info("第{}批的{}条插入结束,耗时，{}", k, batchSize, System.currentTimeMillis() - begTime);
				} else {
					long begTime = System.currentTimeMillis();
					log.info("第{}批的10000条插入开始", k);
					for (int l = (k - 1) * batchSize; l < k * batchSize; l++) {
						saveTemp.add(saveList.get(l));
						if (l == k * batchSize - 1) {
							try {
								Collection<MessageObject> messageObjects = mongoTemplate.insertAll(saveTemp);
								log.info("存储消息数量:{}, 实际存储数量:{}", saveTemp.size(), messageObjects.size());
								messageRemediation(saveTemp, messageObjects);
								saveTemp.clear();
							} catch (DuplicateKeyException e) {
								log.error("批量插入主键冲突异常：{}", e.getMessage(), e);
							}

						}

					}
					log.info("第{}批的{}条插入结束,耗时，{}", k, batchSize, System.currentTimeMillis() - begTime);
				}
			}
		}
	}

	/**
	 * 消息補救
	 *
	 * @author Tyd
	 * @date 2020-10-28 17:39
	 */
	private void messageRemediation(List<MessageObject> sourceList, Collection<MessageObject> targetList) {
		try {
			if (sourceList.size() != targetList.size()) {
				List<Long> userIds = targetList.stream().map(MessageObject::getBelongUserId).collect(Collectors.toList());
				List<MessageObject> insertError = sourceList.stream().filter(source -> !userIds.contains(source.getBelongUserId())).collect(Collectors.toList());
				int size = insertError.size();
				log.info("消息插入补救数量：{}, 消息內容：{}", size, JSON.toJSONString(insertError));
				if (size > 0) {
					mongoTemplate.insertAll(insertError);
				}
			}
		} catch (DuplicateKeyException e) {
			log.error("批量插入主键冲突异常：" + e.getMessage(), e);
		}
	}

	/**
	 * 批量插入
	 *
	 * @author Tyd
	 * @date 2020-07-23 17:04
	 */
	public void batchInsert(List<MessageObject> saveList, int batchNum) {
		try {
			batchInsertTask.batchInsert(saveList, 1000);
		} catch (InterruptedException e) {
			log.error("批量插入异常：{}", e.getMessage(), e);
		}
	}

	private MessageObject buildBaseMsg(ImMessage message) {
		MessageObject msg = new MessageObject();
		msg.setExtra(message.getExtra());
		msg.setContent(message.getContent());
		msg.setDestId(message.getDestId());
		msg.setDevType(message.getDevType());
		msg.setFromId(message.getFromId());
		msg.setFromName(message.getFromName());
		msg.setFromType(message.getFromType());
		msg.setGeoId(message.getGeoId());
		msg.setImageIconUrl(message.getImageIconUrl());
		msg.setMessageType(message.getMessageType());
		msg.setMsgId(message.getMsgId());
		msg.setReadCount(0);
		msg.setSendTime(message.getSendTime());
		msg.setStatus(message.getStatus());
		msg.setVersion(message.getVersion());
		msg.setIsDelete(0);
		msg.setIsFired(0);
		msg.setIsSnapChat(0);
		return msg;
	}

	private void updateDatabase(List<String> readMsgIds) {
		if (readMsgIds.size() > 0) {
			int p = 0;
			if (readMsgIds.size() % 10000 == 0) {
				p = readMsgIds.size() / 10000;
			} else {
				p = readMsgIds.size() / 10000 + 1;
			}

			List<String> msgIds = new ArrayList<>();
			for (int k = 1; k <= p; k++) {
				if (k == p) {
					for (int l = (k - 1) * 10000; l < readMsgIds.size(); l++) {
						String msgId = readMsgIds.get(l);
						msgIds.add(msgId);
						if (l == readMsgIds.size() - 1) {
							Query query = Query.query(Criteria.where("msgId").in(msgIds));
							log.info("=======" + JSONObject.toJSONString(query));
							mongoTemplate.updateMulti(query, Update.update("isRead", 1).inc("readCount", 1), MessageObject.class);
							msgIds.clear();
						}
					}
					log.info("第{}批的10000条更新结束", k);
				} else {
					log.info("第{}批的10000条更新开始", k);
					for (int l = (k - 1) * 10000; l < k * 10000; l++) {
						String msgId = readMsgIds.get(l);
						msgIds.add(msgId);
						if (l == k * 10000 - 1) {
							mongoTemplate.updateMulti(Query.query(Criteria.where("msgId").in(msgIds)), Update.update("isRead", 1).inc("readCount", 1), MessageObject.class);
							msgIds.clear();
						}

					}
					log.info("第{}批的10000条更新结束", k);
				}
			}
		}
	}

	private void withdrawDatabase(List<String> readMsgIds) {
		if (readMsgIds.size() > 0) {
			int p = 0;
			if (readMsgIds.size() % 10000 == 0) {
				p = readMsgIds.size() / 10000;
			} else {
				p = readMsgIds.size() / 10000 + 1;
			}

			List<String> msgIds = new ArrayList<>();
			for (int k = 1; k <= p; k++) {
				if (k == p) {
					for (int l = (k - 1) * 10000; l < readMsgIds.size(); l++) {
						String msgId = readMsgIds.get(l);
						msgIds.add(msgId);
						if (l == readMsgIds.size() - 1) {
							mongoTemplate.updateMulti(Query.query(Criteria.where("msgId").in(msgIds)), Update.update("isDelete", 2), MessageObject.class);
							msgIds.clear();
						}
					}
					log.info("第{}批撤回结束", k);
				} else {
					log.info("第" + k + "批撤回开始");
					for (int l = (k - 1) * 10000; l < k * 10000; l++) {
						String msgId = readMsgIds.get(l);
						msgIds.add(msgId);
						if (l == k * 10000 - 1) {
							mongoTemplate.updateMulti(Query.query(Criteria.where("msgId").in(msgIds)), Update.update("isDelete", 2), MessageObject.class);
							msgIds.clear();
						}

					}
					log.info("第{}批撤回结束", k);
				}
			}
		}
	}
}
