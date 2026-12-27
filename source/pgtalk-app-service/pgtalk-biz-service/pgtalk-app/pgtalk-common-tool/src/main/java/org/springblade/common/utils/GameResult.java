package org.springblade.common.utils;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springblade.core.tool.utils.ObjectUtil;
import org.springframework.lang.Nullable;

import javax.servlet.http.HttpServletResponse;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Getter
@Setter
@ToString
@ApiModel(description = "返回信息")
@NoArgsConstructor
public class GameResult<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "状态码", required = true)
	private int code;
	@ApiModelProperty(value = "是否成功", required = true)
	private boolean success;
	@ApiModelProperty(value = "承载数据")
	private T obj;
	@ApiModelProperty(value = "返回消息", required = true)
	private String msg;

	@ApiModelProperty(value = "其他數據", required = true)
	private Map<String, Object> map;

	@ApiModelProperty(value = "集合數據", required = true)
	private List<T> list;


	private GameResult(int code, T obj, String msg) {
		this.code = code;
		this.obj = obj;
		this.msg = msg;
		this.success = HttpServletResponse.SC_OK == code;
	}

	private GameResult(int code, Map<String, Object> map, List<T> list, String msg) {
		this.code = code;
		this.msg = msg;
		this.map = map;
		this.list = list;
		this.success = HttpServletResponse.SC_OK == code;
	}


	/**
	 * 判断返回是否为成功
	 *
	 * @param result Result
	 * @return 是否成功
	 */
	public static boolean isSuccess(@Nullable GameResult<?> result) {
		return Optional.ofNullable(result)
			.map(x -> ObjectUtil.nullSafeEquals(HttpServletResponse.SC_OK, x.code))
			.orElse(Boolean.FALSE);
	}

	/**
	 * 判断返回是否为成功
	 *
	 * @param result Result
	 * @return 是否成功
	 */
	public static boolean isNotSuccess(@Nullable GameResult<?> result) {
		return !GameResult.isSuccess(result);
	}

	/**
	 * 返回R
	 *
	 * @param data 数据
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> GameResult<T> data(T data) {
		return data(data, "ok");
	}

	/**
	 * 返回R
	 *
	 * @param data 数据
	 * @param msg  消息
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> GameResult<T> data(T data, String msg) {
		return data(HttpServletResponse.SC_OK, data, msg);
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
	public static <T> GameResult<T> data(int code, T data, String msg) {
		return new GameResult<>(code, data, msg);
	}

	/**
	 * 返回R
	 *
	 * @param msg 消息
	 * @param <T> T 泛型标记
	 * @return R
	 */
	public static <T> GameResult<T> fail(String msg) {
		return new GameResult<>(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, null, msg);
	}

	/**
	 * 返回R
	 *
	 * @param msg 消息
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> GameResult<T> success(String msg) {
		return data(null, msg);
	}


	/**
	 * 返回R
	 *
	 * @param code 状态码
	 * @param msg  消息
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> GameResult<T> fail(int code, String msg) {
		return new GameResult<>(code, null, msg);
	}


	/**
	 * 返回R
	 *
	 * @param list 集合数据
	 * @param <T>  T 泛型标记
	 * @return R
	 */
	public static <T> GameResult<T> list(Map<String, Object> map, List<T> list) {
		return new GameResult<>(HttpServletResponse.SC_OK, map, list, "ok");
	}
}
