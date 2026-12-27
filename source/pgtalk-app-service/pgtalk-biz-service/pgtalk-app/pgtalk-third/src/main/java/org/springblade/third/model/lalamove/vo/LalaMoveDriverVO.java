package org.springblade.third.model.lalamove.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * LalaMove司机详情
 *
 * @author Tyd
 * @date 2021/09/16 16:05
 */
@NoArgsConstructor
@Data
public class LalaMoveDriverVO implements Serializable {

	/**
	 * name : TestDriver 00222
	 * phone : +88622200222
	 * plateNumber : VP4818913
	 * photo :
	 */

	private String name;
	private String phone;
	private String plateNumber;
	private String photo;
}
