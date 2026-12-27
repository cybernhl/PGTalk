package org.springblade.live.config.live;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/05/06 18:14
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "live.achievement")
@RefreshScope
public class LiveConfig {

	/**
	 * 初始成就值值 500
	 */
	private int initValue;
	/**
	 * 昨日开过播成就值
	 */
	private int yesterdayValue;
	/**
	 * 三日开过播成就值
	 */
	private int threeDayValue;
	/**
	 *  观众進入成就值
	 */
	private long joinViewerValue;
	/**
	 *  观众退出成就值
	 */
	private long quitViewerValue;
	/**
	 *  连续开播天数
	 */
	private int continueDays;
	/**
	 * 最小开播时间
	 */
	private int minMinutes;
	/**
	 * 开播随机数最小边界
	 */
	private int minBound;
	/**
	 * 开播随机数最大边界
	 */
	private int maxBound;
	/**
	 * 打赏边界
	 */
	private int rewardBound;
	/**
	 * 礼物比例
	 */
	private BigDecimal giftProportion = new BigDecimal("1");
}
