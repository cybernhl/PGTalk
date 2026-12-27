package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.*;
import org.springblade.im.finance.dto.BusinessAgentUpdateDTO;
import org.springblade.im.finance.dto.WalletHistoryDTO;
import org.springblade.im.finance.dto.WithdrawDTO;
import org.springblade.im.finance.entity.BusinessAgentWithdraw;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.vo.BusinessAgentWithdrawVO;
import org.springblade.im.finance.vo.WalletHistoryVO;
import org.springblade.im.finance.vo.WithdrawVO;
import org.springblade.im.service.*;
import org.springblade.im.user.dto.BusinessAgentDTO;
import org.springblade.im.user.dto.UnitBusinessAgentWithdrawDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.vo.BusinessAgentVO;
import org.springblade.im.user.vo.UnitBusinessAgentWithdrawVO;
import org.springblade.im.wrapper.WalletHistoryWrapper;
import org.springblade.im.wrapper.WithdrawWrapper;
import org.springblade.system.entity.Dict;
import org.springblade.system.feign.IDictClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播代理商管理
 *
 * @author Tyd
 * @date 2020/08/03 16:23
 */
@RestController
@RequestMapping("/businessAgent")
@Api(value = "店家代理商管理", tags = "店家代理商管理接口")
public class BusinessAgentManagerController extends BladeController {

	@Autowired
	private IBusinessService businessService;
	@Autowired
	private IWalletHistoryService walletHistoryService;
	@Autowired
	private IDictClient client;
	@Autowired
	private IWithdrawService withdrawService;
	@Autowired
	private IBusinessAgentWithdrawDetailService businessAgentWithdrawDetailService;

