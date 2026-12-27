package org.springblade.movie.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.enums.LiveCurrencyType;
import org.springblade.im.mapper.MovieMapper;
import org.springblade.im.movie.dto.BuyMovieDTO;
import org.springblade.im.movie.entity.Movie;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.vo.MovieDetailVO;
import org.springblade.im.movie.vo.MovieSetDetailVO;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.movie.service.IMovieBuyRecordsService;
import org.springblade.movie.service.IMoviePraiseService;
import org.springblade.movie.service.IMovieService;
import org.springblade.movie.service.IMovieSetService;
import org.springblade.movie.utils.MessageFactory;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Tyd
 * @date 2021/10/22 14:21
 */
@Slf4j
@Service
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements IMovieService {

	@Autowired
	private IMovieSetService movieSetService;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IMovieBuyRecordsService movieBuyRecordsService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private IMovieService movieService;
	@Autowired
	private IMoviePraiseService moviePraiseService;

	@Override
	public BladePage<MovieDetailVO> getMovieList(String keyword, PageDTO pageDTO) {
		Page<MovieDetailVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return BladePage.of(page.setRecords(baseMapper.getMovieList(page, Wrappers.<Movie>lambdaQuery()
			.eq(Movie::getStatus, IsEnable.enabled.getCode())
			.apply(Func.isNotBlank(keyword), "(locate( {0}, movie_category_name )> 0 OR locate( {1}, movie_type_name )> 0 OR locate( {2}, movie_name )> 0 OR locate( {3}, movie_introduce )> 0) ", keyword, keyword, keyword, keyword)
			.orderByAsc(Movie::getSort)
			.orderByDesc(Movie::getCreateTime))));
	}

	@Override
	public PgPage<MovieDetailVO> getMovieList(String keyword, Integer category, Integer movieCategory, Integer movieType, PageDTO pageDTO) {
		Page<MovieDetailVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(baseMapper.getMovieList(page, Wrappers.<Movie>lambdaQuery()
			.eq(Movie::getStatus, IsEnable.enabled.getCode())
			.eq(Func.isNotEmpty(movieCategory), Movie::getMovieCategory, movieCategory)
			.eq(Func.isNotEmpty(movieType), Movie::getMovieType, movieType)
			.eq(Func.isNotEmpty(category), Movie::getCategory, category)
			.and(Func.isNotBlank(keyword), item -> item.like(Movie::getMovieName, keyword).or().like(Movie::getMovieIntroduce, keyword))
			.orderByAsc(Movie::getSort)
			.orderByDesc(Movie::getCreateTime))));
	}

	@Override
	public MovieDetailVO detail(Long userId, Long movieId) {
		Movie movie = getById(movieId);
		MovieDetailVO movieVO = BeanUtil.copyProperties(movie, MovieDetailVO.class);
		if (movieVO == null) {
			return new MovieDetailVO();
		}
		if (YesNoEnum.是.getCode().equals(movie.getStatus())) {
			List<MovieSetDetailVO> movieSetList = movieSetService.getMovieSetList(userId, movieId);
			movieVO.setMovieSetList(movieSetList);
		} else {
			movieVO.setMovieSetList(new ArrayList<>());
		}
		return movieVO;
	}

	@Override
	public Result buyMovie(Long userId, BuyMovieDTO buyMovieDTO) {
		MovieSet movieSet = movieSetService.getById(buyMovieDTO.getMovieSetId());
		if (Func.isEmpty(movieSet) || YesNoEnum.是.getCode().equals(movieSet.getIsDeleted())) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		Movie movie = this.getById(movieSet.getMovieId());
		if (Func.isEmpty(movie)) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		MovieBuyRecords movieBuyRecords = movieBuyRecordsService.getBuyMovieRecord(userId, movieSet.getMovieId(), movieSet.getEpisodeNumber());
		if (movieBuyRecords != null) {
			return Result.createFail(TipConstant.ERROR);
		}
		String payPwd = buyMovieDTO.getPayPwd();
		if (StringUtils.isBlank(payPwd)) {
			return Result.createFail(TipConstant.PAY_PWD_INCORRECT);
		}
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		String value = ParamCache.getValue(SysConfigEnum.影片商家ID.getCode());
		if (Func.isBlank(value) && !Func.isNumeric(value)) {
			log.info("影片商家Id配置錯誤");
			return Result.createFail(TipConstant.ERROR);
		}
		Long businessId = Long.parseLong(value);
		if (LiveCurrencyType.钻石.getCode() == movie.getCurrencyType()) {
			return movieService.diamondBuyMovie(userId, businessId, movieSet);
		} else {
			return movieService.pgpBuyMovie(userId, businessId, buyMovieDTO, movieSet);
		}
	}

	@Override
	@GlobalTransactional
	public Result pgpBuyMovie(Long userId, Long businessId, BuyMovieDTO buyMovieDTO, MovieSet movieSet) {
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(userId, businessId, movieSet.getMovieSetPrice(), buyMovieDTO.getUsePt(), OrderType.Movie.getCode(), buyMovieDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBOR = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBOR.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		if (!financeClient.validateBalance(userId, realMoney).getData()) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		String orderNo = IdWorker.getIdStr();
		MovieBuyRecords records = new MovieBuyRecords();
		records.setMovieSetId(movieSet.getId());
		records.setMovieId(movieSet.getMovieId());
		records.setEpisodeNumber(movieSet.getEpisodeNumber());
		records.setOrderNo(orderNo);
		records.setBusinessId(businessId);
		Long recordId = movieBuyRecordsService.saveOrUpdateMovieBuyRecords(userId, discountActivityPayBOR, records, PayType.PGP, PayStatus.SUCCESS);
		if (recordId == 0) {
			return Result.createFail(TipConstant.ERROR);
		}
		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(businessId);
		transactionDTO.setContent("購買影片");
		transactionDTO.setRecordId(orderNo);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.購買影片支出.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.購買影片收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(movieSet.getMovieSetPrice());
		transactionDTO.setIsCreditCard(false);
		transactionDTO.setRealMoney(realMoney);
		transactionDTO.setDiscountMoney(discountActivityPayBOR.getDiscountMoney());
		transactionDTO.setPtDiscountMoney(discountActivityPayBOR.getPtDiscountMoney());
		transactionDTO.setCompanyBearMoney(discountActivityPayBOR.getCompanyBearMoney());
		transactionDTO.setPtCompanyBearMoney(discountActivityPayBOR.getPtCompanyBearMoney());
		transactionDTO.setUserPayAfterDiscount(discountActivityPayBOR.getUserPayAfterDiscount());
		transactionDTO.setCouponId(buyMovieDTO.getCouponId());
		transactionDTO.setPtMoneyType(MoneyTypeEnum.購買影片支付PT.getCode());
		transactionDTO.setOrderType(OrderType.Movie.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		asyncTaskExecutor.execute(() -> financeClient.createInvoice(userId, recordId.toString(), OrderType.Movie.getCode(), realMoney));
		this.sendMsg(userId, records);
		return Result.success(TipConstant.SUCCESS);
	}

	@Override
	@GlobalTransactional
	public Result diamondBuyMovie(Long userId, Long businessId, MovieSet movieSet) {
		BigDecimal movieSetPrice = movieSet.getMovieSetPrice();
		if (!financeClient.validateBalance(userId, movieSetPrice, WalletAccountEnum.钻石账户).getData()) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		String orderNo = IdWorker.getIdStr();
		MovieBuyRecords records = new MovieBuyRecords();
		records.setMovieSetId(movieSet.getId());
		records.setMovieId(movieSet.getMovieId());
		records.setEpisodeNumber(movieSet.getEpisodeNumber());
		records.setOrderNo(orderNo);
		records.setBusinessId(businessId);
		DiscountActivityPayBO discountActivityPayBO = new DiscountActivityPayBO().setAmount(movieSetPrice).setRealMoney(movieSetPrice);
		Long recordId = movieBuyRecordsService.saveOrUpdateMovieBuyRecords(userId, discountActivityPayBO, records, PayType.鑽石, PayStatus.SUCCESS);
		if (recordId == 0) {
			return Result.createFail(TipConstant.ERROR);
		}
		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(businessId);
		transactionDTO.setAmount(movieSetPrice);
		transactionDTO.setContent("PGTV-影片觀看");
		transactionDTO.setRecordId(recordId.toString());
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.購買影片支出.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.钻石账户.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.購買影片收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.直播钻石账户.getCode());
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		this.sendMsg(userId, records);
		return Result.success(TipConstant.SUCCESS);
	}

	private void sendMsg(Long userId, MovieBuyRecords records) {
		// 消費通知
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.movieConsumeNotice(user, records.getOrderNo(), records.getPayType(), records.getPayMoney(), records.getPtDiscountMoney());
		producerManger.sendForwardAndStoreMsg(msg, userId);
	}

	@Override
	public MovieDetailVO getGoodsMovie(Integer movieCategory) {
		Movie movie = this.lambdaQuery()
			.eq(Movie::getStatus, IsEnable.enabled.getCode())
			.eq(Movie::getCategory, 0)
			.eq(Movie::getMovieCategory, movieCategory)
			.eq(Movie::getIsGood, YesNoEnum.是.getCode())
			.last("Limit 1")
			.one();
		if (Func.isEmpty(movie)) {
			return null;
		}
		return BeanUtil.copy(movie, MovieDetailVO.class);
	}

	@Override
	public PgPage<MovieDetailVO> getCourseRecommend(Integer recommend, PageDTO pageDTO) {
		Page<MovieDetailVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(baseMapper.getMovieList(page, Wrappers.<Movie>lambdaQuery()
			.eq(Movie::getStatus, IsEnable.enabled.getCode())
			.eq(Movie::getCategory, 1)
			.eq(recommend == 0, Movie::getIsHot, YesNoEnum.是.getCode())
			.eq(recommend == 1, Movie::getIsNew, YesNoEnum.是.getCode())
			.eq(recommend == 2, Movie::getIsDiscount, YesNoEnum.是.getCode())
			.orderByAsc(Movie::getSort)
			.orderByDesc(Movie::getCreateTime))));
	}

	@Override
	public List<MovieDetailVO> getPayMovie() {
		return this.lambdaQuery()
			.eq(Movie::getStatus, IsEnable.enabled.getCode())
			.eq(Movie::getCategory, 0)
			.eq(Movie::getIsPay, YesNoEnum.是.getCode())
			.orderByAsc(Movie::getSort)
			.orderByDesc(Movie::getCreateTime).last("Limit 9").list()
			.stream().map(item -> {
				MovieDetailVO movieDetailVO = new MovieDetailVO();
				BeanUtil.copyProperties(item, movieDetailVO);
				return movieDetailVO;
			}).collect(Collectors.toList());
	}
}
