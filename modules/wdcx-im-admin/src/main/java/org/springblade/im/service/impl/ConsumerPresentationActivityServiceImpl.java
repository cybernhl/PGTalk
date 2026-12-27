package org.springblade.im.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConsumerPresentationActivityDTO;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.entity.ConsumerPresentationActivityCondition;
import org.springblade.im.activity.vo.ConsumerPresentationActivityVO;
import org.springblade.im.mapper.ConsumerPresentationActivityMapper;
import org.springblade.im.service.IConsumerPresentationActivityConditionService;
import org.springblade.im.service.IConsumerPresentationActivityService;
import org.springblade.im.wrapper.ConsumerPresentationActivityWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springblade.core.cache.constant.CacheConstant.PARAM_CACHE;

/**
 * 消费贈送活动 服务实现类
 */
@Service
public class ConsumerPresentationActivityServiceImpl extends ServiceImpl<ConsumerPresentationActivityMapper, ConsumerPresentationActivity> implements IConsumerPresentationActivityService {

	@Autowired
	private IConsumerPresentationActivityConditionService presentationActivityConditionService;

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param complaintPresentationActivity
	 * @return
	 */
	@Override
	public IPage<ConsumerPresentationActivityVO> selectConsumerPresentationActivityPage(IPage<ConsumerPresentationActivityVO> page, ConsumerPresentationActivityDTO complaintPresentationActivity) {
		QueryWrapper<ConsumerPresentationActivity> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.between(Func.isNotEmpty(complaintPresentationActivity.getStartTime()) && Func.isNotEmpty(complaintPresentationActivity.getEndTime()),ConsumerPresentationActivity::getStartTime,complaintPresentationActivity.getStartTime(), complaintPresentationActivity.getEndTime())
			.like(Func.isNotEmpty(complaintPresentationActivity.getActivityName()),ConsumerPresentationActivity::getActivityName,complaintPresentationActivity.getActivityName())
			.eq(Func.isNotEmpty(complaintPresentationActivity.getStatus()),ConsumerPresentationActivity::getStatus,complaintPresentationActivity.getStatus())
			.orderByDesc(ConsumerPresentationActivity::getCreateTime);
		return page.setRecords(baseMapper.selectConsumerPresentationPage(page,queryWrapper));
	}

	/**
	 * 详情
	 *
	 * @param activity
	 * @return
	 */
	@Override
	public R<ConsumerPresentationActivityVO> detail(ConsumerPresentationActivity activity) {

		ConsumerPresentationActivity detail = this.getOne(Condition.getQueryWrapper(activity));

		if (Func.isEmpty(detail)) {
			return R.fail("活動不存在");
		}
		ConsumerPresentationActivityVO data = ConsumerPresentationActivityWrapper.build().entityVO(detail);
		List<ConsumerPresentationActivityCondition> listByActivityId = presentationActivityConditionService.getListByActivityId(detail.getId());
		data.setConsumerPresentationList(listByActivityId);
		return R.data(data);
	}

	/**
	 * 保存或修改提交
	 *
	 * @param activity
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public R submit(ConsumerPresentationActivityDTO activity) {
		boolean save = saveOrUpdate(activity);
		if (save){
			Long activityId = activity.getId();
			List<ConsumerPresentationActivityCondition> listByActivityId = activity.getConsumerPresentationList();
			if (!listByActivityId.isEmpty() && listByActivityId.size() >0){
				listByActivityId.stream().forEach(item ->{
					item.setActivityId(activityId);
					presentationActivityConditionService.saveOrUpdate(item);
				});
			}
		}
		return R.data(save);
	}
}
