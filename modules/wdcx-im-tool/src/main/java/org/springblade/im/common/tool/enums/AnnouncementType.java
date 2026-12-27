package org.springblade.im.common.tool.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 公告類型
 */
@Getter
@AllArgsConstructor
public enum AnnouncementType {

	系統公告(0), 商家公告(1), PG新聞(2), 熱門訊息(3), PGTalk官方(4), PGTV公告(5);

	private int type;

	public static AnnouncementType acquireByCode(int code) {
	    return Arrays.stream(values()).filter(v -> Objects.equals(v.type, code)).findFirst()
	            .orElse(null);
	}

	public static boolean isOfficial(int type) {
		return PGTalk官方.getType() == type;
	}

	public static List<Integer> announcement() {
		return Arrays.stream(values()).filter(type -> type != PGTV公告).map(AnnouncementType::getType).collect(Collectors.toList());
	}

}
