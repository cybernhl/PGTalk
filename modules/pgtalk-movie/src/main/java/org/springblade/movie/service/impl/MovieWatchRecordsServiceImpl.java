package org.springblade.movie.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.mapper.MovieWatchRecordsMapper;
import org.springblade.im.movie.dto.MovieWatchTimeDTO;
import org.springblade.im.movie.entity.MovieWatchRecords;
import org.springblade.im.movie.vo.MovieWatchRecordsVO;
import org.springblade.movie.service.IMovieWatchRecordsService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/10/22 14:21
 */
@Service
public class MovieWatchRecordsServiceImpl extends ServiceImpl<MovieWatchRecordsMapper, MovieWatchRecords> implements IMovieWatchRecordsService {

	@Override
	public IPage<MovieWatchRecordsVO> getMovieWatchRecords(PageDTO pageDTO, Long userId) {
		IPage<MovieWatchRecordsVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<MovieWatchRecordsVO> list = baseMapper.selectMovieWatchRecords(page, userId);
		return page.setRecords(list);
	}

	@Override
	@RedisLock(value = "UpdateWatchTimeLock:", param = "#userId")
	public boolean updateWatchTime(Long userId, MovieWatchTimeDTO watchTimeDTO) {
		MovieWatchRecords records = lambdaQuery()
			.eq(MovieWatchRecords::getUserId, userId)
			.eq(MovieWatchRecords::getMovieSetId, watchTimeDTO.getMovieSetId())
			.one();
		if (records == null) {
			records = new MovieWatchRecords();
			records.setMovieSetId(watchTimeDTO.getMovieSetId());
			records.setUserId(userId);
			records.setCreateTime(LocalDateTime.now());
		}
		records.setUpdateTime(LocalDateTime.now());
		records.setWatchTime(watchTimeDTO.getWatchTime());
		return saveOrUpdate(records);
	}
}
