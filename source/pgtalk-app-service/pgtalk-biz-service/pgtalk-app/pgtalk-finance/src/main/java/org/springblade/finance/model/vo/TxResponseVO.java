package org.springblade.finance.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 台新响应数据
 *
 * @author Tyd
 * @date 2021/03/02 10:59
 */
@Data
public class TxResponseVO implements Serializable {
    @JsonProperty("Result")
    private String Result;
    @JsonProperty("Message")
    private String Message;
    @JsonProperty("StatusCode")
    private String StatusCode;
}
