package org.springblade.third.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.third.entity.MerchantManager;

/**
 * <p>
 * 商户管理 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-15
 */
public interface MerchantManagerService extends IService<MerchantManager> {

    MerchantManager getMerchantInfoByMchId(String mchId);
}
