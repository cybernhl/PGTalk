package org.springblade.third.model.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 取消叫車
 *
 * @author Tyd
 * @date 2021/12/08 15:09
 */
@NoArgsConstructor
@Data
public class TaxiCancelOrderResultVO extends TaxiResultVO implements Serializable {

	private Long WTimeUTCT;

}
