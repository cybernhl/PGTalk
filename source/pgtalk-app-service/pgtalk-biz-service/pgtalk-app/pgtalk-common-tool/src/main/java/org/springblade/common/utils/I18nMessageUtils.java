package org.springblade.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.Locale;

/**
 * @author Tyd
 * @date 2021/05/20 14:18
 */
@Slf4j
@Component
public class I18nMessageUtils {

	private static MessageSource messageSource;

	@Autowired
	public I18nMessageUtils(MessageSource messageSource) {
		I18nMessageUtils.messageSource = messageSource;
	}


	/**
	 * 获取单个国际化翻译值
	 * @param msgKey
	 * @return
	 */
	public static String get(String msgKey) {
		try {
			return messageSource.getMessage(msgKey, null, LocaleContextHolder.getLocale());
		} catch (Exception e) {
			log.error("国际化错误:{}", e.getMessage());
			return msgKey;
		}
	}

	/**
	 * 获取单个国际化翻译值
	 * @param msgKey
	 * @param defaultMsg
	 * @return
	 */
	public static String get(String msgKey, String defaultMsg) {
		try {
			return messageSource.getMessage(msgKey, null, LocaleContextHolder.getLocale());
		} catch (Exception e) {
			log.error("国际化错误:{}", e.getMessage());
			return defaultMsg;
		}
	}
	/**
	 * 获取多个参数取代的国际化翻译值
	 * @param msgKey
	 * @param defaultMsg
	 * @param arg
	 * @return
	 */
	public static String get(String msgKey, String defaultMsg, Object... arg) {
		try {
			msgKey = messageSource.getMessage(msgKey, arg, LocaleContextHolder.getLocale());
			return msgKey;
		} catch (Exception e) {
			log.error("国际化错误:{}", e.getMessage());
			return MessageFormat.format(defaultMsg, arg);
		}
	}
	/**
	 * 指定语言获得单个国际化翻译值
	 * @param msgKey
	 * @param defaultMsg
	 * @param language
	 * @return
	 */
	public static String getByLanguage(String msgKey, String defaultMsg, String language) {
		try {
			Locale locale = new Locale(language);
			msgKey = messageSource.getMessage(msgKey, null, locale);
			return msgKey;
		} catch (Exception e) {
			log.error("国际化错误:{}", e.getMessage());
			return defaultMsg;
		}
	}
	/**
	 * 指定语言获取多参数取代的国际化翻译值
	 * @param msgKey
	 * @param defaultMsg
	 * @param language
	 * @param arg
	 * @return
	 */
	public static String getByLanguage(String msgKey, String defaultMsg, String language, Object... arg) {
		try {
			Locale locale = new Locale(language);
			msgKey = messageSource.getMessage(msgKey, arg, locale);
			return msgKey;
		} catch (Exception e) {
			log.error("国际化错误:{}", e.getMessage());
			return MessageFormat.format(defaultMsg, arg);
		}
	}

}
