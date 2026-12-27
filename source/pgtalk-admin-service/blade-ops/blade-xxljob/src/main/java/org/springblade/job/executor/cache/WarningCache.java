package org.springblade.job.executor.cache;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Tyd
 * @date 2020/11/17 20:23
 */
public class WarningCache {

	public final static Map<String, Integer> READY_COUNT_CACHE = new ConcurrentHashMap<>();

	public final static Map<String, Integer> UN_ACK_COUNT_CACHE = new ConcurrentHashMap<>();

	public final static Map<String, LocalDateTime> READY_LAST_SEND_TIME = new ConcurrentHashMap<>();

	public final static Map<String, LocalDateTime> UN_ACK_LAST_SEND_TIME = new ConcurrentHashMap<>();

}
