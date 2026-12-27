package org.springblade.creditcard.props;

import com.google.common.collect.Maps;
import com.hyweb.posapi_npg.Encrypt;
import com.hyweb.posapi_npg.auth_in_mac_24;
import lombok.Getter;
import lombok.Setter;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.common.enums.OrderType;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.utils.BCConvert;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 17:04
 */
@Getter
@Setter
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "creditcard.ctbc")
public class CtbcCreditCardConfig {

    private String requestUrl;

    private String merchantID;

    private String terminalID;

    private String merID;

    private String signKey;

    private String authResUrl;

    /**
     * 生成信用卡支付地址
     * @param cardAuthDTO
     * @return
     */
    public Result generateCreditCardPaymentAddress(CreditCardAuthDTO cardAuthDTO) {
        String signKey = this.getSignKey();
        String merID = this.getMerID();
        String merchantID = this.getMerchantID();
        String terminalID = this.getTerminalID();
        String option = "1";
        String txType = "0";
        String money = MoneyFormatUtils.moneyFormat(cardAuthDTO.getAmount(), 0);
        auth_in_mac_24 aim = new auth_in_mac_24(merchantID, terminalID, cardAuthDTO.getTransactionId(), money, txType, option, signKey);
        String inMac= aim.getMAC();

        Encrypt enc= new Encrypt();
        enc.setMerchantID(merchantID);
        enc.setTerminalID(terminalID);
        enc.setMerchantName("PGTalk");
        enc.setLidm(cardAuthDTO.getTransactionId());
        enc.setMerID(merID);
        enc.setCustomize("0");
        enc.setPurchAmt(money);
        enc.setTxType(txType);
        enc.setNumberOfPay("1");
        enc.setAutoCap("1");
        enc.setProdCode("");
        enc.setAuthResURL(String.format(this.getAuthResUrl(), OrderType.acquireByCode(cardAuthDTO.getOrderType()).name()));
        enc.setInMac(inMac);
        enc.setOrderDesc(BCConvert.bj2qj(cardAuthDTO.getRemark()));
        enc.Encryption(signKey);
		StringBuilder resultUrl = new StringBuilder(this.getRequestUrl().concat(StringPool.QUESTION_MARK));
		resultUrl.append("URLEnc=" + enc.getEnc());
		resultUrl.append(StringPool.AMPERSAND);
		resultUrl.append("merID=" + merID);
		resultUrl.append(StringPool.AMPERSAND);
		resultUrl.append("appType=" + cardAuthDTO.getAppType());
		Map<String, String> result = Maps.newHashMap();
		result.put("jumpType", "1");
		result.put("content", resultUrl.toString());
		return Result.data(result);
    }
}
