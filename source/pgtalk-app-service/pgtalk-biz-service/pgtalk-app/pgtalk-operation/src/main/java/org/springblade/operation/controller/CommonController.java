package org.springblade.operation.controller;

import io.seata.common.util.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.im.operation.entity.AreaInfo;
import org.springblade.im.operation.entity.Document;
import org.springblade.operation.service.DocumentService;
import org.springblade.operation.service.IAreaInfoService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Api(tags = "通用")
@Slf4j
@Controller

@RequestMapping("/common")
public class CommonController {

	@Autowired
	private IAreaInfoService areaInfoService;

	@Autowired
	private DocumentService documentService;


	/**
	 * 查詢所有國家
	 *
	 * @return
	 */
	@ApiOperation("查詢所有國家")
	@ResponseBody
	@RequestMapping(value = "/getArea", method = {RequestMethod.GET, RequestMethod.POST})
	public Result<List<AreaInfo>> getArea() {
		List<AreaInfo> result = areaInfoService.getAreaInfoList();
		return Result.createSuccessData(result);
	}

	@RequestMapping(value = "/registDoc", method = {RequestMethod.GET, RequestMethod.POST})
	public String registDoc(ModelMap model) {
		Document document = documentService.registerDoc("regist");
		model.put("content", document == null ? "" : document.getContent());
		model.put("title", document == null ? "" : document.getTitle());
		return "doc";
	}

	@RequestMapping(value = "/doc", method = {RequestMethod.GET, RequestMethod.POST})
	public String doc(String name, ModelMap model) {
		Document document = documentService.registerDoc(name);
		model.put("title", document == null ? "" : document.getTitle());
		if (StringUtils.equals("pgtalk_pay_desc", name)) {
			String passwordFreePaymentCap = Func.toStr(ParamCache.getValue(SysConfigEnum.付款碼免密支付上限.getCode()), "1000");
			model.put("content", document == null ? "" : PlaceholderUtil.getDefaultResolver().resolve(document.getContent(),passwordFreePaymentCap));
		} else {
			model.put("content", document == null ? "" : document.getContent());
		}
		return "doc";
	}

	@GetMapping("/document")
	@ResponseBody
	public Result document(String name) {
		Document document = documentService.registerDoc(name);
		if (Func.isEmpty(document)) {
			return Result.fail("文檔不存在");
		}
		return Result.data(Kv.create().set("title", document.getTitle()).set("content", document.getContent()));
	}
}
