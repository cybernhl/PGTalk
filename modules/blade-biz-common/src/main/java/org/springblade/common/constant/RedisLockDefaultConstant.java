package org.springblade.common.constant;

import java.util.concurrent.TimeUnit;

/**
 * redis分布式锁默认常量
 *
 * @author Tyd
 * @date 2021/05/18 11:27
 */
public class RedisLockDefaultConstant {

	public final static long WAIT_TIME = 30;

	public final static long LEASE_TIME = 100;

	public final static TimeUnit TIMEUNIT = TimeUnit.SECONDS;
}
