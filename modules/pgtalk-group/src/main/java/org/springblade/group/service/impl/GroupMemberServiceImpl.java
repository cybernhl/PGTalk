package org.springblade.group.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.group.cache.GroupMemberCacheManager;
import org.springblade.group.config.AliYunOssConfig;
import org.springblade.group.service.*;
import org.springblade.group.utils.ImageUtils;
import org.springblade.group.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.group.entity.*;
import org.springblade.im.group.vo.GroupMemberVO;
import org.springblade.im.mapper.GroupMemberMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.resource.feign.IOssClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 群组成员 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
@Slf4j
public class GroupMemberServiceImpl extends ServiceImpl<GroupMemberMapper, GroupMember> implements GroupMemberService {

	@Autowired
	private GroupService groupService;

	@Autowired
	private IOssClient ossClient;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Autowired
	private AliYunOssConfig ossConfig;

	@Autowired
	private MessageFactory factory;

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private GroupMemberLogService groupMemberLogService;

	@Autowired
	private GroupMemberCacheManager groupMemberCacheManager;

	@Autowired
	private MsgManager msgManager;

	@Autowired
	private GroupTransLogService groupTransLogService;

	@Autowired
	private GroupExtendService groupExtendService;

	@Autowired
	private IGroupRequestService groupRequestService;


	@Override
	public int updateGroupMemberReceiveTip(Integer receiveTip, Long userId, Long groupId) {
		int row = baseMapper.updateGroupMemberReceiveTip(receiveTip, userId, groupId);
		groupService.updateGroupMemberCache(groupId, userId);
		return row;
	}

