package org.springblade.movie.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.OrderType;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.MovieBuyRecordsMapper;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.vo.MovieBuyRecordsVO;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.movie.service.IMovieBuyRecordsService;
import org.springblade.movie.service.IMovieCategoryService;
import org.springblade.movie.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author Tyd
 * @date 2021/10/22 14:21
 */
@Slf4j
@Service
public class MovieBuyRecordsServiceImpl extends ServiceImpl<MovieBuyRecordsMapper, MovieBuyRecords> implements IMovieBuyRecordsService {

	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private IMovieCategoryService movieCategoryService;

	@Override
	public IPage<MovieBuyRecordsVO> getMovieBuyRecords(PageDTO pageDTO, Long userId) {
		IPage<MovieBuyRecordsVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		//電影
		Map<String, String> movie = movieCategoryService.movieCategoryDetail(0);
		//課程
		Map<String, String> course = movieCategoryService.movieCategoryDetail(1);
		List<MovieBuyRecordsVO> list = baseMapper.selectMovieBuyRecords(page, userId);
		for (MovieBuyRecordsVO movieBuyRecordsVO : list) {
			//category 分類（0 電影 1 課程）
			Integer category = movieBuyRecordsVO.getCategory();
			//影片類型(二級分類)
			String movieType = movieBuyRecordsVO.getMovieType();
			List<String> strings = Func.toStrList(movieType);
			List<String> childList = new ArrayList<>();
			if (category.equals(0)) {
				for (String typeStr : strings) {
					for (Map.Entry<String, String> stringStringEntry : movie.entrySet()) {
						if (typeStr.equals(stringStringEntry.getKey())) {
							childList.add(stringStringEntry.getValue());
						}
					}
				}
				movieBuyRecordsVO.setChildList(childList);
			}
			if (category.equals(1)) {
				for (String typeStr : strings) {
					for (Map.Entry<String, String> stringStringEntry : course.entrySet()) {
						if (typeStr.equals(stringStringEntry.getKey())) {
							childList.add(stringStringEntry.getValue());
						}
					}
				}
				movieBuyRecordsVO.setChildList(childList);
			}
		}
		return page.setRecords(list);
	}

	@Override
	public MovieBuyRecords getByOrderNo(String orderNo) {
		return lambdaQuery()
			.eq(MovieBuyRecords::getOrderNo, orderNo)
			.one();
	}

	@Override
	public Long saveOrUpdateMovieBuyRecords(Long userId, DiscountActivityPayBO discountActivityPayBO, MovieBuyRecords movieBuyRecords, PayType payType, PayStatus payStatus) {
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());

		movieBuyRecords.setPaymentAmountTotal(discountActivityPayBO.getAmount());
		movieBuyRecords.setPayMoney(realMoney);

		// 優惠券折扣
		movieBuyRecords.setCouponId(discountActivityPayBO.getCouponId());
		movieBuyRecords.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		movieBuyRecords.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		movieBuyRecords.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());

		// 优惠折扣活动
		movieBuyRecords.setDiscount(discountActivityPayBO.getDiscountMoney());   //用户折扣金额
		movieBuyRecords.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());   //公司承担
		movieBuyRecords.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney()); //商家承担
		movieBuyRecords.setUserPayAfterDiscount(userPayAfterDiscount);    //用户折扣后支付金额
		movieBuyRecords.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());   //商家折扣后到账

		// PT活动
		movieBuyRecords.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());   //用户折扣PT金额
		movieBuyRecords.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());   //商家承担
		movieBuyRecords.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());   //平台承担
		movieBuyRecords.setMerchantRealMoney(merchantRealMoney);    //商家实际到账金额

		movieBuyRecords.setPayType(payType.getCode());
		movieBuyRecords.setStatus(payStatus.getCode());
		movieBuyRecords.setCreateTime(LocalDateTime.now());
		movieBuyRecords.setUpdateTime(LocalDateTime.now());

		movieBuyRecords.setUserId(userId);
		saveOrUpdate(movieBuyRecords);
		return movieBuyRecords.getId();
	}

	@Override
	public Long saveMovieBuyRecords(MovieBuyRecords records) {
		save(records);
		return records.getId();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<MovieBuyRecords> movieCreditCardPaySuccess(Long userId, String platformOrderNo, String extendData) {
		MovieBuyRecords records = this.getByOrderNo(platformOrderNo);

		DiscountActivityPayBO discountActivityPayBO = JSON.parseObject(extendData, DiscountActivityPayBO.class);

		saveOrUpdateMovieBuyRecords(userId, discountActivityPayBO, records, PayType.信用卡, PayStatus.SUCCESS);

		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(records.getBusinessId());
		transactionDTO.setContent("購買影片");
		transactionDTO.setRecordId(platformOrderNo);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.購買影片支出.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.購買影片收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(records.getPaymentAmountTotal());
		transactionDTO.setIsCreditCard(true);
		transactionDTO.setRealMoney(discountActivityPayBO.getRealMoney());
		transactionDTO.setDiscountMoney(discountActivityPayBO.getDiscountMoney());
		transactionDTO.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		transactionDTO.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());
		transactionDTO.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());
		transactionDTO.setUserPayAfterDiscount(discountActivityPayBO.getUserPayAfterDiscount());
		transactionDTO.setCouponId(discountActivityPayBO.getCouponId());
		transactionDTO.setPtMoneyType(MoneyTypeEnum.購買影片支付PT.getCode());
		transactionDTO.setOrderType(OrderType.Movie.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.movieConsumeNotice(user, records.getOrderNo(), PayType.信用卡.getCode(), records.getPayMoney(), discountActivityPayBO.getPtDiscountMoney());
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return R.data(records);
	}

	@Override
	public MovieBuyRecords getBuyMovieRecord(Long userId, Long movieId, Integer episodeNumber) {
		return lambdaQuery()
			.eq(MovieBuyRecords::getUserId, userId)
			.eq(MovieBuyRecords::getMovieId, movieId)
			.eq(MovieBuyRecords::getEpisodeNumber, episodeNumber)
			.eq(MovieBuyRecords::getStatus, 1)
			.one();
	}
}
