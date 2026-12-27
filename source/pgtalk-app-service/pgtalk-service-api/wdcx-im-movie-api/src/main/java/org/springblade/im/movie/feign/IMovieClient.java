package org.springblade.im.movie.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.entity.MovieSet;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_MOVIE_NAME
)
public interface IMovieClient {

	String API_PREFIX = "/client";
	String GET_MOVIE_SET = API_PREFIX + "/get-movie-set";
	String MOVIE_CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/movie-credit-card-pay-success";
	String SAVE_MOVIE_BUY_RECORDS = API_PREFIX + "/save-movie-buy-records";
	String GET_MOVIE_BUY_RECORDS = API_PREFIX + "/get-movie-buy-records";
	String UPDATE_MOVIE_BUY_RECORD_STATUS = API_PREFIX + "/update-movie-buy-record-status";
	String CHECK_RECORDS = API_PREFIX + "/check-records";

	@PostMapping(GET_MOVIE_SET)
	R<MovieSet> getMovieSet(@RequestParam Long movieSetId);

	@PostMapping(MOVIE_CREDIT_CARD_PAY_SUCCESS)
	R<MovieBuyRecords> movieCreditCardPaySuccess(@RequestParam Long userId, @RequestParam String platformOrderNo,@RequestParam String extendData);

	@PostMapping(SAVE_MOVIE_BUY_RECORDS)
	R<Long> saveMovieBuyRecords(@RequestBody MovieBuyRecords record);

	@PostMapping(GET_MOVIE_BUY_RECORDS)
	R<MovieBuyRecords> getRecordsByOrderNo(@RequestParam String orderNo);

	@PostMapping(UPDATE_MOVIE_BUY_RECORD_STATUS)
	void updateMovieBuyRecordStatus(@RequestParam String orderNo, @RequestParam Integer code);

	@PostMapping(CHECK_RECORDS)
	R<String> checkRecords(@RequestParam Long userId, @RequestParam Long movieSetId);
}
