package org.springblade.third.service;

import org.springblade.third.model.vo.PgStoreProductCategoryVO;
import org.springblade.third.model.vo.PgStoreProductVO;

import java.util.List;

public interface PgStoreApiService {

	/**
	 * 獲取商城分類
	 * @return
	 */
	List<PgStoreProductCategoryVO> getProductCategory();

	/**
	 * 獲取商城商品
	 * @return
	 */
	List<PgStoreProductVO> getProductList(Integer page, Integer limit, Integer catId);
}
