package org.springblade.common.config.i18n;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.Language;
import org.springblade.core.tool.utils.Func;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

/**
 * @author Tyd
 * @date 2021/05/20 11:51
 */
@Slf4j
@Configuration
public class LocaleConfig {

	@Bean
	public LocaleResolver localeResolver(){
		return new LanguageLocaleResolver();
	}

	/**
	 * 语言解析
	 */
	protected static class LanguageLocaleResolver implements LocaleResolver{

		@Override
		public Locale resolveLocale(HttpServletRequest request) {
			Locale locale = Locale.TAIWAN;
			String language = request.getParameter("language");
			if (Func.isBlank(language)) {
				language = request.getHeader("language");
			}
			if(Func.isNotEmpty(language)){
				String[] split = Func.split(Language.acquireByCode(language).getValue(), "_");
				locale = new Locale(split[0],split[1]);
			}
			return locale;
		}

		@Override
		public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {

		}
	}

}
