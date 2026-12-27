package org.springblade.im.operation.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.operation.entity.IndexPublicModule;

/**
 * 首頁模塊配置视图实体类
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "IndexPublicModule对象", description = "首頁公共模塊配置")
public class IndexPublicModuleVO extends IndexPublicModule {
	private static final long serialVersionUID = 1L;
}
