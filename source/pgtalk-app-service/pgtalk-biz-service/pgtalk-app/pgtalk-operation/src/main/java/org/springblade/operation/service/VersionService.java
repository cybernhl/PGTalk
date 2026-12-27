package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.Version;
import org.springblade.common.utils.Result;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface VersionService extends IService<Version> {

    Result getUpdateVersion(String curversion, int device);

	Version getVersion(Integer device);

	Result hide(String curVersion, Integer device);
}
