package org.springblade.third.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 第三方授权
 *
 * @author Tyd
 * @date 2020/08/13 17:25
 */
@Data
@AllArgsConstructor
public class ThirdAuthVO {

    private String appId;

    private String dataKey;

    private String secretKey;

    private Integer aesNew;
}
