package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.entity.VoiceChatPayTemplate;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.mapper.VoiceChatPayTemplateMapper;
import org.springblade.live.service.VoiceChatPayTemplateService;
import org.springblade.live.service.VoiceChatUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 收费列表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-03-22
 */
@Service
public class VoiceChatPayTemplateServiceImpl extends ServiceImpl<VoiceChatPayTemplateMapper, VoiceChatPayTemplate> implements VoiceChatPayTemplateService {

    @Autowired
    private VoiceChatUserService voiceChatUserService;

    @Override
    public List<VoiceChatPayTemplate> payList(Long userId, Integer payType) {
        VoiceChatUser user = voiceChatUserService.getByUserId(userId);
        Integer isRecommend = null;
        if ((user == null) || user.getIsRecommend() == 0) {
            isRecommend = 0;
        }
        VoiceChatPayTemplate chatPayTemplate = new VoiceChatPayTemplate().setPayType(payType);
        if (isRecommend != null) {
            chatPayTemplate.setIsRecommend(isRecommend);
        }
        return baseMapper.selectList(new QueryWrapper<>(chatPayTemplate).orderByAsc("pay_money"));
    }

    @Override
    public VoiceChatPayTemplate payOne(Integer payType, Integer isRecommend) {
        return baseMapper.selectOne(new QueryWrapper<>(new VoiceChatPayTemplate().setPayType(payType).setIsRecommend(isRecommend)).last(" limit 1"));
    }

    @Override
    public Map<Integer, BigDecimal> getMinPayTemplate (Integer isRecommend) {
        List<Map<String,Object>> list = baseMapper.selectPayOne(isRecommend);
        Map<Integer, BigDecimal> data = new HashMap<>();
        for (Map<String,Object> map: list) {
            int payType = Integer.parseInt(map.get("payType").toString());
            BigDecimal payMoney = new BigDecimal(map.get("payMoney").toString());
            data.put(payType,payMoney);
        }
        return data;
    }
}
