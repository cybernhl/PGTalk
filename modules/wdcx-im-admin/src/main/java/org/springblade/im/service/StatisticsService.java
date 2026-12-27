package org.springblade.im.service;

import org.springblade.im.model.vo.IndexStatisticsVO;

import java.util.concurrent.ExecutionException;

public interface StatisticsService {

	IndexStatisticsVO statistics() throws ExecutionException, InterruptedException;
}
