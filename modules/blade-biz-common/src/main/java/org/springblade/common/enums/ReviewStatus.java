package org.springblade.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审核状态
 *
 * @author Tyd
 * @date 2020/11/02 11:36
 */
@Getter
@AllArgsConstructor
public enum ReviewStatus {

    ING(0, "审核中"),
    SUCCESS(1, "审核成功"),
    FILE(2, "审核失敗");

    private Integer code;
    private String value;
}
