package org.springblade.third.model.vo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;

/**
 * 币别vo
 *
 * @author Tyd
 * @date 2021/03/04 9:58
 */
@Data
public class DouWalletUserVO implements Serializable {

    @JSONField(name = "screen_name")
    private String screenName;

    private String mobile;

    @JSONField(name = "bind_time")
    private String bindTime;
}
