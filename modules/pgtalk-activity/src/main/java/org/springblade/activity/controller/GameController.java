package org.springblade.activity.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.model.game.dto.GameResultDTO;
import org.springblade.activity.model.game.dto.GameSignDTO;
import org.springblade.activity.model.game.vo.GamePrizeVO;
import org.springblade.activity.model.vo.GameInfoVO;
import org.springblade.activity.service.IGameActivityService;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 遊戲
 *
 * @author Tyd
 * @date 2022-11-02 14:22
 */
@Slf4j
@Api(tags = "遊戲")
@RestController
@RequestMapping("/game")
public class GameController {

	@Autowired
	private IGameActivityService gameActivityService;

	@ApiOperation("遊戲活動")
	@GetMapping("/activity")
	public Result<GameInfoVO> gameActivity(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(gameActivityService.enableGameActivity(loginUserId));
	}

	@ApiOperation("抽獎")
	@PostMapping("/lottery")
	public Result<GamePrizeVO> lottery(@ApiIgnore @LoginUser Long loginUserId, @RequestBody GameSignDTO gameSignDTO) {
		GameResultDTO gameResultDTO = gameActivityService.checkSignature(loginUserId, gameSignDTO);
		if (Func.isEmpty(gameResultDTO)) {
			return Result.createFail("數據異常");
		}
		return gameActivityService.lottery(loginUserId, gameResultDTO);
	}

	@ApiOperation("校驗遊戲次數")
	@GetMapping("/checkGameCount")
	public Result<Boolean> checkGameCount(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long gameId) {
		return Result.data(gameActivityService.checkGameCount(loginUserId, gameId));
	}
}
