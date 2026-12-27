package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.Document;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-15
 */
public interface DocumentService extends IService<Document> {

    Document registerDoc(String key);
}
