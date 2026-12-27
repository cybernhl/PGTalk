package org.springblade.live.agora.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 处理意见
 *
 * @author Tyd
 * @date 2021/03/19 10:27
 */
@Getter
@AllArgsConstructor
public enum AgoraSuggestion {
    pass("正常"), block("色情"), review("性感");
    private final String value;

    public boolean isBlock(boolean strict) {
        if (strict) {
            return block.value.equals(this.value);
        } else {
            return block.value.equals(this.value) || review.value.equals(this.value);
        }
    }
}
