package org.springblade.feed.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.feed.model.dto.RecommendUserPageDTO;
import org.springblade.im.feed.entity.RecommendUser;
import org.springblade.im.feed.vo.RecommendUserVO;

import java.util.List;


/**
 * <p>
 * 名人堂 服务类
 * </p>
 *
 * @author azx
 * @since 2021-04-15
 */
public interface RecommendUserService extends IService<RecommendUser> {

    List<RecommendUserVO> getRecommendUserList(Long userId, RecommendUserPageDTO pageDTO);
}
