package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.im.mapper.EmoticonsMapper;
import org.springblade.im.user.entity.Emoticons;
import org.springblade.user.service.EmoticonsService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Tyd
 * @date 2021/09/10 17:30
 */
@Service
public class EmoticonsServiceImpl extends ServiceImpl<EmoticonsMapper, Emoticons> implements EmoticonsService {

	@Override
	public List<Emoticons> getEmoticonsList() {
		return this.lambdaQuery().eq(Emoticons::getStatus, IsEnable.enabled.getCode()).orderByAsc(Emoticons::getSort, Emoticons::getCreateTime).list();
	}
}
