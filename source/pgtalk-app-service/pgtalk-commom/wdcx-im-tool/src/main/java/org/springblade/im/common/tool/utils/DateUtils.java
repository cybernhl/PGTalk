/**
 * Copyright (c) 2016-2019 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package org.springblade.im.common.tool.utils;

import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springblade.core.tool.utils.DateUtil;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;

/**
 * 日期处理
 *
 * @author Mark sunlightcs@gmail.com
 */
public class DateUtils extends DateUtil {

	/** 时间格式(yyyy-MM-dd) */
	public final static String YEAR_MONTH = "MM-dd";
	/** 时间格式(yyyy-MM-dd) */
	public final static String DATE_PATTERN = "yyyy-MM-dd";
	/** 时间格式(yyyy-MM-dd HH:mm:ss) */
	public final static String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

	public static SimpleDateFormat ymdhms = new SimpleDateFormat(DATE_TIME_PATTERN);

	public static SimpleDateFormat ymd = new SimpleDateFormat(DATE_PATTERN);

	/**
	 * 星期
	 */
	public static final String[] weekDays = {"星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六"};


	/**
	 * 日期格式化 日期格式为：yyyy-MM-dd
	 * @param date  日期
	 * @return  返回yyyy-MM-dd格式日期
	 */
	public static String format(Date date) {
		return format(date, DATE_PATTERN);
	}

	/**
	 * 日期格式化 日期格式为：yyyy-MM-dd
	 * @param date  日期
	 * @param pattern  格式，如：DateUtils.DATE_TIME_PATTERN
	 * @return  返回yyyy-MM-dd格式日期
	 */
	public static String format(Date date, String pattern) {
		if(date != null){
			SimpleDateFormat df = new SimpleDateFormat(pattern);
			return df.format(date);
		}
		return null;
	}

	/**
	 * 字符串转换成日期
	 * @param strDate 日期字符串
	 * @param pattern 日期的格式，如：DateUtils.DATE_TIME_PATTERN
	 */
	public static Date stringToDate(String strDate, String pattern) {
		if (StringUtils.isBlank(strDate)){
			return null;
		}

		DateTimeFormatter fmt = DateTimeFormat.forPattern(pattern);
		return fmt.parseLocalDateTime(strDate).toDate();
	}

	/**
	 * 根据周数，获取开始日期、结束日期
	 * @param week  周期  0本周，-1上周，-2上上周，1下周，2下下周
	 * @return  返回date[0]开始日期、date[1]结束日期
	 */
	public static Date[] getWeekStartAndEnd(int week) {
		DateTime dateTime = new DateTime();
		LocalDate date = new LocalDate(dateTime.plusWeeks(week));

		date = date.dayOfWeek().withMinimumValue();
		Date beginDate = date.toDate();
		Date endDate = date.plusDays(6).toDate();
		return new Date[]{beginDate, endDate};
	}

	/**
	 * 对日期的【秒】进行加/减
	 *
	 * @param date 日期
	 * @param seconds 秒数，负数为减
	 * @return 加/减几秒后的日期
	 */
	public static Date addDateSeconds(Date date, int seconds) {
		DateTime dateTime = new DateTime(date);
		return dateTime.plusSeconds(seconds).toDate();
	}

	/**
	 * 对日期的【分钟】进行加/减
	 *
	 * @param date 日期
	 * @param minutes 分钟数，负数为减
	 * @return 加/减几分钟后的日期
	 */
	public static Date addDateMinutes(Date date, int minutes) {
		DateTime dateTime = new DateTime(date);
		return dateTime.plusMinutes(minutes).toDate();
	}

	/**
	 * 对日期的【小时】进行加/减
	 *
	 * @param date 日期
	 * @param hours 小时数，负数为减
	 * @return 加/减几小时后的日期
	 */
	public static Date addDateHours(Date date, int hours) {
		DateTime dateTime = new DateTime(date);
		return dateTime.plusHours(hours).toDate();
	}

	/**
	 * 对日期的【天】进行加/减
	 *
	 * @param date 日期
	 * @param days 天数，负数为减
	 * @return 加/减几天后的日期
	 */
	public static Date addDateDays(Date date, int days) {
		DateTime dateTime = new DateTime(date);
		return dateTime.plusDays(days).toDate();
	}

	/**
	 * 对日期的【周】进行加/减
	 *
	 * @param date 日期
	 * @param weeks 周数，负数为减
	 * @return 加/减几周后的日期
	 */
	public static Date addDateWeeks(Date date, int weeks) {
		DateTime dateTime = new DateTime(date);
		return dateTime.plusWeeks(weeks).toDate();
	}

