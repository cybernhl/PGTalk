package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.user.entity.UserLocationLog;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface UserLocationLogMapper extends BaseMapper<UserLocationLog> {

    List<Map<String, Object>> selectUserLocationList(@Param("page") IPage page,@Param("userId") Long userId, @Param(Constants.WRAPPER) Wrapper<UserLocationLog> wrapper);

}
