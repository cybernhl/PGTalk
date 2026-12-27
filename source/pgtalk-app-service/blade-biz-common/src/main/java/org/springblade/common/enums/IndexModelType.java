package org.springblade.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 首頁模塊類型
 *
 * @author Tyd
 * @date 2022/03/07 16:36
 */
@Getter
@AllArgsConstructor
public enum IndexModelType {

	PGMovie(1),
	正在熱播(2),
	熱門直播主(3),
	課程(4),
	外部應用(5),
	推薦影音(6),
	Life即時動態(7),
	banner位(8),
	線下商家(9),
	線上商家(10),
	直播分類(13),
	;

	final int code;
}
