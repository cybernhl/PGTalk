package org.springblade.third.config;

import com.fasterxml.jackson.core.json.JsonWriteFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springblade.common.config.json.JavaTimeModule;
import org.springblade.common.resolver.LoginUserHandlerMethodArgumentResolver;
import org.springblade.core.tool.jackson.BladeJacksonProperties;
import org.springblade.core.tool.jackson.MappingApiJackson2HttpMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Collections;
import java.util.List;

/**
 * @author Tyd
 * @date 2020/11/28 10:41
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {


	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private BladeJacksonProperties properties;

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(new LoginUserHandlerMethodArgumentResolver());
	}

	@Override
	public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
		converters.removeIf(x -> x instanceof MappingApiJackson2HttpMessageConverter || x instanceof MappingJackson2HttpMessageConverter);
		objectMapper.enable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		objectMapper.enable(JsonWriteFeature.WRITE_NUMBERS_AS_STRINGS.mappedFeature());
		objectMapper.registerModule(JavaTimeModule.INSTANCE);
		converters.add(new MappingApiJackson2HttpMessageConverter(objectMapper, properties));
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/css/**").addResourceLocations("classpath:static/css/");
		registry.addResourceHandler("/js/**").addResourceLocations("classpath:static/js/");
		registry.addResourceHandler("/image/**").addResourceLocations("classpath:static/image/");
	}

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
