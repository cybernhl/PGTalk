package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.config.PgStoreConfig;
import org.springblade.third.model.vo.PgStoreProductCategoryVO;
import org.springblade.third.model.vo.PgStoreProductVO;
import org.springblade.third.service.PgStoreApiService;
import org.springblade.third.utils.ApiUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* PG商城
*
* @author Tyd
* @date 2022/04/08 17:51
*/
@Slf4j
@Service
public class PgStoreApiServiceImpl implements PgStoreApiService {

	@Autowired
	private PgStoreConfig pgStoreConfig;

	@Override
	public List<PgStoreProductCategoryVO> getProductCategory() {
		String action = pgStoreConfig.getRequestUrl().concat("/wc-api/pgstore-get-product-cats");
		Map<String, String> params = encryptData(Kv.create());
		JsonNode jsonNode = HttpRequest.post(action)
			.bodyString(Func.toJson(params))
			.disableSslValidation()
			.execute()
			.onFailed(((request, e) -> {
				log.error("PG商城獲取分類異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asJsonNode);
		if (Func.isEmpty(jsonNode)) {
			return new ArrayList<>();
		}
		log.debug("PG商城獲取商品分類==={}", jsonNode.toPrettyString());
		boolean success = jsonNode.get("success").asBoolean();
		if (!success) {
			log.error("PG商城獲取分類異常===={}", jsonNode.get("data").get("msg").asText());
			return new ArrayList<>();
		}
		String data = jsonNode.get("data").toString();
		Map<String, Object> map = JSON.parseObject(data, Map.class);
		String defaultProductCategory = Func.toStr(ParamCache.getValue(SysConfigEnum.PG商城默認商品分類.getCode()), "4285,4339,18,3478");
		List<String> category = Func.toStrList(defaultProductCategory);
		Map<String, PgStoreProductCategoryVO> categoryMap = map.values().stream()
			.map(entry -> JSON.parseObject(entry.toString(), PgStoreProductCategoryVO.class))
			.collect(Collectors.toMap(PgStoreProductCategoryVO::getId, entry -> entry));
		return category.stream().map(categoryMap::get).collect(Collectors.toList());
	}

	@Override
	public List<PgStoreProductVO> getProductList(Integer page, Integer limit, Integer catId) {
		String action = pgStoreConfig.getRequestUrl().concat("/wc-api/pgstore-get-products");
		Kv kv = Kv.create().set("limit", limit).set("page", page).set("cat_id", catId);
		Map<String, String> params = encryptData(kv);
		JsonNode jsonNode = HttpRequest.post(action)
			.bodyString(Func.toJson(params))
			.disableSslValidation()
			.execute()
			.onFailed(((request, e) -> {
				log.error("PG商城獲取商品異常：{}", e.getMessage(), e);
			}))
			.onSuccess(ResponseSpec::asJsonNode);
		if (Func.isEmpty(jsonNode)) {
			return new ArrayList<>();
		}
		log.debug("PG商城獲取商品==={}", jsonNode.toPrettyString());
		boolean success = jsonNode.get("success").asBoolean();
		if (!success) {
			log.error("PG商城獲取商品異常===={}", jsonNode.get("data").get("msg").asText());
			return new ArrayList<>();
		}
		String data = jsonNode.get("data").toString();
		return JSON.parseArray(data, PgStoreProductVO.class);
	}

	private Map<String, String> encryptData(Kv kv) {
		String inputData = ApiUtils.encodeData(pgStoreConfig.getDataKey(), Func.toJson(kv), true);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", URLEncoder.encode(inputData));
		Map<String, String> result = ApiUtils.generateData(pgStoreConfig.getAppId(), pgStoreConfig.getSecretKey(), params);
		result.put("Input_Data", inputData);
		return result;
	}

	private String decryptData(String data) {
		return ApiUtils.decodeData(pgStoreConfig.getDataKey(), data, true);
	}
}
