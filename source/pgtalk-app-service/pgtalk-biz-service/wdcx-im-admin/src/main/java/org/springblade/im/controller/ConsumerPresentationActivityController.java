package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConsumerPresentationActivityDTO;
import org.springblade.im.activity.entity.ConsumerPresentationActivity;
import org.springblade.im.activity.vo.ConsumerPresentationActivityVO;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.service.IConsumerPresentationActivityService;
import org.springblade.im.user.entity.Business;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消费贈送活动 控制器
 *
 * @author BladeX
 * @since 2020-12-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/complaintpresentationactivity")
@Api(value = "消费贈送活动", tags = "消费贈送动活动接口")
public class ConsumerPresentationActivityController extends BladeController {

	private final IConsumerPresentationActivityService presentationActivityService;

	private final IBusinessService businessService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入id")
	public R<ConsumerPresentationActivityVO> detail(ConsumerPresentationActivity consumerPresentationActivity) {
		return presentationActivityService.detail(consumerPresentationActivity);
	}

	/**
	 * 分页 消费贈送活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "消费贈送活动列表", notes = "傳入presentationActivityService")
	public R<IPage<ConsumerPresentationActivity>> list(@ApiIgnore @RequestParam Map<String, Object> complaintPresentationActivity, Query query) {
		IPage<ConsumerPresentationActivity> pages = presentationActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(complaintPresentationActivity, ConsumerPresentationActivity.class).lambda().orderByDesc(ConsumerPresentationActivity::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 消费贈送活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "傳入presentationActivityService")
	public R<IPage<ConsumerPresentationActivityVO>> page(ConsumerPresentationActivityDTO complaintPresentationActivity, Query query) {
		IPage<ConsumerPresentationActivityVO> pages = presentationActivityService.selectConsumerPresentationActivityPage(Condition.getPage(query),complaintPresentationActivity );
		return R.data(pages);
	}

	/**
	 * 新增 消费贈送活动
	 */
	@ApiLog("新增 消费贈送活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "傳入presentationActivityService")
	public R save(@Valid @RequestBody ConsumerPresentationActivity complaintDiscountActivity) {
		R checkProportion = checkProportion(complaintDiscountActivity.getBusinessProportion());
		if (!checkProportion.isSuccess()){
			return checkProportion;
		}
		R checkParticipant = checkParticipant(complaintDiscountActivity.getParticipant());
		if (!checkParticipant.isSuccess()){
			return checkParticipant;
		}
		return R.status(presentationActivityService.save(complaintDiscountActivity));
	}

	/**
	 * 修改 消费贈送活动
	 */
	@ApiLog("启用/停用 消费贈送活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "启用/停用 消费贈送活动", notes = "传入 id, status")
	public R update(@Valid @RequestBody ConsumerPresentationActivity complaintDiscountActivity) {
		complaintDiscountActivity.setOperator(AuthUtil.getUserName());
		return R.status(presentationActivityService.updateById(complaintDiscountActivity));
	}

	/**
	 * 新增或修改 消费贈送活动
	 */
	@ApiLog("新增或修改 消费贈送活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "傳入presentationActivityService")
	public R submit(@Valid @RequestBody ConsumerPresentationActivityDTO complaintDiscountActivity) {
		complaintDiscountActivity.setOperator(AuthUtil.getUserName());
		R checkProportion = checkProportion(complaintDiscountActivity.getBusinessProportion());
		if (!checkProportion.isSuccess()){
			return checkProportion;
		}
		R checkParticipant = checkParticipant(complaintDiscountActivity.getParticipant());
		if (!checkParticipant.isSuccess()){
			return checkParticipant;
		}
		return R.data(presentationActivityService.submit(complaintDiscountActivity));
	}

	/**
	 * 删除 消费贈送活动
	 */
	@ApiLog("删除 消费贈送活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(presentationActivityService.removeByIds(Func.toLongList(ids)));
	}

	private R checkProportion (Integer ptProportion) {
		if (ptProportion != null && (ptProportion < 0 || ptProportion > 100)) {
			return R.fail("PT比例配置錯誤");
		}
		return R.success("");
	}

	public R checkParticipant(String participant) {
		List<Long> userIds = Func.toLongList(participant);
		List<Long> list = businessService.lambdaQuery().in(Business::getUserId, userIds).eq(Business::getStatus, IsEnable.enabled.getCode()).list().stream().map(Business::getUserId).collect(Collectors.toList());
		if (list.size() == 0) {
			return R.fail(participant + "此用戶ID非商家或非正確的用戶ID");
		}
		List<Long> doesNotExist = userIds.stream().filter(item -> !list.contains(item)).distinct().collect(Collectors.toList());
		if (doesNotExist.size() > 0) {
			return R.fail(Func.join(doesNotExist) + "此用戶ID非商家或非正確的用戶ID");
		}
		return R.status(true);
	}

}
