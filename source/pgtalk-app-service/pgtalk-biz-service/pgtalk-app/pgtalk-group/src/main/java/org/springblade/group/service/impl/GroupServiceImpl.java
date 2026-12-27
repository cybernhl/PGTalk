package org.springblade.group.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.common.utils.UserIdUtil;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.group.cache.GroupMemberCacheManager;
import org.springblade.group.model.constants.GroupConstants;
import org.springblade.group.service.*;
import org.springblade.group.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.group.entity.*;
import org.springblade.im.mapper.GroupMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.time.LocalDateTime;
import java.util.*;

/**
 * <p>
 * 群组 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
@Slf4j
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group> implements GroupService {

	@Autowired
	private GroupMemberService groupMemberService;

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private MessageFactory factory;

	@Autowired
	private IAppUserClient appUserClient;

	@Autowired
	private GroupMemberLogService groupMemberLogService;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private GroupTransLogService groupTransLogService;

	@Autowired
	private GroupMemberCacheManager groupMemberCacheManager;

	@Autowired
	private GroupBlacklistService groupBlacklistService;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private MsgManager msgManager;

	@Autowired
	private GroupExtendService groupExtendService;

	@Autowired
	private IGroupRequestService groupRequestService;

	@Override
	public List<Map<String, Object>> getAllMember(long groupId) {
		String cacheKey = "GroupMemberCache:" + groupId;
		List<Map<String, Object>> list = new ArrayList<>();
		Map<String, String> memberCache = groupMemberCacheManager.getAllGroupMember(groupId);
		if (memberCache != null && memberCache.size() > 0) {
			//遍历map中的值
			for (Map.Entry<String, String> entry : memberCache.entrySet()) {
				String mapKey = entry.getKey();
				String mapValue = entry.getValue();
				if (StringUtils.isBlank(mapValue) || mapValue.equals("null")) {
					log.info("查询群组" + groupId + " key" + mapKey + " val" + mapValue);
					updateGroupMemberCache(groupId, Long.parseLong(mapKey));
					mapValue = bladeStringRedis.hGet(cacheKey, mapKey);
				}
				Map<String, Object> memberInfo = JSONObject.parseObject(mapValue, Map.class);
				if (Objects.nonNull(memberInfo) && memberInfo.get("userId") == null) {
					log.info("查询群组" + groupId + " key" + mapKey + " val" + mapValue);
					updateGroupMemberCache(groupId, Long.parseLong(mapKey));
					mapValue = bladeStringRedis.hGet(cacheKey, mapKey);
					memberInfo = JSONObject.parseObject(mapValue, Map.class);
				}
				list.add(memberInfo);
			}
			return list;
		} else {
			list = baseMapper.getAllMemberInfo(groupId);
			// 添加缓存数据
			if (list != null) {
				for (Map<String, Object> map : list) {
					if (map.get("userId") != null) {
						groupMemberCacheManager.addGroupMember(groupId, Long.parseLong(map.get("userId").toString()), map);
					}
				}
			}
		}
		groupMemberCacheManager.expireGroupMemberCache(groupId, 86400);
		return list;
	}

	@Override
	public Integer getAllMemberSize(long groupId) {
		int count = groupMemberCacheManager.getGroupMemberSize(groupId);
		if (count > 0) {
			return count;
		} else {
			count = groupMemberService.lambdaQuery().eq(GroupMember::getIsAccept, IsEnable.enabled.getCode()).eq(GroupMember::getGroupId, groupId).count();
		}
		return count;
	}

	/**
	 * 更新群成员缓存
	 *
	 * @param groupId
	 * @param userId
	 */
	@Override
	public void updateGroupMemberCache(long groupId, long userId) {
		Map<String, Object> memberInfo = baseMapper.getGroupMemberInfo(groupId, userId);
		groupMemberCacheManager.removeGroupMemberCache(groupId, userId);
		Map<String, String> memberCache = groupMemberCacheManager.getAllGroupMember(groupId);
		if (memberCache != null && memberCache.size() > 0) {
			groupMemberCacheManager.addGroupMember(groupId, userId, memberInfo);
		}
	}

	/**
	 * 邀请其它成员加入群
	 *
	 * @param inviteIds 邀請id
	 * @param groupId
	 * @param userId
	 */
	@Override
	public Result<Map<String, Object>> inviteJoinGroup(String inviteIds, long groupId, long userId) {
		//從數據庫獲取接受組員信息
		Map<String, Object> memberUser = groupMemberService.getAcceptGroupMemberInfoFromDatabase(groupId, userId);
		if (memberUser != null) {
			Group group = getById(groupId);
			int role = Integer.parseInt(memberUser.get("role") != null ? memberUser.get("role").toString() : "3");
			if (role == 1 || role == 2 || group.getInviteAuth() == 0) {
				// 管理员邀请直接加入群组
				Long[] userIds = UserIdUtil.splitLong(inviteIds);
				Result checkGroupLimit = checkGroupLimit(groupId, userIds.length);
				if (!checkGroupLimit.isSuccess()) {
					return checkGroupLimit;
				}
				Map<String, Object> groupMember;
				for (long memberId : userIds) {
					//獲取群信息
					groupMember = getGroupInfo(groupId, memberId);
					if (Objects.nonNull(groupMember)) {
						continue;
					}
					GroupBlacklist groupBlacklist = groupBlacklistService.getGroupBlacklist(groupId, userId);
					if (groupBlacklist != null) {
						log.warn("群组黑名单：{}", groupBlacklist);
						continue;
					}
					groupMemberService.deleteGroupMember(groupId, memberId);
					GroupMember member = new GroupMember();
					member.setCreateTime(System.currentTimeMillis());
					member.setCreatorId(userId);
					member.setUserId(memberId);
					member.setRole(3);
					member.setIsAccept(1);
					member.setGroupId(groupId);
					member.setReceiveTip(1);
					groupMemberService.save(member);
					try {
						// 更新群称员加群方式
						groupMemberService.updateGroupMemberJoinTypeFromDatabase(memberId, groupId, 0);
					} catch (Exception e) {
						log.error(e.getMessage(), e);
					}
					groupMemberService.addGroupMemberCache(groupId, member, 0);
					//通知被邀请人
					ImUser user = PGTalkUserCache.getImUser(memberId);
					ImMessage msg = factory.inviteGroupNotice(memberId, groupId, userId, user, group.getName());
					producerManger.sendForwardAndStoreMsg(msg, memberId);
					//通知其它成员
					ImMessage joinMsg = factory.joinedGroupNotice(memberId, groupId, user);
					producerManger.sendForwardAndStoreMsg(joinMsg, groupId, IMConstants.MSG_FROM_GROUP);
					//	发送欢迎信息
					sendGroupWelcome(groupId, user);
					groupMemberLogService.createGroupMemberLog(memberId, groupId, userId, 0, 0);
				}
				groupMemberService.updateGroupHeadDelay(groupId);
			} else {
				// 普通成员邀请
				return inviteGroup(inviteIds, groupId, userId);
			}
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}


	/**
	 * 群组聊天机器人发送群组欢迎语
	 *
	 * @param groupId
	 * @param user
	 */
	@Override
	public void sendGroupWelcome(Long groupId, ImUser user) {
		Group group = getById(groupId);
		if (group != null) {
			if (StringUtils.isNotBlank(group.getWelcome()) && group.getIsset() == 1) {
				Long robotId = Func.toLong(ParamCache.getValue(SysConfigEnum.机器人ID.getCode()), 0);
				if (robotId == 0) {
					return;
				}
				ImUser robot = PGTalkUserCache.getImUser(robotId);
				if (user != null && robot != null) {
					String msg = URLDecoder.decode(group.getWelcome()).replaceAll("\\*\\*\\*", user.getNickName()).replaceAll("\\#\\#\\#", group.getName());
					ImMessage message = new ImMessage();
					message.setContent(Func.toJson(Kv.create().set("msgString", msg)));
					message.setDestId(groupId);
					message.setDevType(3);
					message.setFromId(robot.getId());
					message.setFromName(robot.getNickName());
					message.setFromType(IMConstants.MSG_FROM_GROUP);
					message.setImageIconUrl(robot.getHeadUrl());
					message.setMessageType(IMConstants.MSG_TYPE_EMOJI_YUN);
					message.setMsgId(StringUtil.randomUUID());
					message.setSendTime(System.currentTimeMillis());
					//	发送给其它成员
					log.info("推送通知：====" + JSONObject.toJSONString(message));
					producerManger.sendForwardAndStoreMsg(message, robot.getId(), IMConstants.MSG_FROM_GROUP);
				}
			}
		}
	}

	@Override
	public Map<String, Object> getGroupInfo(Long userId, Long groupId) {
		Map<String, Object> groupInfo;

		GroupMember memberInfo = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, userId);
		if (memberInfo != null && memberInfo.getId() != null) {
			groupInfo = baseMapper.selectGroupInfo(userId, groupId);
			groupInfo.put("isMember", 1);
		} else {
			groupInfo = this.getMap(Wrappers.<Group>lambdaQuery().eq(Group::getId, groupId));
			if (groupInfo == null) {
				return null;
			}
			groupInfo.put("receiveTip", 0);
			groupInfo.put("markName", "");
			groupInfo.put("silence", 1);
			groupInfo.put("bgurl", 0);
			groupInfo.put("role", 0);
			groupInfo.put("isMember", 0);
		}
		Map<String, Object> cacheMember = groupMemberService.getGroupMember(groupId, userId);
		if (cacheMember != null) {
			groupInfo.put("role", cacheMember.getOrDefault("role", "0"));
			groupInfo.put("markName", cacheMember.getOrDefault("markName", ""));
			groupInfo.put("silence", cacheMember.getOrDefault("silence", "0"));
			groupInfo.put("receiveTip", cacheMember.getOrDefault("receiveTip", "0"));
			groupInfo.put("isMember", 1);
		}
		List<Map<String, Object>> members = getAllMember(groupId);
		groupInfo.put("memCount", members == null ? 0 : members.size());
		return groupInfo;
	}

	/**
	 * 校验群组人数上限
	 *
	 * @param groupId
	 * @param addNum
	 * @return
	 */
	@Override
	public Result checkGroupLimit(long groupId, int addNum) {
		Integer currentNum = groupMemberService.sumGroupMemberNum(groupId);
		Integer groupLimit = getGroupLimit();
		if (currentNum >= groupLimit) {
			// 群人数到达上限
			return Result.createFail(TipConstant.GROUP_MEMBER_LIMIT);
		}
		if (currentNum + addNum > groupLimit) {
			return Result.createFail(TipConstant.GROUP_MEMBER_LIMIT);
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	public Integer getGroupLimit() {
		return Func.toInt(ParamCache.getValue(SysConfigEnum.群组人数上限.getCode()), 500);
	}

	/**
	 * 发送邀请入群消息
	 *
	 * @param inviteIds
	 * @param groupId
	 * @param user
	 * @return
	 */
	@Override
	public Result sendInviteGroupMessage(String inviteIds, long groupId, ImUser user) {
		List<Long> userIds = Func.toLongList(inviteIds);
		Result checkGroupLimit = checkGroupLimit(groupId, userIds.size());
		if (!checkGroupLimit.isSuccess()) {
			return checkGroupLimit;
		}
		Group group = getById(groupId);
		List<Map<String, Object>> allMembers = this.getAllMember(groupId);
		Map<String, Object> map = Maps.newHashMap();
		map.put("groupId", group.getId());
		map.put("groupMemberCount", allMembers.size());
		map.put("groupName", group.getName());
		map.put("groupIcon", group.getHeadUrl());
		map.put("groupInviterId", user.getId());
		map.put("groupInviterName", user.getName());
		String content = JSONObject.toJSONString(map);
		List<Long> groupBlackList = groupBlacklistService.getGroupBlackList(groupId, userIds);
		List<Long> acceptGroupMemberList = groupMemberService.getAcceptGroupMemberList(groupId, userIds);
		List<Long> groupRequestList = groupRequestService.getGroupRequestList(groupId, user.getId(), userIds);
		LocalDateTime now = LocalDateTime.now();
		List<GroupRequest> list = new ArrayList<>();
		GroupRequest groupRequest = null;
		for (Long userId : userIds) {
			if (groupBlackList.contains(userId)) {
				continue;
			}
			if (acceptGroupMemberList.contains(userId)) {
				continue;
			}
			if (groupRequestList.contains(userId)) {
				continue;
			}
			ImMessage message = factory.inviteGroupNotice(user, userId, content);
			producerManger.sendForwardAndStoreMsg(message, userId);
			groupRequest = new GroupRequest().setGroupId(groupId).setUserId(user.getId()).setFriendId(userId).setCreateTime(now).setApplyMsg(Func.toJson(message));
			list.add(groupRequest);
		}
		if (list.size() > 0) {
			groupRequestService.saveBatch(list);
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	/**
	 * 邀请入群审核
	 *
	 * @param inviteIds
	 * @param groupId
	 * @param userId
	 */
	private Result inviteGroup(String inviteIds, long groupId, long userId) {
		Long[] userIds = UserIdUtil.splitLong(inviteIds);
		Result checkGroupLimit = checkGroupLimit(groupId, userIds.length);
		if (!checkGroupLimit.isSuccess()) {
			return checkGroupLimit;
		}
		Group group = getById(groupId);
		GroupMember member;
		for (long memberId : userIds) {
			member = groupMemberService.getGroupMemberFromDatabase(groupId, memberId);
			if (Objects.nonNull(member)) {
				continue;
			}
			ImUser user = PGTalkUserCache.getImUser(memberId);

			member = new GroupMember();
			member.setCreateTime(System.currentTimeMillis());
			member.setCreatorId(userId);
			member.setUserId(memberId);
			member.setRole(3);
			member.setIsAccept(0);
			member.setGroupId(groupId);
			member.setReceiveTip(1);
			groupMemberService.save(member);

			GroupBlacklist groupBlacklist = groupBlacklistService.getGroupBlacklist(groupId, memberId);
			if (groupBlacklist == null) {
				//通知群主和管理员有人申请加群
				List<Map<String, Object>> allMembers = this.getAllMember(groupId);
				for (Map<String, Object> users : allMembers) {
					long noticeUserId = Long.parseLong(users.get("userId").toString());
					int role = Integer.parseInt(users.get("role").toString());
					if (role == 1 || role == 2) {
						HashMap<String, Object> content = new HashMap<>();
						content.put("groupId", group.getId());
						content.put("groupName", group.getName());
						content.put("question", group.getQuestion());
						content.put("answer", group.getAnswer());
						content.put("userAnswer", "");
						ImMessage msg = factory.modifyGroupNoticeCommon(memberId, group.getId(), JSON.toJSONString(content), IMConstants.MESSAGE_GROUP_ADD_APPLY, user);
						producerManger.sendForwardAndStoreMsg(msg, noticeUserId);
					}
				}
			} else {
				log.warn("群组黑名单：{}", groupBlacklist);
			}

		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	/**
	 * 创建群组
	 *
	 * @author Tyd
	 * @date 2020-11-09 10:02
	 */
	@Override
	public Result<Map<String, Object>> createGroup(ImUser user, String name, String ids, String headUrl) {
		Long[] memberIds = UserIdUtil.splitLong(ids);
		Integer groupLimit = getGroupLimit();
		if (memberIds.length + 1 > groupLimit) {
			return Result.createFailI18n(TipConstant.CREATE_GROUP_MEMBER_LIMIT, groupLimit);
		}
		if (name != null && user != null) {
			Group group = new Group();
			group.setName(name);
			Long userId = user.getId();
			group.setCreaterId(userId);
			group.setCreateTime(System.currentTimeMillis());
			this.save(group);
			// 添加群主到成员
			GroupMember member = new GroupMember();
			member.setCreateTime(System.currentTimeMillis());
			member.setCreatorId(userId);
			member.setGroupId(group.getId());
			member.setRole(1);
			member.setUserId(userId);
			member.setIsAccept(1);
			member.setReceiveTip(1);
			groupMemberService.save(member);
			// 防止数据库更新慢添加成员信息
			groupMemberService.addGroupMemberCache(group.getId(), member, 0);
			for (long memberId : memberIds) {
				if (memberId == userId) {
					continue;
				}
				GroupMember members = new GroupMember();
				members.setCreateTime(System.currentTimeMillis());
				members.setCreatorId(userId);
				members.setGroupId(group.getId());
				members.setRole(3);
				members.setUserId(memberId);
				members.setIsAccept(1);
				members.setReceiveTip(1);
				groupMemberService.save(members);
				// 防止数据库更新慢添加成员信息
				groupMemberService.addGroupMemberCache(group.getId(), members, 0);
			}
			List<Map<String, Object>> allMembers = getAllMember(group.getId());
			for (Map<String, Object> map2 : allMembers) {
				long memberId = Long.parseLong(map2.getOrDefault("userId", "0").toString());
				if (map2.get("userId") != null && (memberId != 0L)) {
					ImUser imUser = PGTalkUserCache.getImUser(memberId);
					ImMessage msg = factory.inviteGroupNotice(memberId, group.getId(), userId, imUser, name);
					producerManger.sendForwardAndStoreMsg(msg, memberId);
				}
			}

			asyncTaskExecutor.execute(() -> {
				try {
					// 等待1秒后推送,防止App未处理完成
					Thread.sleep(1000L);
					String avatar = Func.isNotBlank(headUrl) ? headUrl : ParamCache.getValue(SysConfigEnum.默認群組頭像.getCode());
					if (Func.isBlank(avatar)) {
						groupMemberService.updateGroupHeadDelay(group.getId());
					} else {
						updateGroupHeadFromDatabase(group.getId(), avatar);
						sendNoticeToMembers(user, group.getId(), avatar, IMConstants.MSG_TYPE_CHANGE_GROUP_HEAD);
					}
					Long robotId = groupMemberService.getRobotId();
					ImUser robot = PGTalkUserCache.getImUser(robotId);
					if (Objects.isNull(robot)) {
						return;
					}
					ImMessage msg1 = factory.createGroupSuccessNotice(robot, group.getId());
					producerManger.sendForwardAndStoreMsg(msg1, robot.getId(), IMConstants.MSG_FROM_GROUP);
				} catch (Exception e) {
					log.error(e.getMessage(), e);
				}
			});
			Map<String, Object> map = baseMapper.selectGroupAndUserInfo(userId, group.getId());
			return Result.createSuccessData(map);
		} else {
			return Result.createFail(TipConstant.PARAMS_EMPTY);
		}
	}

	@Override
	public boolean updateGroup(long userId, long groupId, String name) {
		boolean success = false;
		Group group = getById(groupId);
		if (group != null) {
			group.setName(name);
			success = this.updateById(group);
			//通知群成员， 群名称被修改
			ImUser user = PGTalkUserCache.getImUser(userId);
			ImMessage msg = factory.modifyGroupNotice(userId, groupId, name, user);
			producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
		}
		return success;
	}

	@Override
	public boolean updateGroupInivteAuth(long userId, long groupId, Integer opt) {
		return update(new Group().setInviteAuth(opt), new QueryWrapper<>(new Group().setId(groupId)));
	}

	public boolean updateGroupMemViewStatusFromDatabase(long groupId, Integer opt) {
		int row = baseMapper.update(new Group().setMemViewStatus(opt), new QueryWrapper<>(new Group().setId(groupId)));
		return row != 0;
	}

	public boolean updateGroupSnapchatFromDatabase(long groupId, Integer opt) {
		int row = baseMapper.update(new Group().setSnapchat(opt), new QueryWrapper<>(new Group().setId(groupId)));
		return row != 0;
	}

	public boolean updateGroupMsgTopFromDatabase(long groupId, int opt) {
		int row = baseMapper.update(new Group().setMsgTop(opt), new QueryWrapper<>(new Group().setId(groupId)));
		return row != 0;
	}

	@Override
	public boolean updateGroupMemViewStatus(ImUser user, long groupId, Integer opt) {
		boolean success = updateGroupMemViewStatusFromDatabase(groupId, opt);
		if (success) {
			Group group = getById(groupId);
			List<Map<String, Object>> members = getAllMember(groupId);
			long memberId = 0L;
			HashMap<String, Object> content = new HashMap<>();
			content.put("groupId", group.getId());
			content.put("groupName", group.getName());
			content.put("adminId", user.getId());
			content.put("adminName", user.getName());
			content.put("memViewStatus", opt);
			ImMessage message = factory.modifyGroupNoticeCommon(user.getId(), groupId, JSONObject.toJSONString(content), IMConstants.MSG_OF_GROUP_HASVIEW, user);
			for (Map<String, Object> map : members) {
				memberId = Long.parseLong(map.getOrDefault("userId", "0").toString());
				if (memberId > 0L) {
					producerManger.sendForwardAndStoreMsg(message, memberId);
				}
			}
		}
		return success;
	}

	@Override
	public boolean updateGroupSnapchat(ImUser user, long groupId, Integer opt) {
		boolean success = updateGroupSnapchatFromDatabase(groupId, opt);
		if (success) {
			Group group = getById(groupId);
			List<Map<String, Object>> members = getAllMember(groupId);
			long memberId = 0L;
			HashMap<String, Object> content = new HashMap<>();
			content.put("groupId", group.getId());
			content.put("groupName", group.getName());
			content.put("adminId", user.getId());
			content.put("adminName", user.getName());
			content.put("snapchat", opt);
			ImMessage message = factory.modifyGroupNoticeCommon(user.getId(), groupId, JSONObject.toJSONString(content), IMConstants.MSG_OF_GROUP_SNAPCHAT, user);
			for (Map<String, Object> map : members) {
				memberId = Long.parseLong(map.getOrDefault("userId", "0").toString());
				if (memberId > 0L) {
					producerManger.sendForwardAndStoreMsg(message, memberId);
				}
			}
		}
		return success;
	}

	@Override
	public boolean updateGroupMsgTop(ImUser user, long groupId, int opt) {
		Group group = getById(groupId);
		boolean success = updateGroupMsgTopFromDatabase(groupId, opt);
		if (success) {
			HashMap<String, Object> content = new HashMap<>();
			content.put("groupId", group.getId());
			content.put("groupName", group.getName());
			content.put("msgTop", opt);
			content.put("adminId", user.getId());
			content.put("adminName", user.getName());
			List<Map<String, Object>> list = this.getAllMember(groupId);
			for (Map<String, Object> map : list) {
				// 开始发送验证成功通知
				long destId = map.get("userId") != null ? Long.parseLong(map.get("userId").toString()) : 0L;
				if (opt == 0) {
					content.put("silenceTime", map.get("silence") == null ? 0L : map.get("silence").toString());
				}
				if (destId == 0) {
					// 去除非法和群主通知
					continue;
				} else {
					ImMessage msg = factory.modifyGroupNoticeCommon(user.getId(), group.getId(), JSON.toJSONString(content), IMConstants.MESSAGE_GROUP_OWNER_MSG_TOP, user);
					producerManger.sendForwardAndStoreMsg(msg, destId);
				}
			}
		}
		return success;
	}

	/**
	 * 退出群
	 *
	 * @param groupId
	 * @param user
	 */
	@Override
	@Transactional
	public Result updateQuitGroup(long groupId, ImUser user, Integer black) {
		Group group = getById(groupId);
		if (Objects.isNull(group)) {
			return Result.createFail(TipConstant.GROUP_NOT_EXIT);
		}
		groupMemberService.deleteGroupMember(groupId, user.getId());
		ImMessage message = factory.quitGroupNotice(user.getId(), groupId, user);
		producerManger.sendForwardAndStoreMsg(message, groupId, IMConstants.MSG_FROM_GROUP);
		groupMemberCacheManager.removeGroupMemberCache(groupId, user.getId());
		groupMemberLogService.createGroupMemberLog(user.getId(), groupId, 0L, 1, 0);
		if (black != null && black == 1) {
			groupBlacklistService.saveBlacklist(groupId, user.getId());
		}
		// 清空离线会话
		msgManager.cleanSession(user.getId(), groupId, IMConstants.MSG_FROM_GROUP);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Override
	public boolean sendNoticeToMembers(ImUser user, long groupId, String content, Integer msgType) {
		Group group = getById(groupId);
		if (group != null) {
			//通知为群组成员发送通知
			ImMessage msg = factory.modifyGroupNoticeCommon(user.getId(), groupId, content, msgType, user);
			producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
			return true;
		}
		return false;
	}

	@Override
	public int updateGroupHeadFromDatabase(Long groupId, String url) {
		return baseMapper.update(new Group().setHeadUrl(url), new QueryWrapper<>(new Group().setId(groupId)));
	}

	/**
	 * 更新加群权限
	 *
	 * @param groupId
	 * @param status
	 */
	@Override
	public Integer updateGroupJoinStatusFromDatabase(long groupId, int status, String question, String answer, BigDecimal fee) {
		return baseMapper.update(new Group().setJoinStatus(status).setQuestion(question).setAnswer(answer).setFee(fee), new QueryWrapper<>(new Group().setId(groupId)));
	}

	@Override
	public Result updateGroupDescriptions(long userId, long groupId, String descriptions) {
		Group group = getById(groupId);
		if (group != null) {
			GroupMember mem = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
			Integer role = mem.getRole();
			if (role != 1) {
				return Result.createSimpleSuccess(GroupConstants.RESPONSE_GROUP_2001, TipConstant.NOT_ALLOW);
			}
			group.setDescriptions(descriptions);
			this.updateById(group);
			//通知群成员， 群简介被修改
			HashMap<String, Object> content = new HashMap<>();
			content.put("descriptions", descriptions);
			ImUser user = PGTalkUserCache.getImUser(userId);
			ImMessage msg = factory.modifyGroupNoticeCommon(userId, groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_BRIFE, user);
			producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
			return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
		}
		return Result.createSimpleSuccess(GroupConstants.RESPONSE_GROUP_2000, TipConstant.GROUP_INFO_ERROR);
	}

	/**
	 * 申请加入群
	 *
	 * @param user
	 * @param destId
	 * @param answer
	 */
	@Override
	public int requestGroupJoinWithQuestion(ImUser user, long destId, String answer) {
		Group group = getById(destId);
		Result checkGroupLimit = checkGroupLimit(destId, 1);
		if (!checkGroupLimit.isSuccess()) {
			return 5;
		}
		GroupMember groupMember = groupMemberService.getGroupMemberFromDatabase(destId, user.getId());
		if (Objects.nonNull(groupMember)) {
			if (groupMember.getIsAccept() == 1) {
				return 6;
			}
			if (groupMember.getIsAccept() == 0) {
				return 7;
			}
		}
		// 删除重复记录
		groupMemberService.deleteGroupMember(destId, user.getId());
		//	群人数校验完成
		GroupMember member = new GroupMember();
		member.setCreateTime(System.currentTimeMillis());
		member.setCreatorId(user.getId());
		member.setUserId(user.getId());
		member.setRole(3);
		member.setIsAccept(1);
		member.setGroupId(destId);
		member.setReceiveTip(1);
		if (group.getJoinStatus() == 4) {
			member.setIsAccept(1);
		}
		if (group.getJoinStatus() == 1 || group.getJoinStatus() == 2) {
			member.setIsAccept(0);
		}
		if ((group.getJoinStatus() == 1 || group.getJoinStatus() == 2) && (StringUtils.isBlank(answer))) {
			//  验证消息不能为空
			return 1;
		}
		if (group.getJoinStatus() == 3 && (!answer.equals(group.getAnswer()))) {
			//  加群问题答案不正确
			return 2;
		}
		if (group.getJoinStatus() == 5) {
			//  不允许主动加入群组
			return 3;
		}
		if (group.getJoinStatus() == 6) {
			//  没有付费
			return 4;
		}
		groupMemberService.save(member);
		//	加入群组后
		if (member.getIsAccept() == 1) {
			// 更新加群方式
			Integer joinType = groupMemberCacheManager.getGroupJoinType(user.getId(), destId);
			if (joinType != null && (joinType == 0 || joinType == 1 || joinType == 2)) {
				groupMemberLogService.createGroupMemberLog(user.getId(), destId, 0L, 0, joinType);
			}
			this.updateGroupJoinType(user.getId(), destId);
			// 防止数据库更新慢添加成员信息
			groupMemberService.addGroupMemberCache(destId, member, 1);
			// 通知申请人
			groupExtendService.sendApplyUserJoinGroupSuccessNotice(user, destId, user.getId(), group.getName());
			//通知群成员
			ImMessage msg = factory.joinedGroupNotice(user.getId(), destId, user);
			producerManger.sendForwardAndStoreMsg(msg, destId, IMConstants.MSG_FROM_GROUP);
			groupMemberService.updateGroupHeadDelay(destId);

			// 移除群邀請記錄
			groupRequestService.deleteGroupRequest(destId, user.getId());

			// 发送机器人欢迎信息
			try {
				sendGroupWelcome(destId, user);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
			}
		}
		if (member.getIsAccept() == 0) {
			List<Map<String, Object>> groupMembers = this.getAllMember(destId);
			//通知群主 和 管理员 有人申请加群
			for (Map<String, Object> users : groupMembers) {
				long noticeUserId = Long.parseLong(users.get("userId").toString());
				int role = Integer.parseInt(users.get("role").toString());
				if (role == 1 || role == 2) {
					HashMap<String, Object> content = new HashMap<>();
					content.put("groupId", group.getId());
					content.put("groupName", group.getName());
					content.put("question", group.getQuestion());
					content.put("answer", group.getAnswer());
					content.put("userAnswer", answer);
					ImMessage msg = factory.modifyGroupNoticeCommon(user.getId(), group.getId(), JSON.toJSONString(content), IMConstants.MESSAGE_GROUP_ADD_APPLY, user
					);
					producerManger.sendForwardAndStoreMsg(msg, noticeUserId);
				}
			}
		}
		// 若是主动进入黑名单群,则移除黑名单记录
		groupBlacklistService.removeBlacklist(group.getId(), user.getId());
		return 0;
	}

	/**
	 * 更新群加群方式
	 *
	 * @param userId
	 * @param groupId
	 */
	@Override
	public void updateGroupJoinType(Long userId, Long groupId) {
		Integer joinType = groupMemberCacheManager.getGroupJoinType(groupId, userId);
		if (joinType != null && (joinType == 0 || joinType == 1 || joinType == 2)) {
			groupMemberCacheManager.deleteGroupJoinType(userId, groupId);
			groupMemberService.updateGroupMemberJoinTypeFromDatabase(userId, groupId, joinType);
		}
	}

	@Override
	@GlobalTransactional
	public Result payForGroupJoin(ImUser user, Long groupId, String pwd) {
		long userId = user.getId();
		Group group = getById(groupId);
		if (group == null) {
			return Result.createFail(TipConstant.GROUP_NOT_EXIT);
		}
		R validatePayPwd = appUserClient.validatePayPwd(userId, pwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		if (!financeClient.validateBalance(userId, group.getFee()).getData()) {
			return Result.createSimpleSuccess(3, TipConstant.BALANCE_NOT_ENOUGH);
		}
		//  开始加群
		Result checkGroupLimit = checkGroupLimit(groupId, 1);
		if (!checkGroupLimit.isSuccess()) {
			return checkGroupLimit;
		}
		// 删除重复记录
		groupMemberService.deleteGroupMember(groupId, userId);

		//	群人数校验完成
		GroupMember member = new GroupMember();
		member.setCreateTime(System.currentTimeMillis());
		member.setCreatorId(userId);
		member.setUserId(userId);
		member.setRole(3);
		member.setIsAccept(1);
		member.setGroupId(groupId);
		member.setReceiveTip(1);
		groupMemberService.save(member);
		// 更新加群方式
		this.updateGroupJoinType(userId, groupId);

		R paidJoinGroup = financeClient.paidJoinGroup(userId, group.getCreaterId(), groupId, group.getFee());
		if (!paidJoinGroup.isSuccess()) {
			log.error("付费入群异常====={}", paidJoinGroup.getMsg());
			throw new ServiceException(paidJoinGroup.getMsg());
		}

		groupMemberService.addGroupMemberCache(groupId, member, 0);
		// 更新缓存
		groupMemberService.updateGroupHeadDelay(groupId);
		// 通知申请人
		groupExtendService.sendApplyUserJoinGroupSuccessNotice(user, groupId, user.getId(), group.getName());
		//通知群成员
		ImMessage msg = factory.joinedGroupNotice(userId, groupId, user);
		producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
		// 发送机器人欢迎信息
		sendGroupWelcome(groupId, user);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	/**
	 * 主动申请加入群（目前自动加入）
	 *
	 * @param user
	 * @param destId
	 */
	@Override
	public Result requestGroupJoin(ImUser user, long destId) {
		Result checkGroupLimit = checkGroupLimit(destId, 1);
		if (!checkGroupLimit.isSuccess()) {
			return checkGroupLimit;
		}
		Group group = getById(destId);
		//刪除群成員
		groupMemberService.deleteGroupMember(group.getId(), user.getId());
		//從數據庫中獲取群員信息
		GroupMember groupMember = groupMemberService.getGroupMemberFromDatabase(destId, user.getId());
		if (Objects.nonNull(groupMember)) {
			return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
		}
		//查看黑名單
		GroupBlacklist groupBlacklist = groupBlacklistService.getGroupBlacklist(group.getId(), user.getId());
		if (groupBlacklist != null) {
			log.warn("群组黑名单：{}", groupBlacklist);
			return Result.createFail(TipConstant.GROUP_BLACK_LIST);
		}
		GroupMember member = new GroupMember();
		member.setCreateTime(System.currentTimeMillis());
		member.setCreatorId(user.getId());
		member.setUserId(user.getId());
		member.setRole(3);
		member.setIsAccept(1);
		member.setGroupId(destId);
		member.setReceiveTip(1);
		groupMemberService.save(member);
		//添加群组成员缓存
		groupMemberService.addGroupMemberCache(destId, member, 0);
		//延遲生成頭像
		groupMemberService.updateGroupHeadDelay(destId);
		// 添加扫码加群日志
		groupMemberLogService.createGroupMemberLog(user.getId(), destId, 0L, 0, 2);
		//通知群成员
		ImMessage msg = factory.joinedGroupNotice(user.getId(), destId, user);
		producerManger.sendForwardAndStoreMsg(msg, destId, IMConstants.MSG_FROM_GROUP);
		return Result.createSuccessData(group);
	}

	@Override
	public Result dismissGroup(ImUser user, long groupId) {
		Group group = getById(groupId);
		if (group != null) {
			GroupMember member = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, user.getId());
			if (member != null) {
				int role = member.getRole() != null ? member.getRole() : 3;
				if (role != 1) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				//通知为群组成员发送通知
				List<Map<String, Object>> members = this.getAllMember(groupId);
				removeById(groupId);
				groupMemberService.deleteAllGroupMemberFromDatabase(groupId);
				HashMap<String, Object> content = new HashMap<>();
				content.put("groupId", groupId);
				content.put("groupName", group.getName());
				content.put("destId", user.getId());
				ImMessage msg = factory.modifyGroupNoticeCommon(user.getId(), groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_DISMISS, user);
				producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);

				// 清空离线会话
				for (Map<String, Object> mem : members) {
					if (Long.parseLong(mem.get("userId").toString()) != 0L) {
						msgManager.cleanSession(Long.parseLong(mem.get("userId").toString()), groupId, IMConstants.MSG_FROM_GROUP);
					}
				}
				groupMemberService.updateGroupHeadDelay(groupId);
				// 延迟清除缓存
				groupMemberCacheManager.expireGroupMemberCache(groupId, 300);
				return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
			}
			return Result.createFail(TipConstant.NOT_IN_GROUP);
		}
		return Result.createFail(TipConstant.GROUP_DISMISS);
	}

	@Override
	public Result transGroupRequest(ImUser user, long groupId, long destId) {
		Group group = getById(groupId);
		if (group != null) {
			if (user.getId() == destId) {
				return Result.createFail(TipConstant.TRANSFER_SELF);
			}
			GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, user.getId());
			GroupMember memberDest = groupMemberService.getGroupMemberFromDatabase(groupId, destId);
			if (member != null) {
				Integer role = member.getRole();
				if (role != 1) {
					return Result.createFail(TipConstant.NOT_ALLOW);
				}
				if (memberDest == null) {
					return Result.createFail(TipConstant.SELECT_GROUP_MEMBER);
				}
				List<GroupTransLog> list = groupTransLogService.getGroupTransLog(groupId, user.getId(), destId);
				if (list.size() > 0) {
					HashMap<String, Object> content = new HashMap<>();
					content.put("groupId", groupId);
					content.put("groupName", group.getName());
					content.put("destId", user.getId());
					ImMessage msg = factory.modifyGroupNoticeCommon(user.getId(), groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_TRANS_ME, user);
					producerManger.sendForwardAndStoreMsg(msg, destId);
					return Result.createSimpleSuccess(TipConstant.SUCCESS);
				}
				GroupTransLog groupTransLog = new GroupTransLog();
				groupTransLog.setUserId(user.getId());
				groupTransLog.setGroupId(groupId);
				groupTransLog.setDestId(destId);
				boolean success = groupTransLogService.save(groupTransLog);
				if (success) {
					HashMap<String, Object> content = new HashMap<>();
					content.put("groupId", groupId);
					content.put("groupName", group.getName());
					content.put("destId", user.getId());
					ImMessage msg = factory.modifyGroupNoticeCommon(user.getId(), groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_TRANS_ME, user);
					producerManger.sendForwardAndStoreMsg(msg, destId);
					return Result.createSimpleSuccess(TipConstant.SUCCESS);
				}
				return Result.createFail(TipConstant.ERROR);
			}
			return Result.createFail(TipConstant.NOT_IN_GROUP);
		}
		return Result.createFail(TipConstant.ERROR);
	}


	/**
	 * 群组确认转让
	 *
	 * @param userId  转让对象ID
	 * @param groupId 群组ID
	 * @param accept  确认状态 0 拒绝 1 同意
	 * @return
	 */
	@Override
	public Result transGroupConfirm(long userId, long groupId, int accept) {
		Group group = getById(groupId);
		if (group != null) {
			long destId = group.getCreaterId();
			GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
			GroupMember memberDest = groupMemberService.getGroupMemberFromDatabase(groupId, destId);
			if (member != null) {
				if (memberDest == null) {
					return Result.createFail(TipConstant.NOT_GROUP_MEMBER);
				}
				List<GroupTransLog> list = groupTransLogService.getGroupTransLog(groupId, destId, userId);
				if (list.size() == 0) {
					return Result.createFail(TipConstant.GROUP_TRANSFERRED);
				}
				int row = groupTransLogService.updateGroupTransLog(accept, destId, userId, groupId);
				if (row > 0) {
					HashMap<String, Object> content = new HashMap<>();
					content.put("groupId", groupId);
					content.put("groupName", group.getName());
					content.put("destId", userId);
					content.put("fromId", destId);
					ImUser user = PGTalkUserCache.getImUser(userId);
					ImMessage msg = factory.modifyGroupNoticeCommon(userId, groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_TRANS_UNAGREE, user);
					if (accept == 1) {
						group.setCreaterId(userId);
						updateById(group);
						member.setRole(1);
						groupMemberService.updateById(member);
						memberDest.setRole(3);
						groupMemberService.updateById(memberDest);
						msg = factory.modifyGroupNoticeCommon(userId, groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_TRANS_AGREE, user);
						//通知为群组成员发送通知
						producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
						updateGroupMemberCache(groupId, userId);
						updateGroupMemberCache(groupId, destId);
					} else {
						producerManger.sendForwardAndStoreMsg(msg, destId);
					}
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				}
				return Result.createFail(TipConstant.ERROR);
			}
			return Result.createFail(TipConstant.NOT_IN_GROUP);
		}
		return Result.createFail(TipConstant.GROUP_INFO_ERROR);
	}

	@Override
	public Result setGroupAdmin(long userId, long groupId, long destId, int isSet) {
		Group group = getById(groupId);
		if (group != null) {
			GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
			GroupMember memberDest = groupMemberService.getGroupMemberFromDatabase(groupId, destId);
			if (member != null) {
				Integer role = member.getRole();
				if (role != 1) {
					return Result.createSimpleSuccess(GroupConstants.RESPONSE_GROUP_2001, TipConstant.NOT_ALLOW);
				}
				if (memberDest == null) {
					return Result.createSimpleSuccess(GroupConstants.RESPONSE_GROUP_2003, TipConstant.NOT_GROUP_MEMBER);
				}
				int r = (isSet == 1 ? 2 : 3);
				memberDest.setRole(r);
				groupMemberService.updateById(memberDest);
				updateGroupMemberCache(groupId, destId);
				groupMemberService.updateGroupHeadDelay(groupId);
				HashMap<String, Object> content = new HashMap<>();
				ImUser destUser = PGTalkUserCache.getImUser(destId);
				content.put("name", destUser.getName());
				content.put("headUrl", destUser.getHeadUrl());
				content.put("role", r);
				ImMessage msg = factory.modifyGroupNoticeCommon(destId, groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_SET_MANAGER, destUser);
				producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
				return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
			}
			return Result.createFail(TipConstant.SETTING_ERROR);
		}
		return Result.createSimpleSuccess(GroupConstants.RESPONSE_GROUP_2000, TipConstant.GROUP_INFO_ERROR);
	}

	@Override
	public boolean updateGroupSilence(ImUser user, long groupId, int opt) {
		Group group = getById(groupId);
		group.setIsSilence(opt);
		boolean success = updateById(group);
		if (success) {
			long silenceTime = opt == 1 ? allSilenceTime() : 0L;
			HashMap<String, Object> content = new HashMap<>();
			content.put("groupId", group.getId());
			content.put("groupName", group.getName());
			content.put("adminId", user.getId());
			content.put("isSilence", opt);
			content.put("adminName", user.getName());
			content.put("silenceTime", silenceTime);
			List<Map<String, Object>> list = this.getAllMember(groupId);
			for (Map<String, Object> map : list) {
				long destId = map.get("userId") != null ? Long.parseLong(map.get("userId").toString()) : 0L;
				int role = map.get("role") != null ? Integer.parseInt(map.get("role").toString()) : 3;
				if (role == 3) {
					// 刷新缓存
					updateGroupMemberCache(groupId, destId);
				}
			}
			ImMessage msg;
			if (silenceTime == 0L) {
				msg = factory.modifyGroupNoticeCommon(user.getId(), group.getId(), JSON.toJSONString(content), IMConstants.MESSAGE_GROUP_FORBIDDEN_CANCEL, user);
			} else {
				msg = factory.modifyGroupNoticeCommon(user.getId(), group.getId(), JSON.toJSONString(content), IMConstants.MESSAGE_GROUP_FORBIDDEN, user);
			}
			producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
		}
		return success;
	}

	/**
	 * 全体禁言时间
	 *
	 * @author Tyd
	 * @date 2020-10-23 16:56
	 */
	private Long allSilenceTime() {
		Calendar cal = Calendar.getInstance();
		int day = cal.get(Calendar.DATE);
		int month = cal.get(Calendar.MONTH) + 1;
		int year = cal.get(Calendar.YEAR);
		int hour = cal.get(Calendar.HOUR);
		int minute = cal.get(Calendar.MINUTE);
		int secoond = cal.get(Calendar.SECOND);
		int millisecond = cal.get(Calendar.MILLISECOND);
		String date100 = (year + 10) + "-" + month + "-" + day + " " + hour + ":" + minute + ":" + secoond;
		String timestamp = DateUtils.date2TimeStamp(date100, "yyyy-MM-dd HH:mm:ss");
		return Long.parseLong(timestamp + millisecond);
	}

	@Override
	public boolean updateGroupScreen(ImUser user, long groupId, Integer opt) {
		long userId = user.getId();
		int row = baseMapper.update(new Group().setScreen(opt), new QueryWrapper<>(new Group().setId(groupId)));
		if (row > 0) {
			Group group = getById(groupId);
			List<Map<String, Object>> members = getAllMember(groupId);
			long memberId = 0L;
			HashMap<String, Object> content = new HashMap<>();
			content.put("groupId", group.getId());
			content.put("groupName", group.getName());
			content.put("adminId", userId);
			content.put("adminName", user.getName());
			content.put("screen", opt);
			ImMessage message = factory.modifyGroupNoticeCommon(userId, groupId, JSONObject.toJSONString(content), IMConstants.MSG_OF_GROUP_SCREEN, user);
			for (Map<String, Object> map : members) {
				memberId = Long.parseLong(map.getOrDefault("userId", "0").toString());
				if (memberId > 0L) {
					producerManger.sendForwardAndStoreMsg(message, memberId);
				}
			}
			return true;
		}
		return false;
	}

	@Override
	public List<Group> getGroupByIdOrName(String groupName) {
		return baseMapper.selectGroupByIdOrName(groupName);
	}

	@Override
	public Group getOneGroupByUserId(long groupId) {
		return baseMapper.selectOneGroupByUserId(groupId);
	}

	/**
	 * 鐵粉計劃進群
	 *
	 * @param userId  用戶id
	 * @param destId  群主id
	 * @param groupId 群id
	 */
	@Override
	public Long inviteJoinGroupPopActivity(Long userId, Long destId, Long groupId,String popheadUrl ,String popName) {
		//群id是否存在
		Group oneGroupByUserId = getOneGroupByUserId(groupId);
		if (oneGroupByUserId == null) {
			//創群
			//群主id
			ImUser user = PGTalkUserCache.getImUser(destId);
			Result<Map<String, Object>> group = createGroup(user, popName, String.valueOf(userId), popheadUrl);
			Long id = (Long) group.getData().get("id");
			return id;
		}
		//判斷群是否滿人
		Integer currentNum = groupMemberService.sumGroupMemberNum(groupId);
		Integer groupLimit = getGroupLimit();
		if (currentNum >= groupLimit) {
			//如果滿人直接創建新群，在添加用戶進新群，群id保存在活動
			//獲取上一個群的信息
			//群主id
			ImUser user = PGTalkUserCache.getImUser(destId);
			Result<Map<String, Object>> group = createGroup(user, popName, String.valueOf(userId), popheadUrl);
			Long id = (Long) group.getData().get("id");
			//返回新群id
			return id;
		} else {
			//沒有滿直接拉入
			Result<Map<String, Object>> mapResult = inviteJoinGroup(String.valueOf(userId), groupId, destId);
			if (mapResult.isSuccess()){
				return groupId;
			}
			return groupId;
		}
	}


	@Override
	public Result updateGroupIsPublicSearch(Long userId, Long groupId, Integer isPublicSearch) {
		Group group = getById(groupId);
		if (group == null){
			return Result.fail("獲取群組失敗");
		}
		GroupMember member = groupMemberService.getGroupMemberFromDatabase(groupId, userId);
		if (member != null) {
			int role = member.getRole() != null ? member.getRole() : 3;
			if (role != 1 && role != 2) {
				return Result.createSimpleSuccess(TipConstant.NOT_ALLOW);
			}
			group.setIsPublicSearch(isPublicSearch);
			updateById(group);
			return Result.createSuccessData(group);
		}
		return Result.createFail(TipConstant.NOT_IN_GROUP);
	}


	@Override
	public List<Group> getPublicGroup(long userId, String groupName) {
		if (Func.isBlank(groupName)){
			return new ArrayList<>();
		}
		QueryWrapper<Group> queryWrapper = new QueryWrapper<>();
		queryWrapper.orderByAsc("convert( g.`name` using gbk)");
		List<Group> list = baseMapper.selectPublicGroup(userId, groupName, queryWrapper);
		if (list.size() == 0){
			return new ArrayList<>();
		}
		return list;
	}
}
