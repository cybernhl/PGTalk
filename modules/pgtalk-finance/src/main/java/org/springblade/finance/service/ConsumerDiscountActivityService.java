package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.finance.model.vo.ComplaintDiscountVO;
import org.springblade.im.finance.entity.ConsumerDiscountActivity;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 消费优惠活动 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
public interface ConsumerDiscountActivityService extends IService<ConsumerDiscountActivity> {

    List<ConsumerDiscountActivity> getConsumerDiscountActivity(Long merchantId);

    List<ConsumerDiscountActivity> getConsumerDiscountActivity();

	DiscountActivityPayBO getDiscountBearMoney(Long userId, Long merchantId, BigDecimal amount, boolean isRecommend);

	BigDecimal getDiscountMoney(Long userId, Long merchantId, BigDecimal amount, boolean isRecommend);

    /**
     * 计算折扣
     *
     * @author Tyd
     * @date 2020-12-09 17:40
     */
    Result<ComplaintDiscountVO> calculateDiscount(Long userId, Long destId, Integer type);

    List<Long> getAllParticipant(String ids);
}
