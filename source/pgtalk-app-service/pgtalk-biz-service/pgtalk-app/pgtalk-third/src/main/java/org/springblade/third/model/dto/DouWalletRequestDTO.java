package org.springblade.third.model.dto;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 多多钱包请求
 *
 * @author Tyd
 * @date 2021/03/03 16:59
 */
@Data
public class DouWalletRequestDTO implements Serializable {

    private String platform;
    private String un;
    private String code;
    @JSONField(name = "src_user_id")
    private String srcUserId;
    @JSONField(name = "src_user_account")
    private String srcUserAccount;
    @JSONField(name = "src_ref_code")
    private String srcRefCode;
    private String token;
    @JSONField(name = "currency_id")
    private String currencyId;
    private BigDecimal amount;
    private String title;
    @JSONField(name = "src_po_id")
    private String srcPoId;
    @JSONField(name = "pw_trade")
    private String pwTrade;

}
