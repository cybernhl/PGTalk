package org.springblade.group.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.group.service.GroupMemberService;
import org.springblade.group.service.GroupService;
import org.springblade.group.service.IGroupRequestService;
import org.springblade.im.group.entity.Group;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.group.feign.IGroupClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * 群组
 *
 * @author Tyd
 * @date 2021/06/09 16:04
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class GroupClient implements IGroupClient {

	@Autowired
	private GroupService groupService;

	@Autowired
	private GroupMemberService groupMemberService;

	@Autowired
	private IGroupRequestService groupRequestService;

	@Override
	public R<Group> getGroupById(Long groupId) {
		Group group = groupService.getById(groupId);
		if (Func.isEmpty(group)) {
			return R.fail("群组不存在");
		}
		return R.data(group);
	}

	@Override
	public R<Map<String, Object>> getGroupInfo(Long userId, Long groupId) {
		return R.data(groupService.getGroupInfo(userId, groupId));
	}

	@Override
	public R<Boolean> isGroupMember(Long userId, Long groupId) {
		return R.data(groupMemberService.isGroupMember(userId, groupId));
	}

	@Override
	public R<GroupMember> getAcceptGroupMemberFromDatabase(Long groupId, Long userId) {
		GroupMember groupMember = groupMemberService.getAcceptGroupMemberFromDatabase(groupId, userId);
		if (Func.isEmpty(groupMember)) {
			return R.fail("群成员不存在");
		}
		return R.data(groupMember);
	}

	@Override
	public R<List<Map<String, Object>>> getAllGroupMember(Long groupId) {
		return R.data(groupService.getAllMember(groupId));
	}

	@Override
	public void updateGroupMemberCacheByUserId(Long userId) {
		groupMemberService.updateGroupMemberCacheByUserId(userId);
	}

	@Override
	public List<Map<String, Object>> getGroupsInfo(Long userId) {
		return groupMemberService.getGroupsInfo(userId);
	}

	/**
	 * 鐵粉自動拉群
	 *
	 * @param userId
	 * @param destId
	 * @param groupId
	 */
	@Override
	public R<Long> inviteJoinGroupPopActivity(Long userId, Long destId, Long groupId ,String popheadUrl ,String popName) {
		return R.data(groupService.inviteJoinGroupPopActivity(userId,destId,groupId,popheadUrl,popName));
	}

	@Override
	public R<Boolean> isExitGroupChat(Long userId) {
		return R.data(groupMemberService.isExitGroupChat(userId));
	}

	@Override
	public R<Boolean> deleteUserGroupRequest(Long userId, Long friendId) {
		return R.data(groupRequestService.deleteUserGroupRequest(userId, friendId));
	}
}
