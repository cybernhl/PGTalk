package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.live.entity.VoiceChatFans;
import org.springblade.im.live.vo.VoiceChatSubscribe;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
public interface VoiceChatFansMapper extends BaseMapper<VoiceChatFans> {

    List<VoiceChatSubscribe> getSubscribeList(Page<VoiceChatSubscribe> page, Long fansUserId);

    List<Map<String, Object>> selectFansList(IPage<Map<String, Object>> page, @Param("voiceUserId") Long voiceUserId);

    Integer selectFansCount(@Param("userId") Long userId);

	Integer selectSubscribeCount(@Param("userId")Long userId);

	List<Map<String, Object>> selectVoiceFansCount(@Param("userIdList")List<Long> userIdList);
}
