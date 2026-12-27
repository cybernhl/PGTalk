package org.springblade.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.live.entity.VoiceChatFans;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
public interface IVoiceChatFansService extends IService<VoiceChatFans> {

	List<Map<String, Object>> selectVoiceFansCount(List<Long> userIdList);
}
