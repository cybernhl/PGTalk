package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.user.entity.ImUser;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 群组成员 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface GroupMemberService extends IService<GroupMember> {

    int updateGroupMemberReceiveTip(Integer receiveTip, Long userId, Long groupId);

    int deleteGroupMember(long groupId, long userId);

    boolean isGroupMember(long userId, Long groupId);

    Map<String, Object> getGroupMember(Long groupId, Long userId);

    Integer sumGroupMemberNum(long groupId);

    Map<String, Object> getAcceptGroupMemberInfoFromDatabase(long groupId, long memberId);

    Map<String, Object> getGroupMemberInfoFromDatabase(Long groupId, Long userId);

	List<Long> getAcceptGroupMemberList(Long groupId, List<Long> userIds);

	GroupMember getAcceptGroupMemberFromDatabase(Long groupId, Long userId);

    GroupMember getGroupMemberFromDatabase(Long groupId, Long userId);

    List<GroupMember> getGroupMemberListFromDatabaseByUserId(Long userId);

    void addGroupMemberCache(Long groupId, GroupMember member, int joinType);

    void updateGroupHeadDelay(long groupId);

    int updateGroupMemberJoinTypeFromDatabase(Long memberId, Long groupId, Integer joinType);

    int updateGroupMemberExtFromDatabase(Long memberId, Long groupId, String ext);

    int updateGroupMemberAcceptFromDatabase(Long memberId, Long groupId, Integer isAccept);

    int deleteAllGroupMemberFromDatabase(long groupId);

    void updateGroupHeadV2(long groupId);

    Long getRobotId();

    int updateGroupMemberMark(long userId, long groupId, String markName);

    void updateGroupMemberCacheByUserId(long userId);

    Result removeGroupMember(ImUser user, long groupId, String destId, Integer role);

    int updateGroupMemberSilenceFromDatabase(long groupId, long userId, long silence);

    PgPage getGroupMemberOut(long groupId, Integer pageNo);
	//群组成员操作
    Result updateGroupMember(Long userId, Long groupId, Long destId, int type, int ope, String ext);
	//獲取群
    List<Map<String, Object>> getGroupsInfo(Long userId);

	Boolean isExitGroupChat(Long userId);
}
