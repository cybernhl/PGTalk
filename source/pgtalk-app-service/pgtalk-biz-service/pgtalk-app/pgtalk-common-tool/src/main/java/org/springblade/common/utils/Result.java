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
package org.springblade.common.utils;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.tool.api.IResultCode;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.ObjectUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springframework.lang.Nullable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 统一API响应结果封装
 *
 * @author Chill
 */
@Getter
@Setter
@ToString
@ApiModel(description = "App返回信息")
@NoArgsConstructor
public class Result<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "状态码", required = true)
	private int code;
	@ApiModelProperty(value = "是否成功", required = true)
	private boolean success;
	@ApiModelProperty(value = "承载数据")
	private T data;
	@ApiModelProperty(value = "返回消息", required = true)
	private String msg;

	private Result(IResultCode resultCode) {
		this(resultCode, null, resultCode.getMessage());
	}

	private Result(IResultCode resultCode, String msg) {
		this(resultCode, null, msg);
	}

	private Result(IResultCode resultCode, T data) {
		this(resultCode, data, resultCode.getMessage());
	}

	private Result(IResultCode resultCode, T data, String msg) {
		this(resultCode.getCode(), data, msg);
	}

	private Result(int code, T data, String msg) {
		this.code = code;
		this.data = data;
		this.msg = msg;
		this.success = ResultCode.SUCCESS.code == code;
	}

	/**
	 * 判断返回是否为成功
	 *
	 * @param result Result
	 * @return 是否成功
	 */
	public static boolean isSuccess(@Nullable Result<?> result) {
		return Optional.ofNullable(result)
			.map(x -> ObjectUtil.nullSafeEquals(ResultCode.SUCCESS.code, x.code))
			.orElse(Boolean.FALSE);
	}

	/**
	 * 判断返回是否为成功
	 *
	 * @param result Result
	 * @return 是否成功
	 */
	public static boolean isNotSuccess(@Nullable Result<?> result) {
		return !Result.isSuccess(result);
	}

	/**
	 * 返回R
	 *
	 * @param data 数据
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> data(T data) {
		return data(data, TipConstant.SUCCESS);
	}

	/**
	 * 返回R
	 *
	 * @param data 数据
	 * @param msg  消息
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> data(T data, String msg) {
		return data(ResultCode.SUCCESS.getCode(), data, msg);
	}

	/**
	 * 返回R
	 *
	 * @param resultCode 状态码
	 * @param data 数据
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> data(IResultCode resultCode, T data) {
		return data(resultCode.getCode(), data, resultCode.getMessage());
	}

	/**
	 * 返回R
	 *
	 * @param code 状态码
	 * @param data 数据
	 * @param msg  消息
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> data(int code, T data, String msg) {
		return new Result<>(code, data, data == null ? BladeConstant.DEFAULT_NULL_MESSAGE : msg);
	}

	/**
	 * 返回R
	 *
	 * @param msg 消息
	 * @param <T> T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> success(String msg) {
		return new Result<>(ResultCode.SUCCESS, msg);
	}

	/**
	 * 返回R
	 *
	 * @param resultCode 业务代码
	 * @param <T>        T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> success(IResultCode resultCode) {
		return new Result<>(resultCode);
	}

	/**
	 * 返回R
	 *
	 * @param resultCode 业务代码
	 * @param msg        消息
	 * @param <T>        T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> success(IResultCode resultCode, String msg) {
		return new Result<>(resultCode, I18nMessageUtils.get(msg));
	}

	/**
	 * 返回R
	 *
	 * @param msg 消息
	 * @param <T> T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> fail(String msg) {
		return new Result<>(ResultCode.FAILURE, msg);
	}


	/**
	 * 返回R
	 *
	 * @param code 状态码
	 * @param msg  消息
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> fail(int code, String msg) {
		return new Result<>(code, null, msg);
	}

	/**
	 * 返回R
	 *
	 * @param resultCode 业务代码
	 * @param <T>        T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> fail(IResultCode resultCode) {
		return new Result<>(resultCode);
	}

	/**
	 * 返回R
	 *
	 * @param resultCode 业务代码
	 * @param msg        消息
	 * @param <T>        T 泛型标记
	 * @return R
	 */
	public static <T> Result<T> fail(IResultCode resultCode, String msg) {
		return new Result<>(resultCode, msg);
	}

	/**
	 * 返回R
	 *
	 * @param flag 成功状态
	 * @return R
	 */
	public static <T> Result<T> status(boolean flag) {
		return flag ? success(BladeConstant.DEFAULT_SUCCESS_MESSAGE) : fail(BladeConstant.DEFAULT_FAILURE_MESSAGE);
	}

	public static Result createSimpleSuccess(int code, Object successTipContent) {
		Map<String, Object> info = new HashMap<>();
		info.put("info", successTipContent);
		return getResponse(code, info);
	}

	public static Result createSimpleSuccess(Object successTipContent) {
		Map<String, Object> info = new HashMap<>();
		info.put("info", successTipContent);
		return getResponse(1, info);
	}

	public static <T> Result<T> error (String msg) {
		return fail(I18nMessageUtils.get(msg));
	}

	public static <T> Result<T> error (int code, String msg) {
		return fail(code, I18nMessageUtils.get(msg));
	}

	public static Result createFail(String failContent) {
		Map<String, Object> info = new HashMap<>();
		info.put("info", I18nMessageUtils.get(failContent));
		return new Result<>(ResultCode.FAILURE.getCode(), info, I18nMessageUtils.get(failContent));
	}

	public static Result getResponse(int code, Object content) {
		if (content instanceof String) {
			String data = I18nMessageUtils.get(content.toString());
			return data(code, data, data);
		}
		if (content instanceof Map) {
			Map<String, Object> map = (Map<String, Object>) content;
			if (map.containsKey("info")) {
				Object info = map.get("info");
				if (info instanceof String) {
					if (StringUtils.isNotBlank(info.toString())) {
						map.put("info", I18nMessageUtils.get(info.toString()));
					}
				}
			}
			return data(code, map, "");
		}
		return data(code, content, "");
	}

	public static <T> Result<T> createSuccessData(T obj) {
		return data(1, obj, ResultCode.SUCCESS.getMessage());
	}

	public static Result getResponse(int code, String msg, Object content) {
		Map<String, Object> info = new HashMap<>();
		String value = I18nMessageUtils.get(msg);
		info.put("info", value);
		info.put("result", content);
		return data(code, info, value);
	}

	public static Result createFailI18n(String msg, Object...content) {
		return createFailI18n(ResultCode.FAILURE.getCode(), msg, content);
	}

	public static Result createFailI18n(int code, String msg, Object...content) {
		HashMap<String, Object> info = new HashMap<>();
		String error = I18nMessageUtils.get(msg, msg, content);
		info.put("info", error);
		return data(code, info, error);
	}
}
