package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.PgpPresentationRecord;
import org.springblade.im.activity.vo.PgpPresentationRecordVO;
import org.springblade.im.service.IPgpPresentationRecordService;
import org.springblade.im.wrapper.PgpActivityRecordWrapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 購點贈送記錄 控制器
 *
 * @author BladeX
 *
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/pgppresentationrecords")
@Api(value = "購點贈送記錄", tags = "購點贈送記錄")
public class PgpPresentationRecordController extends BladeController {

	private IPgpPresentationRecordService pgpPresentationRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入presentationRecord")
	public R<PgpPresentationRecordVO> detail(PgpPresentationRecord presentationRecord) {
		PgpPresentationRecord detail = pgpPresentationRecordService.getOne(Condition.getQueryWrapper(presentationRecord));
		return R.data(PgpActivityRecordWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 購點贈送記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入presentationRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "activityId_equal", value = "關聯活動Id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "userId_equal", value = "用戶Id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "giftType_equal", value = "贈送方式", paramType = "query", dataType = "int"),
	})
	public R<IPage<PgpPresentationRecord>> list(@RequestParam Map<String, Object> presentationRecord, Query query) {
		IPage<PgpPresentationRecord> pages = pgpPresentationRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(presentationRecord,PgpPresentationRecord.class)
			.lambda().orderByDesc(PgpPresentationRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 購點贈送記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "購點贈送記錄", notes = "传入activityRecord")
	public R<IPage<PgpPresentationRecordVO>> page(PgpPresentationRecordVO presentationRecord, Query query) {
		IPage<PgpPresentationRecordVO> pages = pgpPresentationRecordService.selectPgpPresentationRecorPage(Condition.getPage(query), presentationRecord);
		return R.data(pages);
	}


}
