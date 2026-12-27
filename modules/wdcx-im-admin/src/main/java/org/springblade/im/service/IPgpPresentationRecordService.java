package org.springblade.im.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.dto.PgpPresentationRecordDTO;
import org.springblade.im.activity.entity.PgpPresentationRecord;
import org.springblade.im.activity.vo.PgpPresentationRecordVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 購點贈送活動記錄 服務類
 */
public interface IPgpPresentationRecordService extends IService<PgpPresentationRecord> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param pgpPresentationRecord
	 * @return
	 */
	IPage<PgpPresentationRecordVO> selectPgpPresentationRecorPage(IPage<PgpPresentationRecordVO> page, PgpPresentationRecordVO pgpPresentationRecord);

}
