package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.DocumentMapper;
import org.springblade.im.operation.entity.Document;
import org.springblade.operation.service.DocumentService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-15
 */
@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {

    @Override
    public Document registerDoc(String key) {
        return this.query().select("title", "content").eq("_key", key).one();
    }
}
