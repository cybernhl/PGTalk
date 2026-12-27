package org.springblade.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * @author Tyd
 * @date 2020/07/30 15:12
 */
public class NumberUtils {

	public static String format(int length, long number) {
		return String.format("%0" + length + "d", number);
	}

	/**
	 * 四舍五入相乘
	 *
	 * @param number     数字
	 * @param proportion 比例
	 * @param scale      小数点位数
	 * @return 相乘的结果
	 */
	public static BigDecimal multiply(BigDecimal number, Integer proportion, Integer scale) {
		return new BigDecimal(String.valueOf(proportion)).multiply(number).divide(new BigDecimal(String.valueOf(100)), scale, RoundingMode.HALF_UP);
	}

	/**
	 * 向上取整
	 *
	 * @param number 数字
	 * @return 舍去小数后的数字
	 */
	public static BigDecimal roundingUp(BigDecimal number) {
		return number.setScale(0, RoundingMode.UP);
	}

	/**
	 * 向下取整
	 *
	 * @param number 数字
	 * @return 舍去小数后的数字
	 */
	public static BigDecimal roundingDown(BigDecimal number) {
		return number.setScale(0, RoundingMode.DOWN);
	}

	/**
	 * 判斷是否為科學計算法
	 * @param input
	 * @return
	 */
	public static boolean isENum(String input){
		String regx = "^((-?\\d+.?\\d*)[Ee]{1}(-?\\d+))$";
		Pattern pattern = Pattern.compile(regx);
		return pattern.matcher(input).matches();
	}

	/**
	 * 取整數位
	 * @param score
	 * @return
	 */
	public static Long round(Double score){
		String scoreStr = "";
		if(isENum(score+"")){
			BigDecimal bd = new BigDecimal(score+"");
			scoreStr = bd.toPlainString();
		}else{
			scoreStr = score+"";
		}
		String intStr = scoreStr.split("\\.")[0];
		return Long.parseLong(intStr);
	}
}
