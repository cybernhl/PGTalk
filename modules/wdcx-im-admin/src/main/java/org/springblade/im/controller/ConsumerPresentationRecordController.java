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
import org.springblade.im.activity.entity.ConsumerPresentationRecord;
import org.springblade.im.activity.vo.ConsumerPresentationRecordVO;
import org.springblade.im.service.IConsumerPresentationRecordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 消費贈送活動記錄 控制器
 *
 *
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/consumerpresentationrecord")
@Api(value = "消費贈送活動記錄", tags = "消費贈送活動記錄接口")
public class ConsumerPresentationRecordController extends BladeController {

	private IConsumerPresentationRecordService consumerPresentationRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "傳入consumerPresentationRecord")
	public R<ConsumerPresentationRecord> detail(ConsumerPresentationRecord consumerPresentationRecord) {
		ConsumerPresentationRecord detail = consumerPresentationRecordService.getOne(Condition.getQueryWrapper(consumerPresentationRecord));
		return R.data(detail);
	}

	/**
	 * 分页 消費滿贈活動記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "傳入consumerPresentationRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId_equal", value = "用戶Id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "giftType_equal", value = "贈送方式", paramType = "query", dataType = "int"),
	})
	public R<IPage<ConsumerPresentationRecord>> list(@RequestParam Map<String, Object>consumerPresentationRecord, Query query) {
		IPage<ConsumerPresentationRecord> page = consumerPresentationRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(consumerPresentationRecord,ConsumerPresentationRecord.class)
		.lambda().orderByDesc(ConsumerPresentationRecord::getCreateTime));
		return R.data(page);
	}

	/**
	 * 自定义分页 消費滿贈活動記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "消費滿贈活動記錄", notes = "傳入consumerPresentationRecord")
	public R<IPage<ConsumerPresentationRecordVO>> page(ConsumerPresentationRecordVO consumerPresentationRecord, Query query) {
		IPage<ConsumerPresentationRecordVO> pages = consumerPresentationRecordService.selectConsumerPresentationRecordPage(Condition.getPage(query), consumerPresentationRecord);
		return R.data(pages);
	}
}
