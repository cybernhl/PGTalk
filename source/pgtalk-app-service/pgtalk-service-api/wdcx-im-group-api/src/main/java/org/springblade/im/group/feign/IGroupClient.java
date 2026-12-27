package org.springblade.im.group.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.group.entity.Group;
import org.springblade.im.group.entity.GroupMember;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_GROUP_NAME
)
public interface IGroupClient {

	String API_PREFIX = "/client";
	String GET_GROUP_BY_ID = API_PREFIX + "/get-group-by-id";
	String GET_GROUP_INFO = API_PREFIX + "/get-group-info";
	String IS_GROUP_MEMBER = API_PREFIX + "/is-group-member";
	String GET_GROUP_MEMBER = API_PREFIX + "/get-group-member";
	String GET_ALL_GROUP_MEMBER = API_PREFIX + "/get-all-group-member";
	String UPDATE_GROUP_MEMBER_CACHE_BY_USER_ID = API_PREFIX + "/update-group-member-cache-by-user-id";
	String GET_GROUPS_INFO = API_PREFIX + "/get-groups-info";
	String INVITE_JOIN_GROUP_POP_ACTIVITY = API_PREFIX + "/invite-join-group-pop-activity";
	String IS_EXIT_GROUP_CHAT = API_PREFIX + "/is-exit-group-chat";
	String DELETE_USER_GROUP_REQUEST = API_PREFIX + "/delete-user-group-request";

	/**
	 * 获取群组信息
	 *
	 * @param groupId
	 * @return
	 */
	@PostMapping(GET_GROUP_BY_ID)
	R<Group> getGroupById(@RequestParam Long groupId);

	/**
	 * 获取群组信息
	 *
	 * @param groupId
	 * @return
	 */
	@PostMapping(GET_GROUP_INFO)
	R<Map<String, Object>> getGroupInfo(@RequestParam Long userId,@RequestParam  Long groupId);

	/**
	 * 是否在群组
	 *
	 * @param groupId
	 * @return
	 */
	@PostMapping(IS_GROUP_MEMBER)
	R<Boolean> isGroupMember(@RequestParam Long userId,@RequestParam  Long groupId);

	@PostMapping(GET_GROUP_MEMBER)
	R<GroupMember> getAcceptGroupMemberFromDatabase(@RequestParam Long groupId, @RequestParam Long userId);

	@PostMapping(GET_ALL_GROUP_MEMBER)
	R<List<Map<String, Object>>> getAllGroupMember(@RequestParam Long groupId);

	@PostMapping(UPDATE_GROUP_MEMBER_CACHE_BY_USER_ID)
	void updateGroupMemberCacheByUserId(@RequestParam Long userId) throws IOException;

	@GetMapping(GET_GROUPS_INFO)
	List<Map<String,Object>> getGroupsInfo(@RequestParam Long userId);

	/**
	 * 鐵粉自動拉群
	 */
	@PostMapping(INVITE_JOIN_GROUP_POP_ACTIVITY)
	R<Long> inviteJoinGroupPopActivity(@RequestParam Long userId,@RequestParam Long destId,@RequestParam Long groupId ,@RequestParam String popheadUrl ,@RequestParam String popName);

	@PostMapping(IS_EXIT_GROUP_CHAT)
	R<Boolean> isExitGroupChat(@RequestParam Long userId);

	@PostMapping(DELETE_USER_GROUP_REQUEST)
	R<Boolean> deleteUserGroupRequest(@RequestParam Long userId, @RequestParam Long friendId);
}
