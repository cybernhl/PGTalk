package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.model.excel.VoiceChatRecordExcelVo;
import org.springblade.im.model.excel.VoiceChatUserAgentExcelVo;
import org.springblade.im.live.dto.VoiceChatRecordSearchDTO;
import org.springblade.im.live.vo.VoiceChatRecordVO;
import org.springblade.im.live.vo.VoiceChatUserVO;
import org.springblade.im.service.IVoiceChatRecordService;
import org.springblade.im.service.IVoiceChatUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 声聊代理商管理
 *
 * @author Tyd
 * @date 2021/05/18 15:16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/voiceChatAgent")
@Api(value = "声聊代理商管理", tags = "声聊代理商管理接口")
public class VoiceChatAgentManagerController {

	private IVoiceChatUserService voiceChatUserService;

	private IVoiceChatRecordService voiceChatRecordService;

	@GetMapping("/getAgentAuthorList")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "主播列表", notes = "传入walletHistory")
	public R<IPage<VoiceChatUserVO>> getAgentAuthorList(VoiceChatUserVO voiceChatUser, Query query) {
		voiceChatUser.setAgentId(AuthUtil.getUserId());
		IPage<VoiceChatUserVO> pages = voiceChatUserService.selectVoiceChatUserPage(Condition.getPage(query), voiceChatUser);
		return R.data(pages);
	}

	@GetMapping("/agentAuthorExport")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "导出代理商声聊播主列表", notes = "传入liveUserDTO")
	public void agentAuthorExport(VoiceChatUserVO voiceChatUserVO, HttpServletResponse response) {
		voiceChatUserVO.setAgentId(AuthUtil.getUserId());
		List<VoiceChatUserAgentExcelVo> list = voiceChatUserService.exportAuthorList(voiceChatUserVO);
		ExcelUtil.export(response, "聲聊主播列表" + DateUtil.time(), "聲聊主播列表", list, VoiceChatUserAgentExcelVo.class);
	}

	@GetMapping("/getVoiceChatRecordList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "声聊记录", notes = "传入voiceChatRecord")
	public R<IPage<VoiceChatRecordVO>> page(VoiceChatRecordSearchDTO voiceChatRecord, Query query) {
		IPage<VoiceChatRecordVO> pages = voiceChatRecordService.getAgentVoiceChatRecord(Condition.getPage(query), voiceChatRecord);
		return R.data(pages);
	}

	@GetMapping("/agentVoiceChatRecordExport")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "导出代理商聲聊記錄", notes = "传入liveRoomRecord")
	public void agentRoomRecordExport(VoiceChatRecordSearchDTO voiceChatRecord, HttpServletResponse response) {
		List<VoiceChatRecordExcelVo> list = voiceChatRecordService.exportVoiceChatAgentRecord(voiceChatRecord);
		ExcelUtil.export(response, "聲聊記錄" + DateUtil.time(), "聲聊記錄", list, VoiceChatRecordExcelVo.class);
	}
}
