package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.PgpPurchasePresentationDTO;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.vo.PgpPurchasePresentationVO;
import org.springblade.im.service.IPgpPurchasePresentationService;
import org.springblade.im.wrapper.PgpActivityWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 購點PGP贈送活動 控制器
 *
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/purchaseactivity")
@Api(value = "Pgp活动", tags = "購點活动接口")
public class PgpDiscountActivityController extends BladeController {

	private final IPgpPurchasePresentationService pgpPurchasePresentationService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入PgpPurchasePresentation")
	public R<PgpPurchasePresentationVO> detail(PgpPurchasePresentation purchaseActivity) {
		return pgpPurchasePresentationService.detail(purchaseActivity);
	}

	/**
	 * 分页 購點贈送活動
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入PgpPurchasePresentation")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "activityName_like", value = "活动名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
	})
	public R<IPage<PgpPurchasePresentationVO>> list(PgpPurchasePresentation purchaseActivity, Query query) {
		IPage<PgpPurchasePresentation> pages = pgpPurchasePresentationService.page(Condition.getPage(query), Condition.getQueryWrapper(purchaseActivity));
		return R.data(PgpActivityWrapper.build().pageVO(pages));
	}

	/**
	 * 自定义分页 購點贈送活動
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "活動列表", notes = "传入PgpPurchasePresentation")
	public R<IPage<PgpPurchasePresentationVO>> page(PgpPurchasePresentationDTO presentationActivity, Query query) {
		IPage<PgpPurchasePresentationVO> pages = pgpPurchasePresentationService.selectPresentationPage(Condition.getPage(query), presentationActivity);
		return R.data(pages);
	}

	/**
	 * 新增 購點贈送活動
	 */
	@ApiLog("新增  購點贈送活動")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入purchaseActivity")
	public R save(@Valid @RequestBody PgpPurchasePresentationDTO purchaseActivity) {
		return R.status(pgpPurchasePresentationService.save(purchaseActivity));
	}

	/**
	 * 修改 購點贈送活動
	 */
	@ApiLog("启用/停用 購點贈送活動")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "启用/停用 購點贈送活動", notes = "传入 id, status")
	public R update(@Valid @RequestBody PgpPurchasePresentation purchaseActivity) {
		purchaseActivity.setOperator(AuthUtil.getUserName());
		return R.status(pgpPurchasePresentationService.updateById(purchaseActivity));
	}

	/**
	 * 新增或修改 購點贈送活動
	 */
	@ApiLog("新增或修改  購點贈送活動")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入purchaseActivity")
	public R submit(@Valid @RequestBody PgpPurchasePresentationDTO purchaseActivity) {
		purchaseActivity.setOperator(AuthUtil.getUserName());
		return R.data(pgpPurchasePresentationService.submit(purchaseActivity));
	}

	/**
	 * 删除購點贈送活動
	 */
	@ApiLog("删除  購點贈送活動")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(pgpPurchasePresentationService.removeByIds(Func.toLongList(ids)));
	}

}
