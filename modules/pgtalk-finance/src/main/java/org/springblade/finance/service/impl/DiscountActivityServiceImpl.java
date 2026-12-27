package org.springblade.finance.service.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.ConsumerDiscountActivityService;
import org.springblade.finance.service.DiscountActivityService;
import org.springblade.im.finance.entity.ConsumerDiscountActivity;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 优惠活动
 *
 * @author Tyd
 * @date 2020/12/30 10:33
 */
@Service
public class DiscountActivityServiceImpl implements DiscountActivityService {

    @Autowired
    private ConsumerDiscountActivityService consumerDiscountActivityService;

    @Autowired
    private IAppUserClient appUserClient;

    @Override
    public Result getDiscountActivityMain() {
        String isEnable = Func.toStr(ParamCache.getValue(SysConfigEnum.是否开启优惠活动.getCode()), "false");
        String discountActivityLogo = Func.toStr(ParamCache.getValue(SysConfigEnum.优惠活动LOGO.getCode()), "");
        Map<String, String> result = Maps.newHashMap();
        result.put("isEnableDiscountActivity", isEnable);
        result.put("discountActivityLogo", discountActivityLogo);
        return Result.createSuccessData(result);
    }


    @Override
    public Result<PgPage<Map<String, Object>>> getDiscountActivityBusinessList(String name, Integer pageNo) {
        List<ConsumerDiscountActivity> consumerDiscountActivity = consumerDiscountActivityService.getConsumerDiscountActivity();
        Set<String> memberIds = new HashSet<>();
        for (ConsumerDiscountActivity activity : consumerDiscountActivity) {
            String[] split = StringUtils.split(activity.getParticipant(), ",");
            memberIds.addAll(Lists.newArrayList(split));
        }
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String, Object>> businessPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo,10);
        businessPage.setRecords(Lists.newArrayList());
        if (memberIds.size() == 0) {
            return Result.createSuccessData(PgPage.of(businessPage));
        }
        businessPage.setRecords(appUserClient.getBusinessPage(name, memberIds, pageNo).getData());
        return Result.createSuccessData(PgPage.of(businessPage));
    }
}
