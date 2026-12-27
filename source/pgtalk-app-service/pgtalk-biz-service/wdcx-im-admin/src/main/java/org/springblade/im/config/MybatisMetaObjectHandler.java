package org.springblade.im.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.DateUtil;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author Tyd
 * @date 2021/03/26 11:27
 */
public class MybatisMetaObjectHandler implements MetaObjectHandler {

	@Override
	public void insertFill(MetaObject metaObject) {
		this.strictInsertFill(metaObject, "operator", String.class, AuthUtil.getUserName());
		this.strictInsertFill(metaObject, "createTime", Date.class, DateUtil.now());
		this.strictInsertFill(metaObject, "updateTime", Date.class, DateUtil.now());
		this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
		this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
	}

	@Override
	public void updateFill(MetaObject metaObject) {
		this.strictUpdateFill(metaObject, "operator", String.class, AuthUtil.getUserName());
		this.strictUpdateFill(metaObject, "updateTime", Date.class, DateUtil.now());
		this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
	}
}
