package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.live.entity.LiveCaveat;

import java.util.List;

/**
 * <p>
 * 直播警告 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-30
 */
public interface LiveCaveatService extends IService<LiveCaveat> {

    List<String> getLiveCaveat(String language);
}
