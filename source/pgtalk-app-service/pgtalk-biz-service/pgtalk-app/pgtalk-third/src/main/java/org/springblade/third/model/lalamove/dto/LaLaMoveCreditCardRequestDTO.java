package org.springblade.third.model.lalamove.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.creditcard.model.CreditCardCallbackVO;

import java.io.Serializable;

/**
 * lalamove
 *
 * @author Tyd
 * @date 2021/10/26 14:17
 */
@Data
@EqualsAndHashCode
public class LaLaMoveCreditCardRequestDTO implements Serializable {

	private String type;

	private int code;

	private String msg;

	private CreditCardCallbackVO creditCardCallbackVO;

}
