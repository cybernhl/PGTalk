package org.springblade.third.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.third.entity.ApplicationManager;

/**
 * <p>
 * 应用管理 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-15
 */
public interface ApplicationManagerService extends IService<ApplicationManager> {

    ApplicationManager getApplicationByAppId(String appId);
}
