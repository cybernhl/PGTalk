package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.FavoriteMapper;
import org.springblade.im.user.dto.FavoriteDTO;
import org.springblade.im.user.entity.Favorite;
import org.springblade.user.service.FavoriteService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

	private Favorite getFavorite(long userId, int category, String content, long fromId) {
		return this.lambdaQuery().eq(Favorite::getUserId, userId).eq(Favorite::getCategory, category).eq(Favorite::getFromId, fromId).eq(Favorite::getContent, content).one();
	}

	@Override
	public Result addFavorite(long userId, FavoriteDTO favoriteDTO) {
		Favorite dbFavorite = getFavorite(userId, favoriteDTO.getCategory(), favoriteDTO.getContent(), favoriteDTO.getFromId());
		if (dbFavorite != null && dbFavorite.getId() > 0) {
			return Result.createSimpleSuccess(TipConstant.FAVORITE_SUCCESS);
		}
		favoriteDTO.setCreateTime(System.currentTimeMillis());
		save(favoriteDTO);
		return Result.createSimpleSuccess(TipConstant.FAVORITE_SUCCESS);
	}

	@Override
	public Result<PgPage<Favorite>> getFavorite(long userId, int pageNo) {
		IPage<Favorite> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page(pageNo, 10);
		QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.eq(Favorite::getUserId, userId)
			.orderByDesc(Favorite::getCreateTime);
		return Result.createSuccessData(PgPage.of(this.page(page, queryWrapper)));
	}

	@Override
	public Result delFavorite(long favoriteId) {
		boolean remove = this.removeById(favoriteId);
		if (remove) {
			return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
		}
		return Result.createFail(TipConstant.DEL_ERROR);
	}
}
