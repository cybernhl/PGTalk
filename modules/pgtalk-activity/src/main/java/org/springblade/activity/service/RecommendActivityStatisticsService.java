package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.activity.model.dto.RecommendActivitySearchDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.RecommendActivityStatistics;

import java.math.BigDecimal;

/**
 * <p>
 * 推荐活动統計 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface RecommendActivityStatisticsService extends IService<RecommendActivityStatistics> {

    /**
     * 累计回馈
     * @param userId
     * @param level
     * @param amount
     */
    void processingRecommendedActivityStatistics(Long userId, Integer level, BigDecimal amount);

    /**
     * 推荐活动统计
     *
     * @param recommendActivitySearchDTO
     * @return
     */
    Result recommendActivityStatistics(RecommendActivitySearchDTO recommendActivitySearchDTO);

	/**
	 * 累計推薦人數
	 *
	 */
    void handlingRecommendNum(Long recommendUserId, Long createTime);
}
