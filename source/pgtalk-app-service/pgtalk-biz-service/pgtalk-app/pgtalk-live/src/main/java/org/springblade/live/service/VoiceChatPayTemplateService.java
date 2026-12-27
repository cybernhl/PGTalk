package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.live.entity.VoiceChatPayTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 收费列表 服务类
 * </p>
 *
 * @author azx
 * @since 2021-03-22
 */
public interface VoiceChatPayTemplateService extends IService<VoiceChatPayTemplate> {

    /**
     * 获取收费列表
     *
     * @param userId  用户Id
     * @param payType 0 ： 文字 1： 音频  2 视频
     * @return VoiceChatPayTemplate
     */
    List<VoiceChatPayTemplate> payList(Long userId, Integer payType);

    /**
     * 获取收费
     *
     * @param payType     0 ： 文字 1： 音频  2 视频
     * @param isRecommend 是否推荐
     * @return VoiceChatPayTemplate
     */
    VoiceChatPayTemplate payOne(Integer payType, Integer isRecommend);

    /**
     * 获取收费
     *
     * @param isRecommend 是否推荐
     * @return VoiceChatPayTemplate
     */
    Map<Integer, BigDecimal>  getMinPayTemplate(Integer isRecommend);
}
