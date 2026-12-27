package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.IndexPublicModule;

/**
 * 商家模塊配置
 *
 */
public interface IndexPublicModuleService extends IService<IndexPublicModule> {

	IndexPublicModule getIndexPublicModule(Integer modelType);

}
