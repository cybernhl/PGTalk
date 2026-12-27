package org.springblade.third.model.lalamove.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 订单状态通知VO
 *
 * @author Tyd
 * @date 2021/09/17 10:15
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class LaLaMoveOrderStatusNotifyVO implements Serializable {


	/**
	 * id : 124910908126
	 * city : TW_TPE
	 * status : ASSIGNING_DRIVER
	 * driverId :
	 * shareLink : https://share.sandbox.lalamove.com/?TW100210916185100901810010020443361&amp;lang=zh_TW&amp;version=2&amp;sign=9c4f70cb250919de84aa4625bb512551
	 * previousStatus :
	 * updatedAt : 2021-09-16T18:51.00Z
	 */

	private String id;
	private String city;
	private String status;
	private String driverId;
	private String shareLink;
	private String previousStatus;
	private String updatedAt;
	private String remark;
}
