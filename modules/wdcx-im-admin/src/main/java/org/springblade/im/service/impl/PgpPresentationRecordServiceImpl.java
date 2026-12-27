package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.PgpPresentationRecord;
import org.springblade.im.activity.vo.PgpPresentationRecordVO;
import org.springblade.im.mapper.PgpPresentationRecordMapper;
import org.springblade.im.service.IPgpPresentationRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 購點贈送活動記錄 服務實現類
 */
@Service
public class PgpPresentationRecordServiceImpl extends ServiceImpl<PgpPresentationRecordMapper, PgpPresentationRecord> implements IPgpPresentationRecordService {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param pgpPresentationRecord
	 * @return
	 */
	@Override
	public IPage<PgpPresentationRecordVO> selectPgpPresentationRecorPage(IPage<PgpPresentationRecordVO> page, PgpPresentationRecordVO pgpPresentationRecord) {
		return page.setRecords(baseMapper.selectPgpPresentationRecordPage(page, pgpPresentationRecord));
	}

}
