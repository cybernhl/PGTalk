package org.springblade.third.service;

import org.springblade.common.utils.ApiResult;
import org.springblade.third.model.dto.ThirdActivityDTO;
import org.springblade.third.model.dto.ThirdActivityExpenditureDTO;

public interface ThirdActivityApiService {
    /**
     * 保存活动记录
     *
     * @author Tyd
     * @date 2020-08-13 14:20
     */
    ApiResult saveActivityRecord(ThirdActivityDTO dto);

    /**
     * 购买抽奖次数
     *
     * @author Tyd
     * @date 2020/6/2 14:43
     */
    ApiResult activityExpenditure(ThirdActivityExpenditureDTO dto);

    ApiResult getUserInfo(String json);

}
