package org.springblade.activity.service.impl;

import org.junit.Before;
import org.junit.Test;
import org.springframework.util.Assert;

import java.time.LocalDate;

public class ConcertRefundRuleTest {

	/**
	 * 當前時間
	 */
	private LocalDate now;
	/**
	 * 活動時間
	 */
	private LocalDate activityDate;

	@Before
	public void init() {
		now = LocalDate.of(2022, 2, 28);
		activityDate = LocalDate.of(2022, 4, 1);
	}

	@Test
	public void 演出日前第31日前() {
		int begin = 31;
		int end = 180;
		LocalDate beginDate = activityDate.minusDays(end);
		LocalDate endDate = activityDate.minusDays(begin);
		Assert.state(beginDate.isBefore(now) && endDate.isAfter(now) || (beginDate.isEqual(now) || endDate.isEqual(now)), "日期不符合");
	}


	@Test
	public void 演出日前第11日至30日內() {
		int begin = 11;
		int end = 30;
		LocalDate beginDate = activityDate.minusDays(end);
		LocalDate endDate = activityDate.minusDays(begin);
		Assert.state(beginDate.isBefore(now) && endDate.isAfter(now) || (beginDate.isEqual(now) || endDate.isEqual(now)), "日期不符合");
	}

	@Test
	public void 演出日前第3日至10日內() {
		int begin = 3;
		int end = 10;
		LocalDate beginDate = activityDate.minusDays(end);
		LocalDate endDate = activityDate.minusDays(begin);
		Assert.state(beginDate.isBefore(now) && endDate.isAfter(now) || (beginDate.isEqual(now) || endDate.isEqual(now)), "日期不符合");
	}

	@Test
	public void 演出日前第2日內() {
		int begin = 0;
		int end = 2;
		LocalDate beginDate = activityDate.minusDays(end);
		LocalDate endDate = activityDate.minusDays(begin);
		Assert.state(beginDate.isBefore(now) && endDate.isAfter(now) || (beginDate.isEqual(now) || endDate.isEqual(now)), "日期不符合");
	}
}
