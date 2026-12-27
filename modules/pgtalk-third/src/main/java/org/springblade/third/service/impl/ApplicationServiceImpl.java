package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.ApplicationMapper;
import org.springblade.im.third.entity.Application;
import org.springblade.third.service.ApplicationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 应用程序 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-30
 */
@Service
public class ApplicationServiceImpl extends ServiceImpl<ApplicationMapper, Application> implements ApplicationService {

	private Application getFloatingWindowApplication() {
		return this.lambdaQuery()
			.eq(Application::getShowPosition, 1)
			.one();
	}

    @Override
    public Result<Map<String, Object>> main() {
		Application floatingWindowApplication = getFloatingWindowApplication();
		Map<String, Object> result = Maps.newHashMap();
		if (Func.isNotEmpty(floatingWindowApplication) && IsEnable.isEnable(floatingWindowApplication.getStatus())) {
			result.put("isEnableApplication", true);
			result.put("applicationMainLogo", floatingWindowApplication.getAppLogo());
			result.put("appName", floatingWindowApplication.getName());
			result.put("openType", floatingWindowApplication.getOpenType());
			result.put("appUrl", floatingWindowApplication.getAppUrl());
			result.put("carryToken", floatingWindowApplication.getCarryToken());
			result.put("appType", floatingWindowApplication.getAppType());
			result.put("extendData", floatingWindowApplication.getExtendData());
			result.put("directOpen", floatingWindowApplication.getDirectOpen());
			result.put("isShowJumpTips", floatingWindowApplication.getIsShowJumpTips());
			result.put("jumpTips", floatingWindowApplication.getJumpTips());
		} else {
			result.put("isEnableApplication", false);
		}
        return Result.createSuccessData(result);
    }

    @Override
    public Result<List<Application>> getApplicationList(Integer type) {
		List<Application> list = this.lambdaQuery().eq(Application::getBizType, type)
			.eq(Application::getStatus, IsEnable.enabled.getCode())
			.eq(Application::getShowPosition, 0)
			.eq(Application::getDirectOpen, 0)
			.orderByAsc(Application::getSort, Application::getCreateTime).list();
        return Result.createSuccessData(list);
    }

	@Override
	public Application getThirdApplication(Integer type, String appType) {
		return this.lambdaQuery().eq(Application::getBizType, type)
			.eq(Application::getStatus, IsEnable.enabled.getCode())
			.eq(Application::getAppType, appType)
			.orderByAsc(Application::getSort, Application::getCreateTime).last("Limit 1").one();
	}
}
