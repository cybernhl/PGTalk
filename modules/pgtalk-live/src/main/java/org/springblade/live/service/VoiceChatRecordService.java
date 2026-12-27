package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.entity.VoiceChatRecord;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.user.entity.ImUser;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 声聊记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
public interface VoiceChatRecordService extends IService<VoiceChatRecord> {

    /**
     * 获取聊天用户记录列表
     *
     * @return 用户id
     */
    List<Long> getUserList(Long voiceChatUserId);

    /**
     * 生成订单
     *
     * @param userId        用户
     * @param voiceChatUser 声聊主播
     * @param chatType      聊天类型
     * @return 订单对象
     */
    VoiceChatRecord createRecord(Long userId, VoiceChatUser voiceChatUser, Integer chatType);

    /**
     * 生成订单
     *
     * @param userId        用户
     * @param voiceChatUser 声聊主播
     * @param chatType      聊天类型
     * @param orderStatus   0 创建 1 进行中 2 已结束
     * @return 订单对象
     */
    VoiceChatRecord createRecord(Long userId, VoiceChatUser voiceChatUser, Integer chatType, Integer orderStatus,BigDecimal consumeMoney);

    /**
     * 根据订单获取记录
     *
     * @param orderNumber 订单号
     * @return jilu
     */
    VoiceChatRecord getByOrderNumber(String orderNumber);

    /**
     * 更新记录
     *
     * @param record 订单号
     * @return 是否成功
     */
    boolean updateRecord(LocalDateTime endTime, VoiceChatRecord record, BigDecimal consumeMoney);

    /**
     * 获取订单
     *
     * @param userId      用户
     * @param voiceUserId 声聊主播Id
     * @return 记录
     */
    List<VoiceChatRecord> getChatRecord(Long userId, Long voiceUserId);

    /**
     * 获取聊天j记录数
     *
     * @param userId      用户
     * @param voiceUserId 主播
     * @return 数量
     */
    int getChatRecordCount(Long userId, Long voiceUserId);

    /**
     * 获取声聊收益明细
     *
     * @param userId    登录用户
     * @param pageDTO 分页
     * @return 收益列表
     */
    List<Map<String, Object>> getVoiceChatRecordGroup(Long userId, PageDTO pageDTO);

    /**
     * @param userId 总收益
     * @return 收益金额
     */
    BigDecimal statisticsTotalIncome(Long userId);

    /**
     * 是否有音视频记录
     * @return 是否有记录
     */
    boolean hasRecords(long userId,int chatType);

	/**
	 * 排行榜
	 * @param dto
	 * @return
	 */
	Result<List<LeaderboardVO>> voiceChatLeaderboard(LeaderboardSearchDTO dto);

	/**
	 * 我的排行榜
	 * @param userId
	 * @param pageDTO
	 * @return
	 */
	Result<List<LeaderboardVO>> myLeaderboard(Long userId, PageDTO pageDTO);
}
