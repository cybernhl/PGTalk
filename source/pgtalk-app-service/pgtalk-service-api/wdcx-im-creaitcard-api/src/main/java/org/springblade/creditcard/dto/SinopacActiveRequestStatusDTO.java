package org.springblade.creditcard.dto;

import lombok.Data;
import org.springblade.creditcard.vo.SinopacCreditCardCallbackVO;

import java.io.Serializable;

/**
 * 請求支付狀態
 *
 * @author Tyd
 * @date 2022/04/21 10:04
 */
@Data
public class SinopacActiveRequestStatusDTO implements Serializable {

	private String orderType;

	private String creditCardType;

	private int code;

	private String msg;

	private SinopacCreditCardCallbackVO creditCardCallbackVO;
}
