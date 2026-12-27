package org.springblade.finance.service;

import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;

import java.util.Map;

public interface DiscountActivityService {

    Result getDiscountActivityMain();

    Result<PgPage<Map<String,Object>>> getDiscountActivityBusinessList(String name, Integer pageNo);
}
