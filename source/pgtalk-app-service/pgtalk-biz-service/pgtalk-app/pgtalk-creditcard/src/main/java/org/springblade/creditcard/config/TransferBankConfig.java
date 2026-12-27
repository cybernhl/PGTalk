package org.springblade.creditcard.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * 银行卡配置类
 *
 * @author Tyd
 * @date 2021/09/22 11:21
 */
@RefreshScope
@Data
@Configuration
@ConfigurationProperties(prefix = "transfer-bank-config")
public class TransferBankConfig {
	private BigDecimal remittanceMin = new BigDecimal("10");
}
