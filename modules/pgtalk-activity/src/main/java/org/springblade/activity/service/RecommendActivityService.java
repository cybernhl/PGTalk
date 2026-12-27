package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.RecommendActivity;

import java.util.List;

/**
 * <p>
 * 推荐活动 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface RecommendActivityService extends IService<RecommendActivity> {

    /**
     * 启用 推荐活动
     * @return
     */
    List<RecommendActivity> getRecommendActivityList();

    /**
     * 发放奖金
     *
     * @param userId
     */
    void handlingRecommendedActivities(Long userId);
}
