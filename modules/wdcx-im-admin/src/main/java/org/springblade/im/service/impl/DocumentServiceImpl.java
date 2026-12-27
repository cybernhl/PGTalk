/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.DocumentExcelVo;
import org.springblade.im.mapper.DocumentMapper;
import org.springblade.im.operation.entity.Document;
import org.springblade.im.operation.vo.DocumentVO;
import org.springblade.im.service.IDocumentService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 *  服务实现类
 *
 * @author BladeX
 * @since 2022-11-11
 */
@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements IDocumentService {

	@Override
	public IPage<DocumentVO> selectDocumentPage(IPage<DocumentVO> page, DocumentVO document) {
		return page.setRecords(baseMapper.selectDocumentPage(page, document));
	}

    @Override
    public List<DocumentExcelVo> exportDocument(Document document) {
        return baseMapper.exportDocument(Condition.getQueryWrapper(document));
    }
}
