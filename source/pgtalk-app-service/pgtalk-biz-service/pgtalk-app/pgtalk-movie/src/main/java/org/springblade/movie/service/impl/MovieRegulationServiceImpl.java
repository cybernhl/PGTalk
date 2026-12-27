package org.springblade.movie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.im.mapper.MovieRegulationMapper;
import org.springblade.im.movie.entity.MovieRegulation;
import org.springblade.im.third.entity.DeliveryRegulation;
import org.springblade.movie.service.IMovieRegulationService;
import org.springframework.stereotype.Service;

/**
 * @author Tyd
 * @date 2021/10/22 14:21
 */
@Slf4j
@Service
public class MovieRegulationServiceImpl extends ServiceImpl<MovieRegulationMapper, MovieRegulation> implements IMovieRegulationService {
	@Override
	public boolean isAgree(Long userId) {
		return this.lambdaQuery().eq(MovieRegulation::getUserId, userId).last("Limit 1").count() > 0;
	}

	@Override
	public boolean saveRegulation(Long loginUserId) {
		MovieRegulation movieRegulation = new MovieRegulation();
		movieRegulation.setUserId(loginUserId);
		return save(movieRegulation);
	}
}
