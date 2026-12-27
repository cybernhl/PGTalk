/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.config.QrcodeConfig;
import org.springblade.im.excel.BusinessExcelVo;
import org.springblade.im.model.excel.BusinessImportExcelVo;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.user.dto.BusinessDTO;
import org.springblade.im.user.dto.BusinessSearchDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.vo.BusinessVO;
import org.springblade.im.util.QrCodeUtils;
import org.springblade.im.wrapper.BusinessWrapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.yaml.snakeyaml.util.UriEncoder;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商家表 控制器
 *
 * @author Tyd
 * @since 2020-03-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/business")
@Api(value = "商家表", tags = "商家表接口")
@Slf4j
public class BusinessController extends BladeController {

	private IBusinessService businessService;

	private QrcodeConfig qrcodeConfig;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userId")
	public R<BusinessVO> detail(Long userId) {
		BusinessVO detail = businessService.detail(userId);
		if (Func.isEmpty(detail)) {
			return R.fail("商家不存在");
		}
		return R.data(BusinessWrapper.build().entityVOv2(detail));
	}

	/**
	 * 分页 商家表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入business")
	public R<IPage<BusinessVO>> list(Business business, Query query) {
		IPage<Business> pages = businessService.page(Condition.getPage(query), Condition.getQueryWrapper(business));
		return R.data(BusinessWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 商家表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "商家列表", notes = "传入business")
	public R<IPage<BusinessVO>> page(BusinessSearchDTO business, Query query) {
		IPage<BusinessVO> pages = businessService.selectBusinessPage(Condition.getPage(query), business);
		return R.data(BusinessWrapper.build().pageVOv2(pages));
	}

	/**
	 * 新增 商家表
	 */
	@ApiLog("转为商家")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "转为商家", notes = "传入business")
	public R toBusiness(@Valid @RequestBody BusinessDTO business) {
		business.setUpdateTime(System.currentTimeMillis());
		business.setOperator(AuthUtil.getUserName());
		return businessService.toBusiness(business);
	}

	/**
	 * 新增 商家表
	 */
	@ApiLog("新增商家")
	@PostMapping("/saveBusiness")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增商家", notes = "传入business")
	public R saveBusiness(@Valid @RequestBody BusinessDTO business) {
		business.setCreateTime(System.currentTimeMillis());
		business.setUpdateTime(System.currentTimeMillis());
		business.setOperator(AuthUtil.getUserName());
		return businessService.saveBusiness(business);
	}

	/**
	 * 修改 商家表
	 */
	@ApiLog("编辑商家")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "编辑商家", notes = "传入business")
	public R update(@Valid @RequestBody Business business) {
		business.setUpdateTime(System.currentTimeMillis());
		business.setOperator(AuthUtil.getUserName());
		return R.status(businessService.updateById(business));
	}

	/**
	 * 新增或修改 商家表
	 */
	@ApiLog("新增或修改 商家")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入business")
	public R submit(@Valid @RequestBody BusinessDTO business) {
		business.setUpdateTime(System.currentTimeMillis());
		business.setOperator(AuthUtil.getUserName());
		return businessService.updateBusiness(business);
	}


	/**
	 * 删除 商家表
	 */
	@ApiLog("删除 商家")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(businessService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "导出店家列表", notes = "传入business")
	public void export(BusinessSearchDTO business, HttpServletResponse response) {
		List<BusinessExcelVo> list = businessService.exportBusiness(business);
		ExcelUtil.export(response, "商家数据" + DateUtil.time(), "商家数据表", list, BusinessExcelVo.class);
	}

	@PostMapping("import")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "导入商家", notes = "传入excel")
	public R importBusiness(MultipartFile file) {
		List<BusinessImportExcelVo> excelVos = ExcelUtil.read(file, BusinessImportExcelVo.class);
		return businessService.importBusiness(excelVos);
	}

	@GetMapping("getQrcode")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "获取二维码", notes = "传入userId")
	public R getQrcode(Long userId) {
		BusinessVO detail = businessService.detail(userId);
		String host = qrcodeConfig.getHost();
		Map<String, Object> data = new HashMap<String, Object>() {{
			put("receiptId", detail.getUserId());
			put("businessId", detail.getId());
			put("qrcodeType", 1);
			put("receiptName", detail.getNickName());
			put("receiptHeadUrl", detail.getAvatar());
			put("amount", BigDecimal.ZERO);
		}};
		String str = JSONObject.toJSONString(data);
		String url = host + "/pgtalkQrCode?scheme=pgtalkcode&host=post&type=3&param=" + URLEncoder.encode(str);
		log.info("url: {}", url);
		String qrCode = QrCodeUtils.creatQrCode(url, 300, 300);
		return R.data(qrCode);
	}

	public static void main(String[] args) {
		String requestURL = "https://cs.pgtalk.com/api/pgTalk-admin/imAdmin/business/page?current=1&size=10&startTime=&endTime=&id=&userId=&nickName=&mobile=&status=&type=&country=&province=&district=&mail=&agentID=";
		int index = requestURL.indexOf("/imAdmin");
		String host = requestURL.substring(0, index);
		Business business = new Business();
		business.setId(1L);
		business.setUserId(1L);
		business.setNickName("test");
		business.setAvatar("http://baidu.com/拉顺顺利利付费");
		Map<String, Object> data = new HashMap<String, Object>() {{
			put("receiptId", business.getUserId());
			put("businessId", business.getId());
			put("qrcodeType", 1);
			put("receiptName", business.getNickName());
			put("receiptHeadUrl", business.getAvatar());
			put("amount", BigDecimal.ZERO);
		}};
		String str = JSONObject.toJSONString(data);
		String url = host + "/pgtalkQrCode?scheme=pgtalkcode&host=post&type=3&param=" + UriEncoder.encode(str);
		String qrCode = QrCodeUtils.creatQrCode(url, 100, 100);
		System.out.println(qrCode);
	}
}
