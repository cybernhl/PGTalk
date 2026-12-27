package org.springblade.movie.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.MovieSetMapper;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.vo.MovieSetDetailVO;
import org.springblade.movie.service.IMovieSetService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Tyd
 * @date 2021/10/22 14:21
 */
@Service
public class MovieSetServiceImpl extends ServiceImpl<MovieSetMapper, MovieSet> implements IMovieSetService {

	@Override
	public List<MovieSet> getByMovieId(Long movieId) {
		return lambdaQuery()
			.eq(MovieSet::getIsDeleted, YesNoEnum.否.getCode())
			.eq(MovieSet::getMovieId, movieId)
			.list();
	}

    @Override
    public List<MovieSetDetailVO> getMovieSetList(Long userId, Long movieId) {
		return baseMapper.selectMovieSetList(userId, movieId).stream().map(this::buildMoviePayVO).collect(Collectors.toList());
	}

	@Override
	public MovieSetDetailVO getMovieSetDetail(Long userId, Long movieId, Long movieSetId) {
		MovieSetDetailVO movieSetDetailVO = baseMapper.getMovieSetDetail(userId, movieId, movieSetId);
		if (Func.isEmpty(movieSetDetailVO)) {
			return null;
		}
		return buildMoviePayVO(movieSetDetailVO);
	}

	private MovieSetDetailVO buildMoviePayVO(MovieSetDetailVO movieSetDetailVO) {
		Long buyRecordId = movieSetDetailVO.getBuyRecordId();
		if (buyRecordId == null && movieSetDetailVO.getMovieSetPrice().compareTo(BigDecimal.ZERO) > 0) {
			movieSetDetailVO.setIsPay(1);
			movieSetDetailVO.setMovieSetUrl("");
		} else {
			movieSetDetailVO.setIsPay(0);
		}
		return movieSetDetailVO;
	}

	@Override
	public boolean updatePraiseNum(Long movieId, Long movieSetId, boolean isPraise) {
		return this.update(Wrappers.lambdaUpdate(MovieSet.class)
			.eq(MovieSet::getId, movieSetId)
			.eq(MovieSet::getMovieId, movieId)
			.gt(!isPraise, MovieSet::getPraiseNum, 0)
			.setSql(isPraise, "praise_num = praise_num + 1")
			.setSql(!isPraise, "praise_num = praise_num - 1")
		);
	}

	@Override
	public boolean updateCommentNum(Long movieId, Long movieSetId, Integer count, boolean isComment) {
		return this.update(Wrappers.lambdaUpdate(MovieSet.class)
			.eq(MovieSet::getId, movieSetId)
			.eq(MovieSet::getMovieId, movieId)
			.gt(!isComment, MovieSet::getCommentNum, 0)
			.setSql(isComment, "comment_num = comment_num + " + count)
			.setSql(!isComment, "comment_num = comment_num - " + count)
		);
	}

	@Override
	public boolean updateShareNum(Long movieId, Long movieSetId, Integer count) {
		return this.update(Wrappers.lambdaUpdate(MovieSet.class)
			.eq(MovieSet::getId, movieSetId)
			.eq(MovieSet::getMovieId, movieId).setSql("share_num = share_num + " + count));
	}
}
