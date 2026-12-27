package org.springblade.im.activity.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

/**
 * 商家分类
 *
 * @author Tyd
 * @date 2020/3/12 20:15
 */
@Getter
@AllArgsConstructor
public enum PrizeEnum {

	谢谢参与(-2, "谢谢参与"),
	子鼠(1, "鼠"),
	醜牛(2, "牛"),
	寅虎(3, "虎"),
	卯兔(4, "兔"),
	辰龍(5, "龍"),
	巳蛇(6, "蛇"),
	午馬(7, "馬"),
	未羊(8, "羊"),
	申猴(9, "猴"),
	酉雞(10, "雞"),
	戌狗(11, "狗"),
	亥猪(12, "猪"),
	HKT(13, "HKT"),
	PGP活動红包(14, "PGP活動紅包"),
	PGP过年红包(15, "PGP過年紅包"),
	PT过年红包(16, "PT過年紅包"),
	鑽石活動红包(17, "鑽石活動红包"),
	;

	private Integer code;
	private String value;

	static Map<Integer, String> cached = Maps.newLinkedHashMap();

	static {
		for (PrizeEnum code : PrizeEnum.values()) {
			cached.put(Integer.valueOf(code.code), code.value);
		}
	}

	public static String getValue(int code) {
		return cached.get(code);
	}

	public static boolean isRedPackage(Integer code) {
		return PGP活動红包.code.equals(code) || PGP过年红包.code.equals(code) || PT过年红包.code.equals(code) || 鑽石活動红包.code.equals(code);
	}


}