	@GetMapping("/getAgentBusinessList")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "店家列表", notes = "传入businessAgentDTO")
	public R<IPage<BusinessAgentVO>> getAgentBusinessList(BusinessAgentDTO businessAgentDTO, Query query) {
		businessAgentDTO.setAgentId(AuthUtil.getUserId());
		return R.data(businessService.getAgentBusinessList(Condition.getPage(query), businessAgentDTO));
	}

	@GetMapping("/agentBusinessExport")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "导出店家列表", notes = "传入businessAgentDTO")
	public void agentAuthorExport(BusinessAgentDTO businessAgentDTO, HttpServletResponse response) {
		businessAgentDTO.setAgentId(AuthUtil.getUserId());
		List<BusinessAgentExcelVO> list = businessService.exportAgentBusinessList(businessAgentDTO);
		ExcelUtil.export(response, "店家列表" + DateUtil.time(), "店家列表", list, BusinessAgentExcelVO.class);
	}

	/**
	 * 新增或修改 商家信息
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入updateDTO")
	public R submit(@Valid @RequestBody BusinessAgentUpdateDTO updateDTO) {
		R result = checkPwd(updateDTO);
		if (!result.isSuccess()) {
			return result;
		}
		return R.status(businessService.updateBusinessAgent(updateDTO));
	}

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入business")
	public R<Business> detail(Business business) {
		Business detail = businessService.getOne(Condition.getQueryWrapper(business));
		return R.data(detail);
	}

	/**
	 * 分店收款記錄
	 */
	@GetMapping("/getAgentWalletHistory")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "分店收款記錄", notes = "传入walletHistory")
	public R<IPage<WalletHistoryVO>> getAgentWalletHistory(WalletHistoryDTO walletHistory,Query query) {
		IPage<WalletHistoryVO> pages = walletHistoryService.getAgentWalletHistory(Condition.getPage(query), walletHistory);
		return R.data(WalletHistoryWrapper.build().pageVOv2(pages));
	}

	/**
	 * 分店收款記錄
	 */
	@GetMapping("/getAgentWalletHistoryExport")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "导出分店收款記錄", notes = "传入walletHistory")
	public void agentWalletHistoryExport(WalletHistoryDTO walletHistory, HttpServletResponse response) {
		List<WalletHistoryExcelVo> list = walletHistoryService.agentWalletHistoryExport(walletHistory);
		ExcelUtil.export(response, "分店收款記錄" + DateUtil.time(), "分店收款記錄", list, WalletHistoryExcelVo.class);
	}

	/**
	 * 自定义分页 分店獨立結算記錄
	 */
	@GetMapping("/withdrawPage")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分店獨立結算記錄", notes = "传入withdraw")
	public R<IPage<WithdrawVO>> withdrawPage(WithdrawDTO withdraw, Query query) {
		Long agentId = AuthUtil.getUserId();
		IPage<WithdrawVO> pages = withdrawService.selectWithdrawPage(Condition.getPage(query), withdraw,agentId);
		return R.data(WithdrawWrapper.build().pageVOv2(pages));
	}

	@GetMapping("/withdrawExport")
	@ApiOperationSupport(order =8)
	@ApiOperation(value = "导出分店獨立結算記錄", notes = "传入withdraw")
	public void withdrawExport(WithdrawDTO withdraw, HttpServletResponse response){
		Long agentId = AuthUtil.getUserId();
		List<WithdrawExcelVo> list = withdrawService.exportWithdraw(withdraw,agentId);
		ExcelUtil.export(response, "分店獨立結算記錄" + DateUtil.time(), "分店獨立結算記錄", list, WithdrawExcelVo.class);
	}

	/**
	 * 详情
	 */
	@GetMapping("/withdrawDetail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "分店獨立結算記錄详情", notes = "传入withdraw")
	public R<WithdrawVO> withdrawDetail(Long id) {
		WithdrawVO detail = withdrawService.detail(id);
		if (Func.isEmpty(detail)) {
			return R.fail("提现记录不存在");
		}
		return R.data(WithdrawWrapper.build().entityVOv2(detail));
	}


	/**
	 * 自定义分页 分店統一結算記錄
	 */
	@GetMapping("/uniteWithdrawPage")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分店統一結算記錄", notes = "传入businessAgentWithdraw")
	public R<IPage<UnitBusinessAgentWithdrawVO>> uniteWithdrawPage(UnitBusinessAgentWithdrawDTO withdrawDTO, Query query) {
		IPage<UnitBusinessAgentWithdrawVO> pages = businessAgentWithdrawDetailService.selectBusinessWithdrawDetailList(Condition.getPage(query),withdrawDTO);
		return R.data(pages);
	}

	/**
	 * 导出分店統一結算記錄
	 */
	@GetMapping("/uniteWithdrawExport")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出分店統一結算記錄", notes = "传入businessAgentWithdraw")
	public void uniteWithdrawExport(UnitBusinessAgentWithdrawDTO withdrawDTO, HttpServletResponse response) {
		List<UnitBusinessAgentWithdrawExcelVo> list = businessAgentWithdrawDetailService.exportBusinessAgentWithdraw(withdrawDTO);
		ExcelUtil.export(response, "商家代理商结算报表" + DateUtil.time(), "商家代理商结算报表", list, UnitBusinessAgentWithdrawExcelVo.class);
	}

	/**
	 * 详情
	 */
	@GetMapping("/uniteWithdrawDetail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "分店統一結算記錄", notes = "传入withdraw")
	public R<UnitBusinessAgentWithdrawVO> uniteWithdrawDetail(Long id) {
		UnitBusinessAgentWithdrawVO detail = businessAgentWithdrawDetailService.selectDetail(id);
		if (Func.isEmpty(detail)) {
			return R.fail("提现记录不存在");
		}
		return R.data(detail);
	}


	/**
	 * 获取字典
	 */
	@GetMapping("/dictionary")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "获取字典", notes = "获取字典")
	public R<List<Dict>> dictionary(String code) {
		return client.getList(code);
	}

	private R checkPwd (BusinessAgentUpdateDTO updateDTO) {
		if (StringUtils.isNotBlank(updateDTO.getPwd()) && !updateDTO.getPwd().equals(updateDTO.getConfirmPwd())) {
			return R.fail("兩次登入密碼不一致");
		}
		if (StringUtils.isNotBlank(updateDTO.getPayPwd()) && !updateDTO.getPayPwd().equals(updateDTO.getConfirmPayPwd())) {
			return R.fail("兩次安全密碼不一致");
		}
		return R.success("");
	}
}
