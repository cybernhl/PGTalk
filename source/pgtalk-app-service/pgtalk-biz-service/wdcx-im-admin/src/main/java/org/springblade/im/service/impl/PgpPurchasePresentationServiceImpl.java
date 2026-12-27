package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.PgpPurchasePresentationDTO;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;
import org.springblade.im.activity.vo.PgpPurchasePresentationVO;
import org.springblade.im.mapper.PgpPurchasePresentationMapper;
import org.springblade.im.service.IPgpPurchasePresentationConditionService;
import org.springblade.im.service.IPgpPurchasePresentationService;
import org.springblade.im.wrapper.PgpActivityWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 購買PGP滿贈活動 實現類
 */
@Service
@Slf4j
public class PgpPurchasePresentationServiceImpl extends ServiceImpl<PgpPurchasePresentationMapper, PgpPurchasePresentation> implements IPgpPurchasePresentationService {

	@Autowired
	private IPgpPurchasePresentationConditionService pgpPurchasePresentationConditionService;



	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param presentationActivity
	 * @return
	 */
	@Override
	public IPage<PgpPurchasePresentationVO> selectPresentationPage(IPage<PgpPurchasePresentationVO> page, PgpPurchasePresentationDTO presentationActivity) {
		QueryWrapper<PgpPurchasePresentation> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.between(Func.isNotEmpty(presentationActivity.getSearchStartTime()) && Func.isNotEmpty(presentationActivity.getSearchEndTime()), PgpPurchasePresentation::getStartTime,presentationActivity.getSearchStartTime(),presentationActivity.getSearchEndTime())
			.eq(Func.isNotEmpty(presentationActivity.getId()),PgpPurchasePresentation::getId,presentationActivity.getId())
			.like(Func.isNotEmpty(presentationActivity.getActivityName()),PgpPurchasePresentation::getActivityName,presentationActivity.getActivityName())
			.eq(Func.isNotEmpty(presentationActivity.getActivityType()),PgpPurchasePresentation::getActivityType,presentationActivity.getActivityType())
			.eq(Func.isNotEmpty(presentationActivity.getStatus()),PgpPurchasePresentation::getStatus,presentationActivity.getStatus())
			.eq(PgpPurchasePresentation::getRechargeMode,presentationActivity.getRechargeMode())
			.orderByDesc(PgpPurchasePresentation::getCreateTime);

		return page.setRecords(baseMapper.selectPresentationPage(page,queryWrapper));
	}

	@Override
	public R<PgpPurchasePresentationVO> detail(PgpPurchasePresentation presentation) {

		PgpPurchasePresentation detail = this.getOne(Condition.getQueryWrapper(presentation));

		if (Func.isEmpty(detail)) {
			return R.fail("活動不存在");
		}

		PgpPurchasePresentationVO data = PgpActivityWrapper.build().entityVO(detail);
		List<PgpPurchasePresentationCondition> activityId = pgpPurchasePresentationConditionService.getListByActivityId(detail.getId());
		data.setPresentationConditionList(activityId);

		return R.data(data);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R submit(PgpPurchasePresentationDTO activity) {
		boolean save = saveOrUpdate(activity);
		if (save){
			Long activityId = activity.getId();
			List<PgpPurchasePresentationCondition> presentationConditionList = activity.getPresentationConditionList();
			if (!presentationConditionList.isEmpty() && presentationConditionList.size()>0){
				presentationConditionList.stream().forEach(item ->{
					item.setActivityId(activityId);
					pgpPurchasePresentationConditionService.saveOrUpdate(item);
				});
			}
		}
		return R.data(save);
	}
}
