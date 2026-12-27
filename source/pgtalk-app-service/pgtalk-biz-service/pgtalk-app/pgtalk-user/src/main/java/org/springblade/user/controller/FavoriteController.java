package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.dto.FavoriteDTO;
import org.springblade.im.user.entity.Favorite;
import org.springblade.im.user.entity.ImUser;
import org.springblade.user.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Objects;

@Api(tags = "收藏")
@RestController
@RequestMapping(value = "/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     *
     * @param loginUserId
     * @param favoriteDTO
     * @return
     */
    @Login
    @PostMapping("/addFavorite")
    @ResponseBody
    @ApiOperation("添加收藏")
    public Result addFavorite(@ApiIgnore @LoginUser Long loginUserId, @RequestBody FavoriteDTO favoriteDTO) {
		if (favoriteDTO.getCategory() <= 0 || favoriteDTO.getFromId() <= 0) {
			return Result.createFail(TipConstant.PARAMS_INCORRECT);
		}
        return favoriteService.addFavorite(loginUserId, favoriteDTO);
    }

    @Login
    @RequestMapping("/getFavorite")
    @ResponseBody
    @ApiOperation("获取收藏")
    public Result<PgPage<Favorite>> getFavorite(@ApiIgnore @LoginUser Long loginUserId,
												@RequestParam(defaultValue = "1") int pageNo) {
        return favoriteService.getFavorite(loginUserId, pageNo);
    }

    @Login
    @RequestMapping("/delFavorite")
    @ResponseBody
    @ApiOperation("删除收藏")
    public Result delFavorite(@RequestParam(defaultValue = "0") long favoriteId) {
        return favoriteService.delFavorite(favoriteId);
    }
}
