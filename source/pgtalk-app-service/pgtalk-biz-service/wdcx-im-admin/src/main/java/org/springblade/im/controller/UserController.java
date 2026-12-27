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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.ImUserExcelVO;
import org.springblade.im.excel.UserExcelVo;
import org.springblade.im.service.IFeedService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.dto.ImUserDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.vo.ImUserVO;
import org.springblade.im.wrapper.UserWrapper;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 基础用户 控制器
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/user")
@Api(value = "基础用户", tags = "基础用户接口")
public class UserController extends BladeController {

	private IUserService userService;

	private BladeStringRedis bladeStringRedis;

	private IFeedService feedService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入user")
	public R<ImUserVO> detail(ImUser imUser) {
		ImUser detail = userService.getOne(Condition.getQueryWrapper(imUser));
		return R.data(UserWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 基础用户
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "nickName_like", value = "昵称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "mail_like", value = "邮箱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "mobile_like", value = "手机号", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "recommandUserId", value = "推荐人", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "balance_ge", value = "余额（>=）", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "balance_le", value = "余额（<=）", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "用户列表", notes = "传入user")
	public R<IPage<ImUserVO>> list(@ApiIgnore @RequestParam Map<String, Object> user, Query query) {
		IPage<ImUserVO> pages = userService.selectUserList(Condition.getPage(query), user);
		return R.data(pages);
	}


	/**
	 * 自定义分页 基础用户
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入user")
	public R<IPage<ImUserVO>> page(ImUserVO user, Query query) {
		IPage<ImUserVO> pages = userService.selectUserPage(Condition.getPage(query), user);
		return R.data(pages);
	}

	/**
	 * 新增 基础用户
	 */
	@ApiLog("新增 用户")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入user")
	public R save(@Valid @RequestBody ImUserDTO imUser) {
		imUser.setUpdateTime(System.currentTimeMillis());
		imUser.setOperator(AuthUtil.getUserName());
		return userService.saveUser(imUser);
	}

	/**
	 * 修改 基础用户
	 */
	@ApiLog("修改 用户")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入user")
	public R update(@Valid @RequestBody ImUser imUser) {
		imUser.setUpdateTime(System.currentTimeMillis());
		imUser.setOperator(AuthUtil.getUserName());
		boolean flag = userService.updateById(imUser);
		if (flag) {
			PGTalkUserCache.cleanCacheUser(imUser.getId());
		}
		return R.status(flag);
	}

	/**
	 * 新增或修改 基础用户
	 */
	@ApiLog("新增或修改 用户")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入user")
	public R submit(@Valid @RequestBody ImUser imUser) {
		boolean updateNickName = false;
		if (Func.isNotEmpty(imUser.getId())) {
			ImUser user = PGTalkUserCache.getImUser(imUser.getId());
			if (!user.getNickName().equals(imUser.getNickName())) {
				updateNickName = true;
			}
		}
		if (imUser.getStatus() == 0) {
			bladeStringRedis.del("appToken_" + imUser.getId());
		}
		imUser.setUpdateTime(System.currentTimeMillis());
		imUser.setOperator(AuthUtil.getUserName());
		boolean flag = userService.saveOrUpdate(imUser);
		if (flag) {
			PGTalkUserCache.cleanCacheUser(imUser.getId());
			if (updateNickName) {
				feedService.updateFeedUserName(imUser.getId(), imUser.getNickName());
			}
		}
		return R.status(flag);
	}


	/**
	 * 删除 基础用户
	 */
	@ApiLog("删除 用户")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =8)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "nickName_like", value = "昵称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "mobile_like", value = "手机号", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "recommandUserId", value = "推荐人", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "balance_ge", value = "余额（>=）", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "balance_le", value = "余额（<=）", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "导出用户列表", notes = "传入user")
	public void export(@ApiIgnore @RequestParam Map<String, Object> user, HttpServletResponse response) {
		List<UserExcelVo> list = userService.exportUser(user);
		ExcelUtil.export(response, "用戶數據" + DateUtil.time(), "用戶數據表", list, UserExcelVo.class);
	}

	@GetMapping("/exportAddressBookExport")
	@ApiOperationSupport(order =9)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "mobile", value = "手機號碼", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "nickName", value = "昵稱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "group", value = "群組", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "sex", value = "性別", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "mail", value = "電子信箱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "province", value = "地區", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "birthday", value = "生日", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "remark", value = "備注", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
	})
	@ApiOperation(value = "导出用戶通訊錄表", notes = "传入user")
	public void exportImuser(@ApiIgnore @RequestParam Map<String, Object> user, HttpServletResponse response){
		List<ImUserExcelVO> list = userService.exportExcelImUser(user);
		ExcelUtil.export(response, "用戶通訊錄數據" + DateUtil.time(), "用戶通訊錄數據", list, ImUserExcelVO.class);
	}

	@PostMapping("/initToken")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "初始化Token", notes = "传入ids")
	public R initToken(@RequestParam Integer day) {
		Set<String> keys = bladeStringRedis.keys("appToken_*");
		Long expireDate = TimeUnit.DAYS.toSeconds(day);
		bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<Object>) redisConnection -> {
			StringRedisConnection stringRedisConn = (StringRedisConnection)redisConnection;
			for (String key : keys) {
				stringRedisConn.expire(key, expireDate);
			}
			return null;
		});
		return R.status(true);
	}
}