	/**
	 * 对日期的【月】进行加/减
	 *
	 * @param date 日期
	 * @param months 月数，负数为减
	 * @return 加/减几月后的日期
	 */
	public static Date addDateMonths(Date date, int months) {
		DateTime dateTime = new DateTime(date);
		return dateTime.plusMonths(months).toDate();
	}

	/**
	 * 对日期的【年】进行加/减
	 *
	 * @param date 日期
	 * @param years 年数，负数为减
	 * @return 加/减几年后的日期
	 */
	public static Date addDateYears(Date date, int years) {
		DateTime dateTime = new DateTime(date);
		return dateTime.plusYears(years).toDate();
	}

	/**
	 * 获取当前时间
	 *
	 * @return 当前时间
	 */
	public static Date now() {
		return new Date();
	}

	/**
	 * 判断某一时间是否在一个区间内
	 *
	 * @param sourceTime
	 *            时间区间,半闭合,如[10:00-20:00)
	 * @param curTime
	 *            需要判断的时间 如10:00
	 * @return
	 * @throws IllegalArgumentException
	 */
	public static boolean isInTime(String sourceTime, Date curTime) {
		if (sourceTime == null || !sourceTime.contains("-") || !sourceTime.contains(":")) {
			throw new IllegalArgumentException("Illegal Argument arg:" + sourceTime);
		}
		String[] args = sourceTime.split("-");
		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
		try {
			if (args[1].equals("00:00")) {
				args[1] = "24:00";
			}
			long now = sdf.parse(format(curTime, "HH:mm")).getTime();
			long start = sdf.parse(args[0]).getTime();
			long end = sdf.parse(args[1]).getTime();
			if (end < start) {
				if (now >= end && now < start) {
					return false;
				} else {
					return true;
				}
			} else {
				if (now >= start && now < end) {
					return true;
				} else {
					return false;
				}
			}
		} catch (ParseException e) {
			e.printStackTrace();
			throw new IllegalArgumentException("Illegal Argument arg:" + sourceTime);
		}
	}

	/**
	 * 获得当前年份
	 *
	 * @author Tyd
	 * @date 2019/5/22 17:55
	 */
	public static int getCurrentYear() {

		Calendar calendar = Calendar.getInstance();

		return calendar.get(Calendar.YEAR);
	}

	/**
	 * 获得当前月份
	 *
	 * @author Tyd
	 * @date 2019/5/22 17:55
	 */
	public static int getCurrentMonth() {

		Calendar calendar = Calendar.getInstance();

		return calendar.get(Calendar.MONTH) + 1;
	}

	/**
	 * 获取某天开始时间
	 *
	 * @author Tyd
	 * @date 2019/6/28 18:24
	 */
	public static Date getStartTime(Date date) {
		Calendar todayStart = Calendar.getInstance();
		todayStart.setTime(date);
		todayStart.set(Calendar.HOUR_OF_DAY, 0);
		todayStart.set(Calendar.MINUTE, 0);
		todayStart.set(Calendar.SECOND, 0);
		todayStart.set(Calendar.MILLISECOND, 0);
		return todayStart.getTime();
	}

	/**
	 * 获取某天结束时间
	 *
	 * @author Tyd
	 * @date 2019/6/28 18:24
	 */
	public static Date getEndTime(Date date) {
		Calendar todayEnd = Calendar.getInstance();
		todayEnd.setTime(date);
		todayEnd.set(Calendar.HOUR_OF_DAY, 23);
		todayEnd.set(Calendar.MINUTE, 59);
		todayEnd.set(Calendar.SECOND, 59);
		todayEnd.set(Calendar.MILLISECOND, 999);
		return todayEnd.getTime();
	}

	/**
	 * 获取指定年月的第一天
	 * @param year
	 * @param month
	 * @return
	 */
	public static String getFirstDayOfMonth(int year, int month) {
		Calendar cal = Calendar.getInstance();
		//设置年份
		cal.set(Calendar.YEAR, year);
		//设置月份
		cal.set(Calendar.MONTH, month-1);
		//获取某月最小天数
		int firstDay = cal.getMinimum(Calendar.DATE);
		//设置日历中月份的最小天数
		cal.set(Calendar.DAY_OF_MONTH,firstDay);
		//格式化日期
		SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
		return sdf.format(cal.getTime());
	}

