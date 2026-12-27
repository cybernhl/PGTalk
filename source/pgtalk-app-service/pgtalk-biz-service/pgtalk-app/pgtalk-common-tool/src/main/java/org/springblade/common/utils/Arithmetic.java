package org.springblade.common.utils;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author Tyd
 * @date 2020/4/1 20:38
 */
public class Arithmetic {

	/**
	 * 放大倍数
	 */
	private static final int mulriple = 1000000;

	public static int probabilityLottery(List<Prize> prizes) {
		// 若是剩最後一個直接返回
		if (prizes.size() == 1) {
			if (prizes.get(0).getQuantity() > 0) {
				return prizes.get(0).getPrizeId();
			} else {
				return -1;
			}
		}
		int lastScope = 0;
		// 洗牌，打乱奖品次序
		Collections.shuffle(prizes);
		Map<Integer, int[]> prizeScopes = new HashMap<>();
		Map<Integer, Integer> prizeQuantity = new HashMap<>();
		for (Prize prize : prizes) {
			int prizeId = prize.getPrizeId();
			// 划分区间
			int currentScope = lastScope + prize.getProbability().multiply(new BigDecimal(mulriple)).intValue();
			prizeScopes.put(prizeId, new int[] { lastScope + 1, currentScope });
			prizeQuantity.put(prizeId, prize.getQuantity());

			lastScope = currentScope;
		}

		// 获取1-1000000之间的一个随机数
		int luckyNumber = new Random().nextInt(mulriple);
		int luckyPrizeId = -1;
		// 查找随机数所在的区间
		if (!prizeScopes.isEmpty()) {
			Set<Map.Entry<Integer, int[]>> entrySets = prizeScopes.entrySet();
			for (Map.Entry<Integer, int[]> m : entrySets) {
				int key = m.getKey();
				if (luckyNumber >= m.getValue()[0] && luckyNumber <= m.getValue()[1] && prizeQuantity.get(key) > 0) {
					luckyPrizeId = key;
					break;
				}
			}
		}
		return luckyPrizeId;
	}

    public static int lottery(List<Prize> prizes) {
		// 若是剩最後一個直接返回
		if (prizes.size() == 1) {
			return prizes.get(0).getPrizeId();
		}
        int lastScope = 0;
        // 洗牌，打乱奖品次序
        Collections.shuffle(prizes);
        Map<Integer, int[]> prizeScopes = new HashMap<>();
        int total = 0;
        for (Prize prize : prizes) {
            int prizeId = prize.getPrizeId();
            // 划分区间
            int currentScope = lastScope + prize.getQuantity();
            prizeScopes.put(prizeId, new int[] { lastScope + 1, currentScope });
            total += prize.getQuantity();
            lastScope = currentScope;
        }

        // 获取1-1000000之间的一个随机数
        int luckyNumber = new Random().nextInt(total) + 1;
        int luckyPrizeId = 0;
        // 查找随机数所在的区间
		Set<Map.Entry<Integer, int[]>> entrySets = prizeScopes.entrySet();
		for (Map.Entry<Integer, int[]> m : entrySets) {
			int key = m.getKey();
			if (luckyNumber >= m.getValue()[0] && luckyNumber <= m.getValue()[1]) {
				luckyPrizeId = key;
				break;
			}
		}
        return luckyPrizeId;
    }

}
