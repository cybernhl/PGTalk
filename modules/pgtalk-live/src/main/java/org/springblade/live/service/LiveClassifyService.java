package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveClassify;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 直播分类 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
public interface LiveClassifyService extends IService<LiveClassify> {

    Result<List<Map<String,Object>>> liveClassify();
}