	/**
	 * 获取指定年月的最后一天
	 * @param year
	 * @param month
	 * @return
	 */
	public static String getLastDayOfMonth(int year, int month) {
		Calendar cal = Calendar.getInstance();
		//设置年份
		cal.set(Calendar.YEAR, year);
		//设置月份
		cal.set(Calendar.MONTH, month-1);
		//获取某月最大天数
		int lastDay = cal.getActualMaximum(Calendar.DATE);
		//设置日历中月份的最大天数
		cal.set(Calendar.DAY_OF_MONTH, lastDay);
		//格式化日期
		SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
		return sdf.format(cal.getTime());
	}

	/**
	 * 返回两个时间的天数
	 * @param beginDate
	 * @param endDate
	 */
	public static int getDayBetweenTime(Date beginDate,Date endDate){
		long diff = endDate.getTime() - beginDate.getTime();
		Long days = ( endDate.getTime() - beginDate.getTime()) / (1000 * 60 * 60 * 24);
		return days.intValue();
	}

	/**
	 * 计算时间差
	 *
	 * @param dateStr 17:00:00
	 * @param date
	 * @return
	 */
	public static String calculateTheTimeDifference(String dateStr, Date date) {

		String[] split = StringUtils.split(dateStr, ":");

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(split[0]));
		calendar.set(Calendar.MINUTE, Integer.parseInt(split[1]));
		calendar.set(Calendar.SECOND, 0);

		Date curTime = calendar.getTime();

		long nd = 1000 * 24 * 60 * 60;

		long nh = 1000 * 60 * 60;

		long nm = 1000 * 60;

		long ns = 1000;

		// 获得两个时间的毫秒时间差异
		long diff = curTime.getTime() - date.getTime();

		// 计算差多少天
		//long day = diff / nd;
		// 计算差多少小时
		long hour = diff % nd / nh;
		// 计算差多少分钟
		long min = diff % nd % nh / nm;
		// 计算差多少秒//输出结果
		long sec = diff % nd % nh % nm / ns;

		calendar.set(Calendar.HOUR_OF_DAY, Integer.valueOf(hour + ""));
		calendar.set(Calendar.MINUTE, Integer.valueOf(min + ""));
		calendar.set(Calendar.SECOND, Integer.valueOf(sec + ""));

