package org.springblade.finance.controller;

import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.vo.PiPayOrderInfoVO;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * PiPay回调
 *
 * @author Tyd
 * @date 2021/09/10 9:54
 */
@Slf4j
@Api(tags = "PiPay回调")
@Controller
@RequestMapping("/piPayCallback")
public class PiPayCallbackController {

	@Autowired
	private IDiamondPurchaseRecordService diamondPurchaseRecordService;

	@ApiOperation(value = "PiPay回调", notes = "传PiPayCallbackVO")
	@PostMapping("/notify")
	@ResponseBody
	public String piPayCallback(@RequestParam Map<String, String> piPayCallbackVO) {
		String notifyType = piPayCallbackVO.get("notify_type");
		String notifyMessage = piPayCallbackVO.get("notify_message");
		PiPayOrderInfoVO piPayOrderInfoVO = JSON.parseObject(notifyMessage, PiPayOrderInfoVO.class);
		return diamondPurchaseRecordService.piPayCallback(notifyType, piPayOrderInfoVO);
	}

	@ApiOperation(value = "PiPay回调", notes = "传PiPayCallbackVO")
	@GetMapping("/{status}")
	public String piPayCallback(@PathVariable String status, @RequestParam Map<String, String> piPayCallbackVO, ModelMap modelMap) {
		modelMap.addAttribute("status", status.equals("success") ? 1 : 0);
		modelMap.addAllAttributes(piPayCallbackVO);
		log.info("PiPay回调前台页面{}========={}", status, Func.toJson(piPayCallbackVO));
		return "creditCardDiamondPayPage";
	}
}
