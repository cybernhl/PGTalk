package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.operation.entity.SysConfig;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    String getParam(@Param("paramKey") String paramKey);
}
