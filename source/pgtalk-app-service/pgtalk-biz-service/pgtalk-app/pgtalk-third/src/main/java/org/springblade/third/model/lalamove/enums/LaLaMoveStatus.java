package org.springblade.third.model.lalamove.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LaLaMoveStatus {

	上货中(0), 已完成(1), 已取消(2);

	private int code;
}
