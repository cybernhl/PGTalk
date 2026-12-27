package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.Top;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface TopService extends IService<Top> {

    int deleteTop(long userId, long destId, int destType);

    boolean deleteTop(Long userId);

    boolean addTop(long userId, long destId, int destType);

    List<Top> getTopList(Long userId);
}