		return format(calendar.getTime(), "HH:mm:ss");
	}

	/***
	 *
	 * @Title: timeStampms2Date
	 * @Description:  毫秒时间戳转换成日期格式字符串
	 * @param @param seconds 精确到秒的字符串
	 * @param @param format
	 * @param @return    参数
	 * @return String    返回类型
	 * @throws
	 */
	public static String timeStampms2Date(String seconds,String format) {
		if(seconds == null || seconds.isEmpty() || seconds.equals("null")){
			return "";
		}
		if(format == null || format.isEmpty()){
			format = "yyyy-MM-dd HH:mm:ss";
		}
		SimpleDateFormat sdf = new SimpleDateFormat(format);
		return sdf.format(new Date(Long.valueOf(seconds)));
	}

	/***
	 *
	 * @Title: timeStamp2Date
	 * @Description: 时间戳转换成日期格式字符串
	 * @param @param seconds 精确到秒的字符串
	 * @param @param format
	 * @param @return    参数
	 * @return String    返回类型
	 * @throws
	 */
	public static String timeStamp2Date(String seconds,String format) {
		if(seconds == null || seconds.isEmpty() || seconds.equals("null")){
			return "";
		}
		if(format == null || format.isEmpty()){
			format = "yyyy-MM-dd HH:mm:ss";
		}
		SimpleDateFormat sdf = new SimpleDateFormat(format);
		return sdf.format(new Date(Long.valueOf(seconds+"000")));
	}

	/***
	 *
	 * @Title: date2TimeStamp
	 * @Description: 日期格式字符串转换成时间戳
	 * @param @param date_str 字符串日期
	 * @param @param format
	 * @param @return    参数
	 * @return String    返回类型
	 * @throws
	 */
	public static String date2TimeStamp(String date_str,String format){
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(format);
			return String.valueOf(sdf.parse(date_str).getTime()/1000);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}

	/***
	 *
	 * @Title: timeStamp
	 * @Description: 取得当前时间戳（精确到秒）
	 * @param @return    参数
	 * @return String    返回类型
	 * @throws
	 */
	public static String timeStamp(){
		long time = System.currentTimeMillis();
		String t = String.valueOf(time/1000);
		return t;
	}

	/**
	 * 计算当前时间到凌晨24点分钟数
	 *
	 * @author Tyd
	 * @date 2019/5/21 14:22
	 */
	public static long getDayEndTime() {
		Date currentTime = DateUtils.now();
		Date endTime = null;
		try {
			endTime = DateUtils.ymdhms.parse(DateUtils.ymd.format(currentTime)
				+ " 23:59:59");
		} catch (ParseException e) {
			e.printStackTrace();
		}
		long t = endTime.getTime() - currentTime.getTime();
		return t / 60000;
	}

	/**
	 * 时间转 Instant
	 *
	 * @param dateTime 时间
	 * @return Instant
	 */
	public static Instant toInstant(LocalDateTime dateTime) {
		return dateTime.atZone(ZoneId.systemDefault()).toInstant();
	}

	/**
	 * 转换成 date
	 *
	 * @param dateTime LocalDateTime
	 * @return Date
	 */
	public static Date toDate(LocalDateTime dateTime) {
		return Date.from(toInstant(dateTime));
	}

	/**
	 * Date转LocalDate
	 * @param date
	 */
	public static java.time.LocalDate toDate(Date date) {
		if (null == date) {
			return null;
		}
		return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	}

	/**
	 * 获取当前日期是星期几
	 *
	 * @param dt
	 * @return
	 */
	public static String getWeekOfDate(Date dt) {
		String[] weekDays = {"星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六"};
		Calendar cal = Calendar.getInstance();
		cal.setTime(dt);
		int w = cal.get(Calendar.DAY_OF_WEEK) - 1;
		if (w < 0) {
			w = 0;
		}
		return weekDays[w];
	}

	/**
	 * 获取当前月份第一天的日期
	 *
	 * @return 格式化后的日期
	 */
	public static String getFirstDayOfThisMonth() {
		SimpleDateFormat myFormatter = new SimpleDateFormat(DATE_PATTERN);
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.DAY_OF_MONTH, 1);
		return myFormatter.format(cal.getTime());
	}

	/**
	 * 获取当前月份最后一天
	 *
	 * @return 格式化的日期
	 */
	public static String getMaxDayOfThisMonth() {
		SimpleDateFormat myFormatter = new SimpleDateFormat(DATE_PATTERN);
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.DATE, 1);
		cal.roll(Calendar.DATE, -1);
		return myFormatter.format(cal.getTime());
	}

	/**
	 * 判断当前时间在时间区间内
	 * @param nowTime   当前时间
	 * @param startTime	开始时间
	 * @param endTime   结束时间
	 * @return
	 */
	public static boolean isEffectiveDate(Date nowTime, Date startTime, Date endTime) {
		if (nowTime.getTime() == startTime.getTime()
			|| nowTime.getTime() == endTime.getTime()) {
			return true;
		}
		Calendar date = Calendar.getInstance();
		date.setTime(nowTime);
		Calendar begin = Calendar.getInstance();
		begin.setTime(startTime);
		Calendar end = Calendar.getInstance();
		end.setTime(endTime);
		if (date.after(begin) && date.before(end)) {
			return true;
		} else {
			return false;
		}
	}

	public static boolean isEffectiveDate(Long nowTime, Long startTime, Long endTime) {
		return nowTime >= startTime && nowTime <= endTime;
	}

	public static Date localDateTime2Date( LocalDateTime localDateTime){
		ZoneId zoneId = ZoneId.systemDefault();
		ZonedDateTime zdt = localDateTime.atZone(zoneId);
		Date date = Date.from(zdt.toInstant());
		return date;
	}

	public static LocalDateTime timestampToLocalDateTime(int timestamp) {
		return LocalDateTime.ofEpochSecond(timestamp, 0, ZoneOffset.ofHours(8));
	}

	/**
	 * 获取相差的分钟
	 *
	 * @return 分钟数
	 */
	public static int getDiffMinute(LocalDateTime begTime, LocalDateTime endTime) {
		Duration duration = Duration.between(begTime, endTime);
		System.out.println(begTime + " 与 " + endTime + " 间隔  " + "\n"
			+ " 天 :" + duration.toDays() + "\n"
			+ " 时 :" + duration.toHours() + "\n"
			+ " 分 :" + duration.toMinutes() + "\n"
			+ " 毫秒 :" + duration.toMillis() + "\n"
			+ " 纳秒 :" + duration.toNanos() + "\n"
		);
		long minutes = duration.toMinutes();
		long millis = duration.toMillis();
		if (millis / 1000 > 0) {
			minutes++;
		}
		return (int) minutes;
	}

	/**
	 * 获取时间
	 *
	 * @param begTime 开始时间
	 * @param endTime 结束时间
	 * @return xx时xx分xx秒
	 */
	public static String getTime(LocalDateTime begTime, LocalDateTime endTime) {
		Duration duration = Duration.between(begTime, endTime);
		long hour = duration.getSeconds() / ChronoUnit.HOURS.getDuration().getSeconds();
		long minute = (duration.getSeconds() - ChronoUnit.HOURS.getDuration().getSeconds() * hour) / ChronoUnit.MINUTES.getDuration().getSeconds();
		long second = (duration.getSeconds() - ChronoUnit.HOURS.getDuration().getSeconds() * hour) - minute * ChronoUnit.MINUTES.getDuration().getSeconds();
		StringBuilder stringBuilder = new StringBuilder();
		if (hour > 0) {
			stringBuilder.append(hour).append("時");
		}
		if (minute > 0 || hour > 0) {
			stringBuilder.append(minute).append("分");
		}
		if (second > 0 || hour > 0 || minute > 0) {
			stringBuilder.append(second).append("秒");
		}
		return stringBuilder.toString();
	}

	/**
	 * 获取某天结束时间
	 * @param localDateTime
	 * @return
	 */
	public static LocalDateTime getEndTime(LocalDateTime localDateTime) {
		return LocalDateTime.of(localDateTime.toLocalDate(), LocalTime.MAX);
	}

	/**
	 * Checks if two date objects are on the same day ignoring time
	 */
	public static boolean isSameDay(final Date date1, final Date date2) {
		if (date1 == null || date2 == null) {
			throw new IllegalArgumentException("The date must not be null");
		}
		final Calendar cal1 = Calendar.getInstance();
		cal1.setTime(date1);
		final Calendar cal2 = Calendar.getInstance();
		cal2.setTime(date2);
		return isSameDay(cal1, cal2);
	}

	/**
	 * Checks if two calendar objects are on the same day ignoring time.
	 */
	public static boolean isSameDay(final Calendar cal1, final Calendar cal2) {
		if (cal1 == null || cal2 == null) {
			throw new IllegalArgumentException("The date must not be null");
		}
		return cal1.get(Calendar.ERA) == cal2.get(Calendar.ERA) &&
			cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
			cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
	}

	/**
	 * 每周的第一天和最后一天
	 * @param date
	 * @param dateFormat
	 * @return
	 */
	public static String getFirstAndLastOfWeek(Date date, String dateFormat) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		int d;
		if (cal.get(Calendar.DAY_OF_WEEK) == 1) {
			d = -6;
		} else {
			d = 2 - cal.get(Calendar.DAY_OF_WEEK);
		}
		cal.add(Calendar.DAY_OF_WEEK, d);
		// 所在周开始日期
		String start = format(cal.getTime(), dateFormat);
		cal.add(Calendar.DAY_OF_WEEK, 6);
		// 所在周结束日期
		String end = format(cal.getTime(), dateFormat);
		return start + "_" + end;
	}

	/**
	 * 每月的第一天和最后一天
	 * @param date
	 * @param dateFormat
	 * @return
	 */
	public static String getFirstAndLastOfMonth(Date date, String dateFormat) {
		//获取当前月第一天：
		Calendar start = Calendar.getInstance();
		start.setTime(date);
		start.add(Calendar.MONTH, 0);
		start.set(Calendar.DAY_OF_MONTH,1);
		String first =  format(start.getTime(), dateFormat);

		//获取当前月最后一天
		Calendar end = Calendar.getInstance();
		end.setTime(date);
		end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
		String last = format(end.getTime(), dateFormat);
		return first+"_"+last;
	}

	/**
	 * 判断时间是否在时间段内
	 *
	 * @param nowTime
	 * @param beginTime
	 * @param endTime
	 * @return
	 */
	public static boolean belongCalendar(Date nowTime, Date beginTime, Date endTime) {
		Calendar date = Calendar.getInstance();
		date.setTime(nowTime);
		Calendar begin = Calendar.getInstance();
		begin.setTime(beginTime);
		Calendar end = Calendar.getInstance();
		end.setTime(endTime);
		if (date.after(begin) && date.before(end)) {
			return true;
		} else if (nowTime.compareTo(beginTime) == 0 || nowTime.compareTo(endTime) == 0) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 获取0点时刻
	 *
	 * @author Tyd
	 * @date 2019/5/21 14:22
	 */
	public static Date getBeforeDayZeroTime(int day) {
		LocalDateTime localDateTime = LocalDateTime.now();
		if (day != 0) {
			localDateTime = localDateTime.minusDays(day);
		}
		Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
		return parse((formatDate(date) + " 00:00:00"), PATTERN_DATETIME);
	}

	public static LocalDateTime getStartTime (int beforeDay) {
		return LocalDateTime.of(java.time.LocalDate.now(),LocalTime.MIN).minusDays(beforeDay);
	}

	public static LocalDateTime getStartTime (LocalDateTime localDateTime) {
		return LocalDateTime.of(localDateTime.toLocalDate(),LocalTime.MIN);
	}

}
