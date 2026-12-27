package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.finance.dto.WalletHistoryDTO;
import org.springblade.im.excel.WalletHistoryExcelVo;
import org.springblade.im.model.dto.TransferDTO;
import org.springblade.im.model.vo.MerchantDetailVO;
import org.springblade.im.service.IBusinessManagerService;
import org.springblade.im.service.IWalletHistoryService;
import org.springblade.im.service.IWalletService;
import org.springblade.im.finance.vo.WalletHistoryVO;
import org.springblade.im.wrapper.WalletHistoryWrapper;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 商家管理
 *
 * @author Tyd
 * @date 2020/08/03 16:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/merchant")
@Api(value = "商家管理", tags = "商家管理接口")
public class BusinessManagerController extends BladeController {

	private IBusinessManagerService businessManagerService;

	private IWalletHistoryService walletHistoryService;

	private IWalletService walletService;

	/**
	 * 商家详情
	 */
	@GetMapping("/merchantDetail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "商家详情")
	public R<MerchantDetailVO> merchantDetail() {
		return businessManagerService.merchantDetail(AuthUtil.getUserId());
	}

	/**
	 * 自定义分页
	 */
	@GetMapping("/walletList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "钱包记录", notes = "传入walletHistory")
	public R<IPage<WalletHistoryVO>> page(WalletHistoryDTO walletHistory, Query query) {
		walletHistory.setUserId(AuthUtil.getUserId());
		IPage<WalletHistoryVO> pages = walletHistoryService.selectWalletHistoryPage(Condition.getPage(query), walletHistory);
		return R.data(WalletHistoryWrapper.build().pageVOv2(pages));
	}

	@GetMapping("/walletExport")
	@ApiOperationSupport(order =3)
	@ApiOperation(value = "导出錢包記錄列表", notes = "传入walletHistory")
	public void export(WalletHistoryDTO walletHistory, HttpServletResponse response){
		walletHistory.setUserId(AuthUtil.getUserId());
		List<WalletHistoryExcelVo> list = walletHistoryService.exportWalletHistory(walletHistory);
		ExcelUtil.export(response, "錢包記錄" + DateUtil.time(), "錢包記錄", list, WalletHistoryExcelVo.class);
	}


	/**
	 * 转账
	 */
	@ApiLog("转账")
	@PostMapping("/transfer")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "转账")
	public R transfer(@Valid @RequestBody TransferDTO transferDTO, @ApiIgnore BladeUser bladeUser) {
		transferDTO.setUserId(bladeUser.getUserId());
		return walletService.transfer(transferDTO);
	}
}
