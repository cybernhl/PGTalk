package org.springblade.third.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 抽奖
 *
 * @author Tyd
 * @date 2022-11-01 15:58
 */
public class LotteryUtil {

	public static int lottery(List<Double> probability) {
		if (probability == null || probability.isEmpty()) {
			return -1;
		}
		int size = probability.size();
		// 计算总概率，这样可以保证不一定总概率是1
		double sumRate = 0d;
		for (double rate : probability) {
			sumRate += rate;
		}
		// 计算每个物品在总概率的基础下的概率情况
		List<Double> sortOrignalRates = new ArrayList<>(size);
		Double tempSumRate = 0d;
		for (double rate : probability) {
			tempSumRate += rate;
			sortOrignalRates.add(tempSumRate / sumRate);
		}
		// 根据区块值来获取抽取到的物品索引
		double nextDouble = Math.random();
		sortOrignalRates.add(nextDouble);
		Collections.sort(sortOrignalRates);
		return sortOrignalRates.indexOf(nextDouble);
	}
}
