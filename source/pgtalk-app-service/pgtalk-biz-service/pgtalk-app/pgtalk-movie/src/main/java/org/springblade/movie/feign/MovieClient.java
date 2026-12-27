package org.springblade.movie.feign;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.enums.LineRechargeStatus;
import org.springblade.im.finance.enums.PayModelEnums;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.feign.IMovieClient;
import org.springblade.movie.service.IMovieBuyRecordsService;
import org.springblade.movie.service.IMovieSetService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;

/**
 * 外送服務
 *
 * @author Tyd
 * @date 2021/10/26 14:16
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class MovieClient implements IMovieClient {

	private IMovieSetService movieSetService;

	private IMovieBuyRecordsService movieBuyRecordsService;

	@Override
	public R<MovieSet> getMovieSet(Long movieSetId) {
		MovieSet movieSet = movieSetService.getById(movieSetId);
		if (movieSet == null) {
			return R.fail(TipConstant.PRODUCT_NOT_EXIT);
		}
		return R.data(movieSetService.getById(movieSetId));
	}

	@Override
	public R<MovieBuyRecords> movieCreditCardPaySuccess(Long userId, String platformOrderNo, String extendData) {
		return movieBuyRecordsService.movieCreditCardPaySuccess(userId,platformOrderNo,extendData);
	}

	@Override
	public R<Long> saveMovieBuyRecords(MovieBuyRecords record) {
		return R.data(movieBuyRecordsService.saveMovieBuyRecords(record));
	}

	@Override
	public R<MovieBuyRecords> getRecordsByOrderNo(String orderNo) {
		MovieBuyRecords records = movieBuyRecordsService.getByOrderNo(orderNo);
		if (records == null) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(records);
	}

	@Override
	public void updateMovieBuyRecordStatus(String orderNo, Integer code) {
		movieBuyRecordsService.update(Wrappers.<MovieBuyRecords>lambdaUpdate()
			.eq(MovieBuyRecords::getTransactionId, orderNo).eq(MovieBuyRecords::getPayType, PayModelEnums.信用卡.getValue())
			.set(code == 501, MovieBuyRecords::getStatus, LineRechargeStatus.CANCEL.getCode())
			.set(code == 502, MovieBuyRecords::getStatus, LineRechargeStatus.FILE.getCode())
			.set(MovieBuyRecords::getUpdateTime, LocalDateTime.now())
		);
	}

	@Override
	public R<String> checkRecords(Long userId, Long movieSetId) {
		MovieSet movieSet = movieSetService.getById(movieSetId);
		if (movieSet == null || YesNoEnum.是.getCode().equals(movieSet.getIsDeleted())) {
			return R.fail(TipConstant.ERROR);
		}
		MovieBuyRecords movieBuyRecords = movieBuyRecordsService.getBuyMovieRecord(userId, movieSet.getMovieId(), movieSet.getEpisodeNumber());
		if (movieBuyRecords == null) {
			return R.data(TipConstant.SUCCESS);
		}
		return R.fail(TipConstant.ERROR);
	}
}
