package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.TopMapper;
import org.springblade.im.user.entity.Top;
import org.springblade.user.service.TopService;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class TopServiceImpl extends ServiceImpl<TopMapper, Top> implements TopService {

    @Override
    public int deleteTop(long userId, long destId, int destType) {
        return baseMapper.delete(new QueryWrapper<>(new Top().setUserId(userId).setDestId(destId).setDestType(destType)));
    }

	@Override
	public boolean deleteTop(Long userId) {
		return this.remove(Wrappers.<Top>lambdaQuery().eq(Top::getUserId, userId).or().eq(Top::getDestId, userId));
	}

    @Override
    public boolean addTop(long userId, long destId, int destType) {
        Top top = new Top();
        top.setUserId(userId);
        top.setDestId(destId);
        top.setDestType(destType);
        return save(top);
    }

    @Override
    public List<Top> getTopList(Long userId) {
        return baseMapper.selectList(new QueryWrapper<>(new Top().setUserId(userId)));
    }
}
