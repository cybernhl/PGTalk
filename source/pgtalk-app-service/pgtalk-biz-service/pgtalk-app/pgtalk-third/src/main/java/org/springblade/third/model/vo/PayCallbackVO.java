package org.springblade.third.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * PayCallbackVO
 *
 * @author Tyd
 * @date 2020/08/24 15:00
 */
@Data
public class PayCallbackVO implements Serializable {

    private Integer code;

    private String msg;

    private Map<String, String> resource;

}
