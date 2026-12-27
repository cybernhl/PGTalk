package org.springblade.im.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

import java.util.Collections;

/**
 * 重試
 *
 * @author Tyd
 * @date 2022/01/05 16:27
 */
@Configuration
public class RetryConfig {

	@Bean
	public RetryTemplate simpleRetryTemplate() {
		RetryTemplate retryTemplate = new RetryTemplate();
		// 设置重试策略，主要设置重试次数
		SimpleRetryPolicy policy = new SimpleRetryPolicy(5, Collections.<Class<? extends Throwable>, Boolean> singletonMap(Exception.class, true));
		retryTemplate.setRetryPolicy(policy);
		ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
		backOffPolicy.setInitialInterval(5000);
		backOffPolicy.setMultiplier(3);
		backOffPolicy.setMaxInterval(150000);
		retryTemplate.setBackOffPolicy(backOffPolicy);
		return retryTemplate;
	}

}
