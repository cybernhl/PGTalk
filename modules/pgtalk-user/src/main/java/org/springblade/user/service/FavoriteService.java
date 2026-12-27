package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.user.dto.FavoriteDTO;
import org.springblade.im.user.entity.Favorite;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface FavoriteService extends IService<Favorite> {

    /**
     * 添加收藏
     * @param userId
     * @param favoriteDTO
     * @return
     */
    Result addFavorite(long userId, FavoriteDTO favoriteDTO);

    /**
     * 收藏记录
     * @param userId
     * @param pageNo
     * @return
     */
    Result<PgPage<Favorite>> getFavorite(long userId, int pageNo);

    /**
     * 删除收藏
     * @param favoriteId
     * @return
     */
    Result delFavorite(long favoriteId);
}
