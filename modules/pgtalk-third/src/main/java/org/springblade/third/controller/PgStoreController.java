package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.utils.Result;
import org.springblade.third.model.vo.PgStoreProductCategoryVO;
import org.springblade.third.model.vo.PgStoreProductVO;
import org.springblade.third.service.PgStoreApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * PG商城
 *
 * @author Tyd
 * @date 2022/04/11 10:21
 */
@Api(tags = "PG商城")
@RestController
@RequestMapping("/pgStore")
public class PgStoreController {

	@Autowired
	private PgStoreApiService pgStoreApiService;

	@ApiOperation("商品分類")
	@GetMapping("getProductCategory")
	@ResponseBody
	public Result<List<PgStoreProductCategoryVO>> getProductCategory() {
		return Result.data(pgStoreApiService.getProductCategory());
	}

	@ApiOperation("商品")
	@GetMapping("getProductList")
	@ResponseBody
	public Result<List<PgStoreProductVO>> getProductList(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "3478") Integer catId) {
		return Result.data(pgStoreApiService.getProductList(page, limit, catId));
	}

}
