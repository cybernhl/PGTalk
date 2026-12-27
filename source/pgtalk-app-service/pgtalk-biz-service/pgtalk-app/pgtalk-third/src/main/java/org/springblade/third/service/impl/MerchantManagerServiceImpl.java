package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.MerchantManagerMapper;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.third.service.MerchantManagerService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 商户管理 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-15
 */
@Service
public class MerchantManagerServiceImpl extends ServiceImpl<MerchantManagerMapper, MerchantManager> implements MerchantManagerService {

    @Override
    public MerchantManager getMerchantInfoByMchId(String mchId) {
		return this.lambdaQuery().eq(MerchantManager::getMchId, mchId).one();
    }
}
