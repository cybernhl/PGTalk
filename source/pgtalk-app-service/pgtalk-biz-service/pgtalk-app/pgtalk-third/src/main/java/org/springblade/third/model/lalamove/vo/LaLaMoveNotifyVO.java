package org.springblade.third.model.lalamove.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 状态通知
 *
 * @author Tyd
 * @date 2021/09/17 10:12
 */
@NoArgsConstructor
@Data
public class LaLaMoveNotifyVO<T> {


	/**
	 * apiKey : pk_test_c9321279ae1722312f337f9a7a51a615
	 * timestamp : 1631789461
	 * signature : 7d6bab0ef763bc85f940d2bcb8c0fee195e4c34a669c257f19efe8971b0e4ada
	 * eventId : BCF76FC5-6300-87DA-5ECB-1B805604308A
	 * eventType : ORDER_STATUS_CHANGED
	 * data : {"order":{"id":"124910908126","city":"TW_TPE","status":"ASSIGNING_DRIVER","driverId":"","shareLink":"https://share.sandbox.lalamove.com/?TW100210916185100901810010020443361&amp;lang=zh_TW&amp;version=2&amp;sign=9c4f70cb250919de84aa4625bb512551","previousStatus":"","updatedAt":"2021-09-16T18:51.00Z"}}
	 */

	private String apiKey;
	private String timestamp;
	private String signature;
	private String eventId;
	private String eventType;
	private String data;
}
