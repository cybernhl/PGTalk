package org.springblade.third.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.utils.ApiResult;
import org.springblade.third.common.sign.annotation.ThirdSign;
import org.springblade.third.model.dto.CommonRequestDTO;
import org.springblade.third.model.dto.ThirdAuthDTO;
import org.springblade.third.service.ThirdAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/**
 * 第三方活动相关
 *
 * @author Tyd
 * @date 2020/6/9 10:19
 */
@Api(tags = "第三方授權相關")
@Controller
@RequestMapping("/authApi")
@CrossOrigin(origins ="*")
public class ThirdAuthApiController {

    @Autowired
    private ThirdAuthService thirdAuthService;

    @ThirdSign
    @ApiOperation("授权接口")
    @PostMapping("/getAccessToken")
    @ResponseBody
    public ApiResult getAccessToken(@RequestBody CommonRequestDTO commonRequestDto) {
        ThirdAuthDTO thirdAuthDTO = JSONObject.parseObject(commonRequestDto.getInput_Data(), ThirdAuthDTO.class);
        return thirdAuthService.getAccessToken(thirdAuthDTO);
    }

    @ThirdSign
    @ApiOperation("檢查access_toke有效性接口")
    @PostMapping("/checkToken")
    @ResponseBody
    public ApiResult checkAccessToken(@RequestBody CommonRequestDTO commonRequestDto) {
        ThirdAuthDTO thirdAuthDTO = JSONObject.parseObject(commonRequestDto.getInput_Data(), ThirdAuthDTO.class);
        return thirdAuthService.checkAccessToken(thirdAuthDTO);
    }

    @ThirdSign
    @ApiOperation("刷新Access_Token的有效時間接口")
    @PostMapping("/refreshAccessToken")
    @ResponseBody
    public ApiResult refreshAccessToken(@RequestBody CommonRequestDTO commonRequestDto) {
        ThirdAuthDTO thirdAuthDTO = JSONObject.parseObject(commonRequestDto.getInput_Data(), ThirdAuthDTO.class);
        return thirdAuthService.refreshAccessToken(thirdAuthDTO);
    }

    @ThirdSign
    @ApiOperation("獲取用戶信息接口")
    @PostMapping("/getUserInfo")
    @ResponseBody
    public ApiResult getUserInfo(@RequestBody CommonRequestDTO commonRequestDto) {
        ThirdAuthDTO thirdAuthDTO = JSONObject.parseObject(commonRequestDto.getInput_Data(), ThirdAuthDTO.class);
        return thirdAuthService.getUserInfo(thirdAuthDTO);
    }

    @ThirdSign
    @ApiOperation("通过token獲取用戶信息接口")
    @PostMapping("/getUserInfoByToken")
    @ResponseBody
    public ApiResult getUserInfoByToken(@RequestBody CommonRequestDTO commonRequestDto) {
        ThirdAuthDTO thirdAuthDTO = JSONObject.parseObject(commonRequestDto.getInput_Data(), ThirdAuthDTO.class);
        return thirdAuthService.getUserInfoByToken(thirdAuthDTO);
    }
}
