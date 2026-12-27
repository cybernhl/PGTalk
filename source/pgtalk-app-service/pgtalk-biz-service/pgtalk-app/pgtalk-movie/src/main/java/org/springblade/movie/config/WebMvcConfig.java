package org.springblade.movie.config;

import com.fasterxml.jackson.core.json.JsonWriteFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springblade.common.config.json.JavaTimeModule;
import org.springblade.common.resolver.LoginUserHandlerMethodArgumentResolver;
import org.springblade.core.tool.jackson.BladeJacksonProperties;
import org.springblade.core.tool.jackson.MappingApiJackson2HttpMessageConverter;
import org.springblade.movie.interceptor.AuthorizationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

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

	@Autowired
	private AuthorizationInterceptor authorizationInterceptor;

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(authorizationInterceptor)
			.addPathPatterns("/movie/detail", "/movie/getMovieList", "/movie/movieSetDetail")
		;
	}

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

}
