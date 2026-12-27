package org.springblade.im.live.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 直播活動禮物排行榜信息
 *
 * @author Tyd
 * @date 2022-12-19 16:51
 */
@Data
public class LiveActivityGiftUserVO implements Serializable {

    @ApiModelProperty("用戶ID")
    private Long userId;

    @ApiModelProperty("用戶暱稱")
    private String nickName;

    @ApiModelProperty("用戶頭像")
    private String headUrl;

    @ApiModelProperty("打賞金額")
    @JsonSerialize(using = BigDecimalToStringSerialize.class)
    private BigDecimal money;
}
