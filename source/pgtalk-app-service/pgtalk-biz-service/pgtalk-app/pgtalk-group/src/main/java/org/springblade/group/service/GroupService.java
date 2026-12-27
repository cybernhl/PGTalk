package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.group.entity.Group;
import org.springblade.im.user.entity.ImUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 群组 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface GroupService extends IService<Group> {
	//獲取全部群用戶
    List<Map<String, Object>> getAllMember(long groupId);
	//獲取群人數
	Integer getAllMemberSize(long groupId);
	//更新群成员缓存
	void updateGroupMemberCache(long groupId, long userId);
	//邀请其它成员加入群
    Result inviteJoinGroup(String inviteIds, long groupId, long userId);
	//群组聊天机器人发送群组欢迎语
    void sendGroupWelcome(Long groupId, ImUser user);
	//獲取群信息
    Map<String, Object> getGroupInfo(Long userId, Long groupId);
	//校验群组人数上限
    Result checkGroupLimit(long groupId, int addNum);
	//发送邀请入群消息
    Result sendInviteGroupMessage(String inviteIds, long groupId, ImUser user);
	// 创建群组
    Result createGroup(ImUser user, String name, String ids, String headUrl);
    //更新群组
    boolean updateGroup(long userId, long groupId, String name);
	//更新驗證邀請
    boolean updateGroupInivteAuth(long userId, long groupId, Integer opt);
	//群组成员查看资料状态
    boolean updateGroupMemViewStatus(ImUser user, long groupId, Integer opt);
	//群组阅后即焚开启状态
    boolean updateGroupSnapchat(ImUser user, long groupId, Integer opt);
	//更新群聊置顶
    boolean updateGroupMsgTop(ImUser user, long groupId, int opt);
	//退群
    Result updateQuitGroup(long groupId, ImUser user, Integer black);
	//群通知
    boolean sendNoticeToMembers(ImUser user, long groupId, String content, Integer msgType);
    //更新群頭像
    int updateGroupHeadFromDatabase(Long groupId, String url);
	//更新加群权限
    Integer updateGroupJoinStatusFromDatabase(long groupId, int status, String question, String answer, BigDecimal fee);
	//更新群介绍
    Result updateGroupDescriptions(long userId, long groupId, String descriptions);
	//申请加入群
    int requestGroupJoinWithQuestion(ImUser user, long destId, String answer);
	//更新群加群方式
    void updateGroupJoinType(Long userId, Long groupId);
	//支付-加群
    Result payForGroupJoin(ImUser user, Long groupId, String pwd);
	//主动申请加入群（目前自动加入）
    Result requestGroupJoin(ImUser user, long destId);
	//解散群组
    Result dismissGroup(ImUser user, long groupId);
	//转让群组
    Result transGroupRequest(ImUser user, long groupId, long destId);
	//群组确认转让
    Result transGroupConfirm(long userId, long groupId, int accept);
	//设置群管理员
    Result setGroupAdmin(long userId, long groupId, long destId, int isSet);
	//更新群组禁言
    boolean updateGroupSilence(ImUser user, long groupId, int opt);
	//群组截屏通知开启状态
    boolean updateGroupScreen(ImUser user, long groupId, Integer opt);
	//查询群组
    List<Group> getGroupByIdOrName(String groupName);

	//查詢最新一條群組
	Group getOneGroupByUserId(long groupId);

	/**
	 * 鐵粉計劃進群
	 * @param userId
	 * @return
	 */
    Long inviteJoinGroupPopActivity(Long userId, Long destId, Long groupId,String popheadUrl ,String popName);

	/**
	 *是否開啓公開搜索
	 */
	Result updateGroupIsPublicSearch(Long userId, Long groupId,Integer isPublicSearch);

	/**
	 * 獲取公開群組
	 * @return
	 */
	List<Group> getPublicGroup(long userId,String groupName);
}
