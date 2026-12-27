package org.springblade.im.operation.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.operation.entity.IndexPublicModule;

/**
 * 首頁公共模塊配置实体傳輸類
 *
 * @author BladeX
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndexPublicModuleDTO extends IndexPublicModule {
	private static final long serialVersionUID = 1L;
}