	@Override
	public int deleteGroupMember(long groupId, long userId) {
		return baseMapper.delete(new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(userId)));
	}

	@Override
	public boolean isGroupMember(long userId, Long groupId) {
		Map<String, Object> member = getGroupMember(groupId, userId);
		return member != null;
	}

	@Override
	public Map<String, Object> getGroupMember(Long groupId, Long userId) {
		Map<String, Object> res = groupMemberCacheManager.getGroupMember(groupId, userId);
		if (res != null && !res.isEmpty()) {
			return res;
		} else {
			return getGroupMemberInfoFromDatabase(groupId, userId);
		}
	}

	@Override
	public Integer sumGroupMemberNum(long groupId) {
		return baseMapper.selectCount(new QueryWrapper<>(new GroupMember().setGroupId(groupId).setIsAccept(1)));
	}

	@Override
	public Map<String, Object> getGroupMemberInfoFromDatabase(Long groupId, Long memberId) {
		return baseMapper.selectGroupMember(groupId, memberId, null);
	}

	@Override
	public List<Long> getAcceptGroupMemberList(Long groupId, List<Long> userIds) {
		return this.lambdaQuery()
			.eq(GroupMember::getGroupId, groupId).in(GroupMember::getUserId, userIds).eq(GroupMember::getIsAccept, 1)
			.list().stream().map(GroupMember::getUserId).collect(Collectors.toList());
	}

	@Override
	public GroupMember getAcceptGroupMemberFromDatabase(Long groupId, Long userId) {
		return baseMapper.selectOne(new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(userId).setIsAccept(1)));
	}

	@Override
	public Map<String, Object> getAcceptGroupMemberInfoFromDatabase(long groupId, long memberId) {
		return baseMapper.selectGroupMember(groupId, memberId, 1);
	}

	@Override
	public GroupMember getGroupMemberFromDatabase(Long groupId, Long userId) {
		return baseMapper.selectOne(new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(userId)));
	}

	@Override
	public List<GroupMember> getGroupMemberListFromDatabaseByUserId(Long userId) {
		return baseMapper.selectList(new QueryWrapper<>(new GroupMember().setUserId(userId).setIsAccept(1)).groupBy("groupId"));
	}

	/**
	 * 添加群组成员缓存
	 *
	 * @param groupId
	 * @param member
	 */
	@Override
	public void addGroupMemberCache(Long groupId, GroupMember member, int joinType) {
		HashMap<String, Object> memCacheObj = new HashMap<>();
		ImUser memUser = PGTalkUserCache.getImUser(member.getUserId());
		memCacheObj.put("userId", member.getUserId());
		memCacheObj.put("id", member.getUserId());
		memCacheObj.put("role", member.getRole());
		memCacheObj.put("silence", "0");
		memCacheObj.put("ext", "");
		Integer joinCacheType = groupMemberCacheManager.getGroupJoinType(member.getUserId(), groupId);
		if (joinCacheType != null) {
			memCacheObj.put("joinType", joinCacheType + "");
		} else {
			memCacheObj.put("joinType", joinType + "");
		}
		memCacheObj.put("name", memUser.getNickName());
		memCacheObj.put("headUrl", memUser.getHeadUrl());
		memCacheObj.put("province", memUser.getProvince());
		memCacheObj.put("city", memUser.getCity());
		memCacheObj.put("district", memUser.getDistrict());
		memCacheObj.put("sign", memUser.getSign());
		memCacheObj.put("receiveTip", member.getReceiveTip());
		if (groupMemberCacheManager.getGroupMember(groupId, member.getUserId()) != null) {
			updateGroupMemberCache(groupId, member.getUserId());
		} else {
			Map<String, String> memberCache = groupMemberCacheManager.getAllGroupMember(groupId);
			if (memberCache != null && memberCache.size() > 0) {
				groupMemberCacheManager.addGroupMember(groupId, member.getUserId(), memCacheObj);
			}
		}
	}

	/**
	 * 更新群成员缓存
	 *
	 * @param groupId
	 * @param userId
	 */
	public void updateGroupMemberCache(long groupId, long userId) {
		groupMemberCacheManager.removeGroupMemberCache(groupId, userId);
		Map<String, String> memberCache = groupMemberCacheManager.getAllGroupMember(groupId);
		if (memberCache != null && memberCache.size() > 0) {
			Map<String, Object> memberInfo = baseMapper.selectGroupMemberInfo(groupId, userId);
			groupMemberCacheManager.addGroupMember(groupId, userId, memberInfo);
		}
	}

	/**
	 * 延遲生成頭像
	 *
	 * @param groupId
	 */
	@Override
	public void updateGroupHeadDelay(long groupId) {
		String value = ParamCache.getValue(SysConfigEnum.默認群組頭像.getCode());
		if (Func.isBlank(value)) {
			try {
				asyncTaskExecutor.execute(() -> {
					updateGroupHeadV2(groupId);
				});
			} catch (Exception e) {
				log.error("更新群组头像异常：" + e.getMessage(), e);
			}
		}
	}

	@Override
	public int updateGroupMemberJoinTypeFromDatabase(Long memberId, Long groupId, Integer joinType) {
		return baseMapper.update(new GroupMember().setJoinType(joinType), new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(memberId)));
	}

	@Override
	public int updateGroupMemberExtFromDatabase(Long memberId, Long groupId, String ext) {
		return baseMapper.update(new GroupMember().setExt(ext), new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(memberId)));
	}

	@Override
	public int updateGroupMemberAcceptFromDatabase(Long memberId, Long groupId, Integer isAccept) {
		return baseMapper.update(new GroupMember().setIsAccept(isAccept), new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(memberId)));
	}

	@Override
	public int deleteAllGroupMemberFromDatabase(long groupId) {
		return baseMapper.delete(new QueryWrapper<>(new GroupMember().setGroupId(groupId)));
	}

	@Override
	public void updateGroupHeadV2(long groupId) {
		String head = "";
		try {
			Group groupInfo = groupService.getById(groupId);
            /*if (StringUtils.isNotBlank(groupInfo.getHeadUrl()) && !groupInfo.getHeadUrl().contains("group_")) {
                return;
            }*/
			String realPath = ossConfig.getRealPath();
			String groupHead = "group_" + groupId + "_" + System.currentTimeMillis();
			String outFile = realPath + groupHead + ".png";
			String headDefault = ParamCache.getValue(ParamConstant.DEFAULT_AVATAR);
			Long robotId = getRobotId();
			// 创建群头像信息
			List<Map<String, Object>> list = baseMapper.selectGroupMemberInfoList(groupId, robotId);
			int size = Math.min(list.size(), 9);

			List<String> headUrls = new ArrayList<>();

			for (int i = 0; i < size; i++) {
				String headUrl = list.get(i).get("headUrl").toString();
				if (StringUtils.isBlank(headUrl)) {
					headUrls.add(headDefault);
				} else {
					String httpCdnUrl = ossConfig.getCdnUrl().replace("https://", "http://");
					// 将cdn替换成源路径
					headUrl = headUrl.replace(ossConfig.getCdnUrl(), ossConfig.getDomain()).replace(httpCdnUrl, ossConfig.getDomain());
					headUrls.add(headUrl);
				}
			}

			log.info("群组头像集合==={}", JSON.toJSONString(headUrls));

			boolean success = ImageUtils.getCombinationOfHead(headUrls, realPath, groupHead);

			if (success) {
				log.debug("====群组头像生成成功====");
				File file = new File(outFile);
				FileInputStream input = new FileInputStream(file);
				MultipartFile multipartFile = new MockMultipartFile("file", file.getName(), "text/plain", IOUtils.toByteArray(input));
				R putFile = ossClient.putFile("uploadGroupHead", multipartFile);
				if (!putFile.isSuccess()) {
					log.error("头像上传失败==={}", putFile.getMsg());
					return;
				}
				int row = 0;
				String fileUrl = Func.toStr(putFile.getData());
				File fileOther = new File(outFile);
				if (null != fileOther && fileOther.isFile() && StringUtils.isNotBlank(fileUrl)) {
					//更新 oss+cdn 的路径
					if (StringUtils.isNotBlank(ossConfig.getCdnUrl())) {
						fileUrl = fileUrl.replace(ossConfig.getDomain(), ossConfig.getCdnUrl());
					}
					// 更新群组头像
					row = groupService.updateGroupHeadFromDatabase(groupId, fileUrl);
					fileOther.delete();
					head = fileUrl;
				} else {
					row = groupService.updateGroupHeadFromDatabase(groupId, head);
				}
				if (row > 0) {
					log.info("====发送群组头像生成成功消息====" + groupId);
					ImUser user = PGTalkUserCache.getImUser(groupInfo.getCreaterId());
					sendNoticeToMembers(user, groupId, head, IMConstants.MSG_TYPE_CHANGE_GROUP_HEAD);
				}

			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
	}

	@Override
	public Long getRobotId() {
		return Func.toLong(ParamCache.getValue(SysConfigEnum.机器人ID.getCode()), 0);
	}

	public int sendNoticeToMembers(ImUser user, long groupId, String content, Integer msgType) {
		int row = 0;
		Group group = groupService.getById(groupId);
		if (group != null) {
			row = 1;
			//通知为群组成员发送通知
			ImMessage msg = factory.modifyGroupNoticeCommon(user.getId(), groupId, content, msgType, user);
			producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
		}
		return row;
	}

	@Override
	public int updateGroupMemberMark(long userId, long groupId, String markName) {
		int row = baseMapper.update(new GroupMember().setMarkName(markName), new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(userId)));
		ImUser user = PGTalkUserCache.getImUser(userId);
		// 更新缓存
		ImMessage msg = factory.modifyGroupCommentNotice(userId, groupId, markName, user);
		producerManger.sendForwardAndStoreMsg(msg, groupId, IMConstants.MSG_FROM_GROUP);
		updateGroupMemberCache(groupId, userId);
		return row;
	}

	/**
	 * 更新用户所有群缓存
	 *
	 * @param userId
	 */
	@Override
	public void updateGroupMemberCacheByUserId(long userId) {
		List<GroupMember> groups = getGroupMemberListFromDatabaseByUserId(userId);
		if (groups.size() > 0) {
			for (int i = 0; i < groups.size(); i++) {
				try {
					GroupMember tempMember = groups.get(i);
					updateGroupMemberCache(tempMember.getGroupId(), userId);
				} catch (Exception e) {
					log.error(e.getMessage(), e);
				}
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result removeGroupMember(ImUser user, long groupId, String destId, Integer role) {
		String[] destIds = StringUtils.split(destId, ",");
		List<String> list = Lists.newArrayList();
		for (String destUserId : destIds) {
			Map<String, Object> groupMember = getGroupMember(groupId, Long.parseLong(destUserId));
			if (Objects.isNull(groupMember)) {
				continue;
			}
			Integer memberRole = Integer.parseInt(groupMember.get("role").toString());
			if (memberRole <= role) {
				return Result.createFail(TipConstant.NOT_ALLOW);
			}
			list.add(destUserId);
		}
		Group group = groupService.getById(groupId);
		if (Objects.isNull(group)) {
			return Result.createFail(TipConstant.GROUP_NOT_EXIT);
		}
		int result = 0;
		for (String destUserId : list) {
			result += removeGroupMember(user, groupId, Long.parseLong(destUserId), group.getName());
		}
		this.updateGroupHeadDelay(groupId);
		if (result == list.size()) {
			return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
		}
		return Result.createFail(TipConstant.DEL_ERROR);
	}

	public Integer removeGroupMember(ImUser user, long groupId, long memberId, String groupName) {
		int row = 0;
		GroupMember memberUser = getGroupMemberFromDatabase(groupId, memberId);
		if (memberUser == null) {
			row = 1;
			groupMemberCacheManager.removeGroupMemberCache(groupId, memberId);
			// 清空离线会话
			msgManager.cleanSession(memberId, groupId, IMConstants.MSG_FROM_GROUP);
			return row;
		}
		row = deleteGroupMember(groupId, memberId);
		groupMemberCacheManager.removeGroupMemberCache(groupId, memberId);
		HashMap<String, Object> content = new HashMap<>();
		content.put("groupId", groupId);
		content.put("memberId", memberId);
		content.put("userId", user.getId());
		content.put("groupName", groupName);
		ImUser imUser = PGTalkUserCache.getImUser(memberId);
		ImMessage msgNotice = factory.modifyGroupNoticeCommon(user.getId(), groupId, JSON.toJSONString(content), IMConstants.NOTICE_OF_GROUP_OUT, user);
		producerManger.sendForwardAndStoreMsg(msgNotice, memberId, IMConstants.MSG_FROM_GROUP);
		//通知群成员， 有人被删除了
		ImMessage message = factory.quitGroupNotice(memberId, groupId, imUser);
		producerManger.sendForwardAndStoreMsg(message, groupId, IMConstants.MSG_FROM_GROUP);
		groupMemberLogService.createGroupMemberLog(memberId, groupId, user.getId(), 1, 1);
		// 清空离线会话
		msgManager.cleanSession(memberId, groupId, IMConstants.MSG_FROM_GROUP);
		return row;
	}

	@Override
	public int updateGroupMemberSilenceFromDatabase(long groupId, long userId, long silence) {
		return baseMapper.update(new GroupMember().setSilence(silence), new QueryWrapper<>(new GroupMember().setGroupId(groupId).setUserId(userId)));
	}

	@Override
	public PgPage getGroupMemberOut(long groupId, Integer pageNo) {
		IPage<Map<String, Object>> mapPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo, 20);
		List<Map<String, Object>> list = baseMapper.selectQuiteGroupLog(groupId, mapPage);
		return PgPage.of(mapPage.setRecords(list));
	}

	/**
	 * 群组成员操作
	 *
	 * @author Tyd
	 * @date 2020-11-09 9:58
	 */
	@Override
	public Result updateGroupMember(Long userId, Long groupId, Long destId, int type, int ope, String ext) {
		if (userId > 0 && groupId > 0 && destId > 0 && type > 0) {
			Group group = groupService.getById(groupId);
			if (group == null) {
				return Result.createFail(TipConstant.GROUP_NOT_EXIT);
			}
			if (type == 1) {
				//	加群验证
				int row = 0;
				Result checkGroupLimit = groupService.checkGroupLimit(groupId, 1);
				if (!checkGroupLimit.isSuccess()) {
					return checkGroupLimit;
				}
				if (ope == 1) {
					GroupMember member = getGroupMemberFromDatabase(groupId, destId);
					if (Objects.nonNull(member) && member.getIsAccept() == 1) {
						return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
					}
					row = updateGroupMemberAcceptFromDatabase(destId, groupId, 1);
					Integer joinType = groupMemberCacheManager.getGroupJoinType(destId, groupId);
					if (joinType != null && (joinType == 0 || joinType == 1 || joinType == 2)) {
						groupMemberLogService.createGroupMemberLog(destId, groupId, userId, 0, joinType);
					}
					groupService.updateGroupJoinType(destId, groupId);
				} else {
					row = deleteGroupMember(groupId, destId);
					groupMemberCacheManager.removeGroupMemberCache(groupId, destId);
				}
				if (row > 0) {
					ImUser user = PGTalkUserCache.getImUser(userId);
					// 开始发送验证成功通知
					HashMap<String, Object> content = new HashMap<>();
					content.put("groupId", group.getId());
					content.put("groupName", group.getName());
					content.put("adminId", userId);
					content.put("adminName", user.getName());
					ImMessage msg = factory.modifyGroupNoticeCommon(userId, group.getId(), JSON.toJSONString(content), ope == 1 ? IMConstants.NOTICE_OF_GROUP_REQUEST_YES : IMConstants.NOTICE_OF_GROUP_REQUEST_NO, user);
					producerManger.sendForwardAndStoreMsg(msg, destId);
					if (ope == 1) {
						// 防止数据库更新慢添加成员信息
						GroupMember member = getGroupMemberFromDatabase(group.getId(), destId);
						if (member != null) {
							addGroupMemberCache(group.getId(), member, 1);
						}
						updateGroupHeadDelay(groupId);
						ImUser destUser = PGTalkUserCache.getImUser(destId);
						// 通知申请人
						groupExtendService.sendApplyUserJoinGroupSuccessNotice(destUser, groupId, user.getId(), group.getName());
						//通知其它成员
						ImMessage joinMsg = factory.joinedGroupNotice(destId, groupId, destUser);
						producerManger.sendForwardAndStoreMsg(joinMsg, groupId, IMConstants.MSG_FROM_GROUP);
						// 发送欢迎语
						groupService.sendGroupWelcome(groupId, destUser);
						// 移除群邀請記錄
						groupRequestService.deleteGroupRequest(groupId, destId);
					}
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				}
				return Result.createFail(TipConstant.ERROR);
			} else if (type == 2) {
				//	禁言
				Long silenceTime = Long.parseLong(String.valueOf(ope));
				silenceTime = silenceTime == 0 ? 0 : silenceTime * 1000 + System.currentTimeMillis();
				if (silenceTime == 0) {
					GroupMember member = getGroupMemberFromDatabase(groupId, destId);
					if (member.getSilence() == 0) {
						return Result.createFail(TipConstant.OTHER_SIDE_NOT_MUTED);
					}
				}
				int row = updateGroupMemberSilenceFromDatabase(groupId, destId, silenceTime);
				if (row > 0) {
					ImUser user = PGTalkUserCache.getImUser(userId);
					updateGroupMemberCache(groupId, destId);
					// 更新缓存
					updateGroupHeadDelay(groupId);
					// 开始发送验证成功通知
					HashMap<String, Object> content = new HashMap<>();
					content.put("groupId", group.getId());
					content.put("groupName", group.getName());
					content.put("adminId", userId);
					content.put("adminName", user.getName());
					content.put("silenceTime", silenceTime);
					if (silenceTime == 0) {
						ImMessage msg = factory.modifyGroupNoticeCommon(userId, group.getId(), JSON.toJSONString(content), IMConstants.NOTICE_OF_GROUP_SILENCE_NO, user);
						producerManger.sendForwardAndStoreMsg(msg, destId);
					} else {
						ImMessage msg = factory.modifyGroupNoticeCommon(userId, group.getId(), JSON.toJSONString(content), IMConstants.NOTICE_OF_GROUP_SILENCE_YES, user);
						producerManger.sendForwardAndStoreMsg(msg, destId);
					}
					return Result.createSimpleSuccess(TipConstant.SUCCESS);
				}
				return Result.createFail(TipConstant.ERROR);
			} else if (type == 3) {
				int row = updateGroupMemberExtFromDatabase(destId, groupId, ext);
				if (row > 0) {
					updateGroupMemberCache(groupId, destId);
					// 更新缓存
					updateGroupHeadDelay(groupId);
					return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
				}
				return Result.createFail(TipConstant.ERROR);
			} else if (type == 4) {
				groupMemberCacheManager.setGroupJoinType(userId, groupId, ext);
				return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
			} else {
				return Result.createFail(TipConstant.NETWORK_BUSY);
			}
		}
		return Result.createFail(TipConstant.NETWORK_BUSY);
	}

	@Override
	public List<Map<String, Object>> getGroupsInfo(Long userId) {
		return baseMapper.getGroupInfo(userId);
	}

	private void deleteAllGroupMemberByUserId(Long userId) {
		this.remove(Wrappers.<GroupMember>lambdaQuery().eq(GroupMember::getUserId, userId));
	}

	@Override
	public Boolean isExitGroupChat(Long userId) {
		List<GroupMemberVO> groupUserList = getGroupUserList(userId);

		// 移除用戶
		deleteAllGroupMemberByUserId(userId);

		// 移除用戶邀請記錄以及他人邀請用戶的記錄
		groupRequestService.deleteUserGroupRequest(userId);

		// 處理退出群聊
		handlingQuitGroup(userId, groupUserList);

		// 清空用戶群組離線會話
		List<Long> groupIds = groupUserList.stream().map(GroupMember::getGroupId).collect(Collectors.toList());
		msgManager.accountDeletionClearSession(userId, groupIds, IMConstants.MSG_FROM_GROUP);

		return true;
	}

	private void handlingQuitGroup(Long userId, List<GroupMemberVO> groupMemberList) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		List<GroupMemberLog> groupMemberLogList = new ArrayList<>();
		List<Long> transferGroupList = new ArrayList<>();
		List<ImMessage> messageList = new ArrayList<>();
		List<Long> dissolveGroupList = new ArrayList<>();
		// 處理解散群組以及退群
		groupMemberList.parallelStream().forEach(groupMember -> {
			Long groupId = groupMember.getGroupId();
			int groupMemberSize = groupMember.getGroupNum();
			// 解散群組
			if (groupMember.getRole() == 1 && groupMemberSize <= 2) {
				GroupMemberLog userMemberLog = new GroupMemberLog();
				userMemberLog.setCreateTime(System.currentTimeMillis());
				userMemberLog.setGroupId(groupId);
				userMemberLog.setOperatorId(userId);
				userMemberLog.setOpeType(1);
				userMemberLog.setSubType(2);
				userMemberLog.setUserId(userId);
				groupMemberLogList.add(userMemberLog);

				List<Long> groupIds = new ArrayList<>();
				groupIds.add(groupId);
				List<Map<String, Object>> allMember = groupService.getAllMember(groupId);
				Long memberUserId = allMember.stream().map(item -> Func.toLong(item.get("userId"))).filter(memberId -> !memberId.equals(userId)).findFirst().orElse(0L);
				if (memberUserId > 0) {
					GroupMemberLog destMemberLog = new GroupMemberLog();
					destMemberLog.setCreateTime(System.currentTimeMillis());
					destMemberLog.setGroupId(groupId);
					destMemberLog.setOperatorId(userId);
					destMemberLog.setOpeType(1);
					destMemberLog.setSubType(2);
					destMemberLog.setUserId(memberUserId);
					groupMemberLogList.add(destMemberLog);

					// 清除對方離線聊天消息
					msgManager.accountDeletionClearSession(memberUserId, groupIds, IMConstants.MSG_FROM_GROUP);
				}

				HashMap<String, Object> content = new HashMap<>();
				content.put("groupId", groupId);
				content.put("groupName", groupMember.getGroupName());
				content.put("destId", userId);
				ImMessage message = factory.modifyGroupNoticeCommon(user.getId(), groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_DISMISS, user);
				messageList.add(message);

				dissolveGroupList.add(groupId);

				// 延迟清除缓存
				groupMemberCacheManager.expireGroupMemberCache(groupId, 300);
			}
			// 退出群組
			if (groupMember.getRole() != 1 && groupMemberSize > 2) {
				GroupMemberLog memberLog = new GroupMemberLog();
				memberLog.setCreateTime(System.currentTimeMillis());
				memberLog.setGroupId(groupId);
				memberLog.setOperatorId(userId);
				memberLog.setOpeType(1);
				memberLog.setSubType(0);
				memberLog.setUserId(userId);
				groupMemberLogList.add(memberLog);

				ImMessage message = factory.quitGroupNotice(user.getId(), groupId, user);
				messageList.add(message);

				// 清除緩存
				groupMemberCacheManager.removeGroupMemberCache(groupId, userId);
			}
			// 轉讓群組
			if (groupMember.getRole() == 1 && groupMemberSize > 2) {
				transferGroupList.add(groupMember.getGroupId());
				// 清除緩存
				groupMemberCacheManager.removeGroupMemberCache(groupId, userId);
			}
		});

		if (dissolveGroupList.size() > 0) {
			groupService.removeByIds(dissolveGroupList);
		}

		// 保存群成員記錄
		if (groupMemberLogList.size() > 0) {
			groupMemberLogService.saveBatch(groupMemberLogList);
		}

		// 处理转让群主
		if (transferGroupList.size() > 0) {
			// 群組轉讓記錄
			List<GroupTransLog> groupTransLogList = new ArrayList<>();
			// 轉讓群主
			List<GroupMember> lordList = new ArrayList<>();
			List<GroupMemberVO> transferGroupMembers = queryTransferGroupMembers(userId, transferGroupList);
			transferGroupMembers.parallelStream().forEach(groupMember -> {
				Long groupId = groupMember.getGroupId();
				GroupTransLog groupTransLog = new GroupTransLog();
				groupTransLog.setUserId(userId);
				groupTransLog.setGroupId(groupId);
				groupTransLog.setDestId(groupMember.getUserId());
				groupTransLog.setStatus(1);
				groupTransLog.setCreateTime(LocalDateTime.now());
				groupTransLog.setUpdateTime(LocalDateTime.now());
				groupTransLogList.add(groupTransLog);

				groupMember.setRole(1);
				lordList.add(groupMember);

				Map<String, Object> content = new HashMap<>();
				content.put("groupId", groupId);
				content.put("groupName", groupMember.getGroupName());
				content.put("destId", groupMember.getUserId());
				content.put("fromId", userId);
				ImUser destUser = PGTalkUserCache.getImUser(groupMember.getUserId());
				ImMessage message = factory.modifyGroupNoticeCommon(userId, groupId, JSON.toJSONString(content), IMConstants.MSG_TYPE_GROUP_TRANS_AGREE, destUser);
				messageList.add(message);
				ImMessage quitGroupMessage = factory.quitGroupNotice(user.getId(), groupId, user);
				messageList.add(quitGroupMessage);
			});

			if (lordList.size() > 0) {
				this.saveOrUpdateBatch(lordList);
				lordList.parallelStream().forEach(groupMember -> groupService.updateGroupMemberCache(groupMember.getGroupId(), groupMember.getUserId()));
			}

			if (groupTransLogList.size() > 0) {
				groupTransLogService.saveBatch(groupTransLogList);
			}

			// 更新群组归属
			Map<Long, Long> groupMemberMap = transferGroupMembers.parallelStream().collect(Collectors.toMap(GroupMember::getGroupId, GroupMember::getUserId));
			List<Group> groupList = groupService.lambdaQuery().in(Group::getId, transferGroupList).list();
			List<Group> list = groupList.parallelStream()
				.filter(item -> Func.isNotEmpty(groupMemberMap.get(item.getId())))
				.peek(group -> group.setCreaterId(groupMemberMap.get(group.getId())))
				.collect(Collectors.toList());
			if (list.size() > 0) {
				groupService.saveOrUpdateBatch(list);
			}
		}
		// 發送消息
		if (messageList.size() > 0) {
			messageList.parallelStream().forEach(item -> producerManger.sendForwardAndStoreMsg(item, item.getDestId(), IMConstants.MSG_FROM_GROUP));;
		}
	}

	private List<GroupMemberVO> queryTransferGroupMembers(Long userId, List<Long> groupIds) {
		return baseMapper.queryTransferGroupMembers(userId, groupIds);
	}

	private List<GroupMemberVO> getGroupUserList(Long userId) {
		return baseMapper.getGroupMemberListByUserId(userId);
	}
}
