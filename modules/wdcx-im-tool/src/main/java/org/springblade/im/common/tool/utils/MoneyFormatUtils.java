package org.springblade.im.common.tool.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额处理工具类
 *
 * @author Tyd
 * @date 2019/5/22 15:33
 */
public class MoneyFormatUtils {

    public static final int DEF_DIV_SCALE = 2;

    /**
     * 数字货币精度
     */
    public static final int CURRENCY_PRECISION = 8;

    /**
     * 法币精度
     */
    public static final int MONEY_PRECISION = 2;

    /**
     * 法币精度
     */
    public static final int MONEY4_PRECISION = 4;

    /**
     * 提供精确的加法运算。
     *
     * @param v1 被加数
     * @param v2 加数
     * @return 两个参数的和
     */
    public static Double add(Double v1, Double v2) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.add(b2).setScale(CURRENCY_PRECISION, RoundingMode.valueOf(BigDecimal.ROUND_DOWN)).doubleValue();
    }

    /**
     * 提供精确的加法运算。
     *
     * @param v1 被加数
     * @param v2 加数
     * @return 两个参数的和
     */
    public static BigDecimal add8(BigDecimal v1, BigDecimal v2) {
        return add(v1, v2, CURRENCY_PRECISION, BigDecimal.ROUND_DOWN);
    }

    /**
     * 提供精确的加法运算。
     *
     * @param v1 被加数
     * @param v2 加数
     * @return 两个参数的和
     */
    public static BigDecimal add(BigDecimal v1, BigDecimal v2, int scale, int roundingMode) {
        return v1.add(v2).setScale(scale, RoundingMode.valueOf(roundingMode));
    }

    /**
     * 提供精确的减法运算。
     *
     * @param v1 被减数
     * @param v2 减数
     * @return 两个参数的差
     */
    public static Double sub(Double v1, Double v2) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.subtract(b2).setScale(CURRENCY_PRECISION, RoundingMode.valueOf(BigDecimal.ROUND_DOWN)).doubleValue();
    }

    /**
     * 提供精确的减法运算。(保留8位)
     *
     * @param v1 被减数
     * @param v2 减数
     * @return 两个参数的差
     */
    public static BigDecimal sub8(BigDecimal v1, BigDecimal v2) {
        return sub(v1, v2, CURRENCY_PRECISION, BigDecimal.ROUND_DOWN);
    }

    /**
     * 提供精确的减法运算。
     *
     * @param v1 被减数
     * @param v2 减数
     * @return 两个参数的差
     */
    public static BigDecimal sub(BigDecimal v1, BigDecimal v2, int scale) {
        return v1.subtract(v2).setScale(scale, RoundingMode.valueOf(BigDecimal.ROUND_DOWN));
    }

    /**
     * 提供精确的减法运算。
     *
     * @param v1 被减数
     * @param v2 减数
     * @return 两个参数的差
     */
    public static BigDecimal sub(BigDecimal v1, BigDecimal v2, int scale, int roundingMode) {
        return v1.subtract(v2).setScale(scale, RoundingMode.valueOf(roundingMode));
    }

    /**
     * 提供精确的乘法运算。
     *
     * @param v1 被乘数
     * @param v2 乘数
     * @return 两个参数的积
     */
    public static Double mul(Double v1, Double v2) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.multiply(b2).setScale(CURRENCY_PRECISION, RoundingMode.valueOf(BigDecimal.ROUND_DOWN)).doubleValue();
    }

    /**
     * 相乘保留8位小数
     *
     * @author Tyd
     * @date 2019/8/15 16:12
     */
    public static BigDecimal mul8(BigDecimal v1, BigDecimal v2) {
        return mul(v1, v2, CURRENCY_PRECISION);
    }

    /**
     * 相乘保留8位小数
     *
     * @author Tyd
     * @date 2019/8/15 16:12
     */
    public static BigDecimal mul8(BigDecimal v1, BigDecimal v2, int roundingMode) {
        return mul(v1, v2, CURRENCY_PRECISION, roundingMode);
    }

    /**
     * 相乘自定义保留位数
     *
     * @author Tyd
     * @date 2019/8/15 16:12
     */
    public static BigDecimal mul(BigDecimal v1, BigDecimal v2, int scale) {
        return mul(v1, v2, scale, BigDecimal.ROUND_DOWN);
    }

    public static BigDecimal mul(BigDecimal v1, BigDecimal v2, int scale, int roundingMode) {
        return v1.multiply(v2).setScale(scale, RoundingMode.valueOf(roundingMode));
    }

    /**
     * 提供（相对）精确的除法运算，当发生除不尽的情况时，精确到
     * 小数点以后8位，以后的数字四舍五入。
     *
     * @param v1 被除数
     * @param v2 除数
     * @return 两个参数的商
     */
    public static Double div(Double v1, Double v2) {
        return div(v1, v2, CURRENCY_PRECISION);
    }

    /**
     * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指
     * 定精度，以后的数字四舍五入。
     *
     * @param v1    被除数
     * @param v2    除数
     * @param scale 表示表示需要精确到小数点以后几位。
     * @return 两个参数的商
     */
    public static Double div(Double v1, Double v2, int scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.divide(b2, scale, RoundingMode.valueOf(BigDecimal.ROUND_DOWN)).doubleValue();
    }

    /**
     * 提供（相对）精确的除法运算，当发生除不尽的情况时，精确到
     * 小数点以后8位，以后的数字四舍五入。
     *
     * @param v1 被除数
     * @param v2 除数
     * @return 两个参数的商
     */
    public static BigDecimal div8(BigDecimal v1, BigDecimal v2) {
        return div(v1, v2, CURRENCY_PRECISION);
    }

    /**
     * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指
     * 定精度，以后的数字四舍五入。
     *
     * @param v1    被除数
     * @param v2    除数
     * @param scale 表示表示需要精确到小数点以后几位。
     * @return 两个参数的商
     */
    public static BigDecimal div(BigDecimal v1, BigDecimal v2, int scale) {
        return div(v1, v2, scale, BigDecimal.ROUND_DOWN);
    }

    public static BigDecimal div(BigDecimal v1, BigDecimal v2, int scale, int roundingMode) {
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        return v1.divide(v2, scale, RoundingMode.valueOf(roundingMode));
    }

    /**
     * 提供精确的小数位四舍五入处理。
     *
     * @param v     需要四舍五入的数字
     * @param scale 小数点后保留几位
     * @return 四舍五入后的结果
     */
    public static Double round(Double v, int scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        BigDecimal b = new BigDecimal(v);
        BigDecimal one = new BigDecimal("1");
        return b.divide(one, scale, RoundingMode.valueOf(BigDecimal.ROUND_DOWN)).doubleValue();
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static String moneyFormat(Double v, int scale) {

        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }

        BigDecimal b = new BigDecimal(v);

        return b.setScale(scale, RoundingMode.valueOf(BigDecimal.ROUND_DOWN)).toPlainString();
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static String moneyFormat8(BigDecimal v) {
        return moneyFormat(v, CURRENCY_PRECISION);
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static BigDecimal moneyFormat8ToBigDecimal(BigDecimal v) {
        return new BigDecimal(moneyFormat(v, CURRENCY_PRECISION));
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static BigDecimal moneyFormat4ToBigDecimal(BigDecimal v) {
        return new BigDecimal(moneyFormat(v, MONEY4_PRECISION));
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static BigDecimal moneyFormatToBigDecimal(BigDecimal v, int scale) {
        return new BigDecimal(moneyFormat(v, scale));
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static BigDecimal moneyFormatToBigDecimal(BigDecimal v, int scale, int roundingMode) {
        return new BigDecimal(moneyFormat(v, scale, roundingMode));
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static String moneyFormat(BigDecimal v, int scale) {

        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }

        return moneyFormat(v, scale, BigDecimal.ROUND_DOWN);
    }

    /**
     * 格式化显示
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static String moneyFormat(BigDecimal v, int scale, int roundingMode) {

        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }

        return v.setScale(scale, RoundingMode.valueOf(roundingMode)).toPlainString();
    }


    /**
     * 格式化保留2位
     *
     * @author Tyd
     * @date 2019/5/22 15:36
     */
    public static String f2(Double v) {
        return moneyFormat(v, MONEY_PRECISION);
    }

    /**
     *  将用科学计算法表示的的数据转为普通数据,并去掉小数后的零
     * @param d1
     * @return
     */
    public static String toString(BigDecimal d1) {
        if (d1 == null) {
            throw new RuntimeException("Illegal parameters");
        }
        return d1.stripTrailingZeros().toPlainString();
    }

    /**
     * 精度
     *
     * @author Tyd
     * @date 2019/5/29 11:03
     */
    public static BigDecimal toBigDecimal(Double v) {
        return new BigDecimal(Double.toString(v));
    }

    /**
     * 计算平方数保留8位
     *
     * @author Tyd
     * @date 2019/5/29 11:03
     */
    public static BigDecimal squareMul8(BigDecimal v, int pow) {

        BigDecimal divisor = new BigDecimal(Math.pow(v.doubleValue(), pow));

        return divisor.setScale(CURRENCY_PRECISION, RoundingMode.valueOf(BigDecimal.ROUND_DOWN));
    }

    /**
     * 计算除数平方数保留8位
     *
     * @author Tyd
     * @date 2019/5/29 11:03
     */
    public static BigDecimal squareDiv8(BigDecimal v, int pow) {

        BigDecimal divisor = new BigDecimal(Math.pow(10, pow));

        return v.divide(divisor).setScale(CURRENCY_PRECISION, RoundingMode.valueOf(BigDecimal.ROUND_DOWN));
    }


    /**
     * 向下取值
     * @param v
     * @param scale
     * @return
     */
    public static BigDecimal toRoundDownValue(BigDecimal v, int scale){
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        return  v.setScale( scale, BigDecimal.ROUND_DOWN );
    }

}
