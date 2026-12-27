package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.live.entity.LiveAgentWithdraw;
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.vo.LiveRoomRecordVO;
import org.springblade.im.live.vo.LiveUserVO;
import org.springblade.im.model.excel.LiveAgentWithdrawExcelVo;
import org.springblade.im.model.excel.LiveConsumptionRecordExcelVo;
import org.springblade.im.model.excel.LiveRoomRecordExcelVo;
import org.springblade.im.model.excel.LiveUserExcelVo;
import org.springblade.im.service.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 直播代理商管理
 *
 * @author Tyd
 * @date 2020/08/03 16:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/liveAgent")
@Api(value = "直播代理商管理", tags = "直播代理商管理接口")
public class LiveAgentManagerController extends BladeController {

	private final ILiveUserService liveUserService;
	private final ILiveConsumptionRecordService liveConsumptionRecordService;
	private final ILiveRoomRecordService liveRoomRecordService;
	private final ILiveClassifyService liveClassifyService;
	private final ILiveAgentWithdrawService liveAgentWithdrawService;

	@GetMapping("/getAgentAuthorList")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "主播列表", notes = "传入walletHistory")
	public R<IPage<LiveUserVO>> getAgentAuthorList(LiveUserDTO liveUserDTO, Query query) {
		liveUserDTO.setAgentId(AuthUtil.getUserId());
		return R.data(liveUserService.getAgentAuthorList(Condition.getPage(query), liveUserDTO));
	}

	@GetMapping("/agentAuthorExport")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "导出代理商播主列表", notes = "传入liveUserDTO")
	public void agentAuthorExport(LiveUserDTO liveUserDTO, HttpServletResponse response) {
		liveUserDTO.setAgentId(AuthUtil.getUserId());
		List<LiveUserExcelVo> list = liveUserService.exportAuthorList(liveUserDTO);
		ExcelUtil.export(response, "主播列表" + DateUtil.time(), "主播列表", list, LiveUserExcelVo.class);
	}

	@GetMapping("/consumptionList")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "直播消费记录", notes = "传入liveConsumptionRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "anchorId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "liveId_equal", value = "直播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "giftName_like", value = "礼物名字", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveConsumptionRecord>> consumptionList(@ApiIgnore @RequestParam Map<String, Object> liveConsumptionRecord, Query query) {
		List<Long> anchorList = liveUserService.getAgentAnchorList(AuthUtil.getUserId());
		IPage<LiveConsumptionRecord> pages = Condition.getPage(query);
		if (anchorList.size() > 0) {
			pages = liveConsumptionRecordService.page(pages,
				Condition.getQueryWrapper(liveConsumptionRecord, LiveConsumptionRecord.class)
					.lambda()
					.in(LiveConsumptionRecord::getAnchorId, anchorList)
					.orderByDesc(LiveConsumptionRecord::getCreateTime));
		}
		return R.data(pages);
	}

	@GetMapping("/agentConsumptionRecordExport")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "导出代理商禮物打賞記錄", notes = "传入liveConsumptionRecord")
	public void agentConsumptionRecordExport(@ApiIgnore @RequestParam Map<String, Object> liveConsumptionRecord, HttpServletResponse response) {
		List<LiveConsumptionRecordExcelVo> list = liveConsumptionRecordService.exportAgentLiveConsumptionRecord(liveConsumptionRecord);
		ExcelUtil.export(response, "禮物打賞記錄" + DateUtil.time(), "禮物打賞記錄", list, LiveConsumptionRecordExcelVo.class);
	}

	@GetMapping("/liveRoomRecordList")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "直播记录", notes = "传入liveRoomRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "liveClassifyId_equal", value = "直播类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "roomType_equal", value = "房间类型", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveRoomRecordVO>> liveRoomRecordList(@ApiIgnore @RequestParam Map<String, Object> liveRoomRecord, Query query) {
		return R.data(liveRoomRecordService.getAgentLiveRoomRecord(Condition.getPage(query), liveRoomRecord));
	}

	@GetMapping("/agentRoomRecordExport")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "导出代理商直播記錄", notes = "传入liveRoomRecord")
	public void agentRoomRecordExport(@ApiIgnore @RequestParam Map<String, Object> liveRoomRecord, HttpServletResponse response) {
		List<LiveRoomRecordExcelVo> list = liveRoomRecordService.exportAgentLiveRoomRecord(liveRoomRecord);
		ExcelUtil.export(response, "直播記錄" + DateUtil.time(), "直播記錄", list, LiveRoomRecordExcelVo.class);
	}

	@GetMapping("/getLiveClassifyList")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "直播类型")
	public R<Map<Long, String>> getLiveClassifyList() {
		return R.data(liveClassifyService.getLiveClassifyMap());
	}

	/**
	 * 直播声聊代理商提现列表
	 */
	@GetMapping("/agentLiveWithdrawList")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "直播声聊代理商提现列表", notes = "传入liveAgentWithdraw")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态 0 待审核 1 审核成功 2 审核失败 3 结算已完成", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "withdrawType_equal", value = "提现类型 0 直播 1 声聊", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "checkoutPeriod_equal", value = "结算类型 1 每周 2 每半月 3 每月", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "id", value = "结算单号", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveAgentWithdraw>> agentLiveWithdrawList(@ApiIgnore @RequestParam Map<String, Object>  liveAgentWithdraw, Query query) {
		IPage<LiveAgentWithdraw> pages = liveAgentWithdrawService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveAgentWithdraw, LiveAgentWithdraw.class)
				.lambda()
				.eq(LiveAgentWithdraw::getUserId, AuthUtil.getUserId())
				.orderByDesc(LiveAgentWithdraw::getCreateTime));
		return R.data(pages);
	}

	@GetMapping("/exportLiveAgentWithdraw")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "导出直播声聊代理商提现記錄", notes = "传入liveRoomRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态 0 待审核 1 审核成功 2 审核失败 3 结算已完成", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "withdrawType_equal", value = "提现类型 0 直播 1 声聊", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "checkoutPeriod_equal", value = "结算类型 1 每周 2 每半月 3 每月", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "id", value = "结算单号", paramType = "query", dataType = "string"),
	})
	public void exportLiveAgentWithdraw(@ApiIgnore @RequestParam Map<String, Object>  liveAgentWithdraw, HttpServletResponse response) {
		List<LiveAgentWithdrawExcelVo> list = liveAgentWithdrawService.exportLiveAgentWithdraw(Condition.getQueryWrapper(liveAgentWithdraw, LiveAgentWithdraw.class)
			.lambda()
			.orderByDesc(LiveAgentWithdraw::getCreateTime));
		ExcelUtil.export(response, "結算報表" + DateUtil.time(), "結算報表", list, LiveAgentWithdrawExcelVo.class);
	}
}
