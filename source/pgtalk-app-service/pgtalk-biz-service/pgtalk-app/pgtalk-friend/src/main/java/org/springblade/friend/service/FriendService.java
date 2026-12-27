package org.springblade.friend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.friend.model.vo.AppFriendVO;
import org.springblade.im.friend.entity.Friend;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 好友列表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface FriendService extends IService<Friend> {
	//获取我拉黑的好友和拉黑我的好友
    Set<Long> getUserBlackList(long userId);

	Set<Long> getUserBlackList(long userId, boolean isShow);
	//獲取好友列表
	List<Friend> getFriends(long userId);
	//獲取好友id
    List<Long> getFriendIdList(long userId);
	//標記星級好友
    Integer isStarFriend(Long userId, Long friendId);
	//接受信息提示
    Integer isReceiveTip(Long userId, Long friendId);
	//获取好友关键信息
    Map<String, Object> getFeedAuth(long userId, long friendId);
	//修改好友分組
    int updateFriendGroup(Long updateGroupId, Long whereUserId);
	//身份驗證
	AppFriendVO getFeedAuth(long userId, long friendId, AppFriendVO friendVO);
	//通過好友分組id更新好友分組
	int updateFrindGroupByGroupId(Long updateGroupId, Long whereUserId, Long whereGroupId);
	//獲取分組好友
    List<Map<String, Object>> getFriendInfo(Long userId, Long groupId);
	//修改好友信息提示
    int updateFriendReceiveTip(Integer receiveTip, Long userId, Long friendId);
	//獲取好友信息列表
    List<Map<String,Object>> getFriendInfoList(long userId);
	//獲取分組好友的信息
    List<Map<String,Object>> getFriendInfoListByIdList(long userId, List<Long> userIdList);
	//好友列表緩存
    List<Map<String, Object>> cacheFriendInfo(long userId);

    /**
     * 获取好友列表（包含官方号）
     * @param userId 用户ID
     */
    List<Map<String, Object>> getFriendList(long userId);
	//修改數據庫中好友黑名單
    boolean updateFriendBlackFromDatabase(Long userId, Long friendId, Integer isBlack);
	//移出 黑名单
	boolean removeBlack(long userId, long destId) throws IOException;
	//获取黑名单
    List<Map<String,Object>> getBlackListFromDatabase(long userId);
	//刪除好友
    void delFriend(long userId, long destId) throws IOException;

	void logoutAccountByDeleteFriend(Long userId);

	//請求好友
    Result requestFriend(Long userId, long destId, String applyRemark);
	//好友交集
    Set<String> getMixFriend(long userId, long friendId, long replyUserId);
	//修改數據庫中好友備注
    boolean updateFriendRemarkFromDatabase(long userId, long friendId, String remark);
	//修改好友備注
    boolean updateFriendRemark(Long userId, long friendId, String remark);
	//修改好友狀態
    boolean updateFriendIsFriend(long userId, long friendId, Integer isFriend);
    //更新好友閲讀信息后的信息狀態
    boolean updateFriendSnapchat(long userId, long destId, Integer opt) throws IOException;
	//修改截屏通知
    boolean updateFriendScreen(long userId, long friendId, Integer opt) throws IOException;
	//獲取數據庫中好友
    Friend getFriendFromDatabase(long userId, long destId, Integer isFriend);
	//修改我的朋友圈狀態
    boolean updateFriendUfeedPriv(int priv, long userId, long friendId);
	//修改朋友圈
    boolean updateFriendfeedPriv(int priv, long userId, long friendId);
	//是否是好友
    boolean isFriend(long userId, long destId);
	//添加好友
    boolean addFriend(long userId, long destId, boolean isDouble);

    /**
     * 设置星标好友
     * @param userId
     * @param friendId
     * @return
     */
    Integer setStarFriend(Long userId, Long friendId);
	//好友交集
    Result getMutualFriends(long userId, long destId, int pageNo);

    /**
     * 当天新增的好友
     * @param userId 用户ID
     */
    List<Map<String,Object>> getTodayFriend(Long userId);
	//好友數量
    Integer sumFriendNum(long userId);
	//好友上綫
    Integer getFriendLimit();
	//好友請求
	Result acceptRequest(int destType, Long userId, long destId, Integer operateType);
	//獲取未上限并且不是好友的
	List<Long> getFriendNoLimit(Long userId, List<Long> userIdList);
	/**
	 * 批量添加手機通訊錄
	 * @param userId
	 * @throws IOException
	 */
	Result bulkAddFriend(Long userId , String applyRemark, List<Long> userIdList) ;

	//好友總數
	Integer statisticsFriendNum(Long userId);
}
