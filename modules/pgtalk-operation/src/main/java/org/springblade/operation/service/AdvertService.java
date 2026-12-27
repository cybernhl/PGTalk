package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.Advert;
import org.springblade.common.utils.Result;

/**
 * <p>
 * 广告管理 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface AdvertService extends IService<Advert> {

    Result advertList(Integer advertType, Integer appType);

    Result<Advert> detail(Long advertId);
}
