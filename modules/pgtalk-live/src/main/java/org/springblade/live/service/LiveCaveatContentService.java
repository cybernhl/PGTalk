package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.live.entity.LiveCaveatContent;

import java.util.List;

/**
 * <p>
 * 直播警告内容 服务类
 * </p>
 *
 * @author azx
 * @since 2021-01-30
 */
public interface LiveCaveatContentService extends IService<LiveCaveatContent> {

    List<String> getLiveCaveat(String language);
}
