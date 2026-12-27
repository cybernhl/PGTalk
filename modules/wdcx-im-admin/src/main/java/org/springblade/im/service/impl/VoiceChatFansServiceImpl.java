package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.entity.VoiceChatFans;
import org.springblade.im.mapper.VoiceChatFansMapper;
import org.springblade.im.service.IVoiceChatFansService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@Service
public class VoiceChatFansServiceImpl extends ServiceImpl<VoiceChatFansMapper, VoiceChatFans> implements IVoiceChatFansService {


	@Override
	public List<Map<String, Object>> selectVoiceFansCount(List<Long> userIdList) {
		return baseMapper.selectVoiceFansCount(userIdList);
	}
}
