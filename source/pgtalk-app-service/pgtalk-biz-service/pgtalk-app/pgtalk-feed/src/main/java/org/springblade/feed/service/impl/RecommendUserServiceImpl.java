package org.springblade.feed.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.feed.cache.RecommendUserCacheManager;
import org.springblade.feed.model.dto.RecommendUserPageDTO;
import org.springblade.feed.service.RecommendUserService;
import org.springblade.im.feed.entity.RecommendUser;
import org.springblade.im.feed.vo.RecommendUserVO;
import org.springblade.im.mapper.RecommendUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 名人堂 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-04-15
 */
@Service
public class RecommendUserServiceImpl extends ServiceImpl<RecommendUserMapper, RecommendUser> implements RecommendUserService {

    @Autowired
    private RecommendUserCacheManager recommendUserCacheManager;

    @Override
    public List<RecommendUserVO> getRecommendUserList(Long userId, RecommendUserPageDTO pageDTO) {
        IPage<?> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        if (pageDTO.getType() == 1) {
            boolean hasPopRecord = recommendUserCacheManager.hasPopRecord(userId);
            if (hasPopRecord) {
                return new ArrayList<>();
            }
        }
//        List<Long> friends = friendClient.getFriendIdList(userId).getData();
        Set<Long> userIdList = new HashSet<>();
        userIdList.add(userId);
//        userIdList.addAll(friends);
//        if (pageDTO.getShowType() == null || pageDTO.getShowType() == 0) {
//			Set<Long> subscribeIds = feedFansService.getSubscribeUserIdList(userId);
//			userIdList.addAll(subscribeIds);
//		}
        List<RecommendUserVO> list = baseMapper.selectRecommendUserList(page, new ArrayList<>(userIdList),userId);
        if (list.size() > 0 && pageDTO.getType() == 1) {
            // 更新弹框
            recommendUserCacheManager.updatePopRecord(userId);
        }
        return list;
    }
}
