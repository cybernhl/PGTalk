package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.dto.ConsumerPresentationActivityDTO;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.vo.ConsumerPresentationActivityVO;

/**
 * 消费贈送活动 服务类
 *
 * @author BladeX
 *
 */
public interface IConsumerPresentationActivityService extends IService<ConsumerPresentationActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param complaintPresentationActivity
	 * @return
	 */
	IPage<ConsumerPresentationActivityVO> selectConsumerPresentationActivityPage(IPage<ConsumerPresentationActivityVO> page, ConsumerPresentationActivityDTO complaintPresentationActivity);

	/**
	 * 详情
	 * @param activity
	 * @return
	 */
	R<ConsumerPresentationActivityVO> detail(ConsumerPresentationActivity activity);

	/**保存或修改提交
	 * @param activity
	 * @return
	 */
	R submit(ConsumerPresentationActivityDTO activity);

}
