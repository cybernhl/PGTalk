package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;

import java.math.BigDecimal;
import java.util.List;

/**
 * 消費贈送活動  實現類
 */
public interface ConsumerPresentationActivityService extends IService<ConsumerPresentationActivity> {

	/**
	 * 查看啓用活動
	 * @return
	 */
	List<ConsumerPresentationActivity> getConsumerPresentationActivity(Long merchantId);

	/**
	 * 消費贈送
	 * @param userId
	 * @param money
	 */
	void getSingleConsumerPresentation(Long userId,Long merchantId, BigDecimal money);
}
