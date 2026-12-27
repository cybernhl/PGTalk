package org.springblade.third.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.third.entity.Application;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 应用程序 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-30
 */
public interface ApplicationService extends IService<Application> {

	Result<Map<String, Object>> main();

	Result<List<Application>> getApplicationList(Integer type);

	Application getThirdApplication(Integer type, String appType);
}
