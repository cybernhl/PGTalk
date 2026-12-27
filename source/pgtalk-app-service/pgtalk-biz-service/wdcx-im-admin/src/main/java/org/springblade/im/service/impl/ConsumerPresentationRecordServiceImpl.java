package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.activity.entity.ConsumerPresentationRecord;
import org.springblade.im.activity.vo.ConsumerPresentationRecordVO;
import org.springblade.im.mapper.ConsumerPresentationRecordMapper;
import org.springblade.im.service.IConsumerPresentationRecordService;
import org.springframework.stereotype.Service;

@Service
public class ConsumerPresentationRecordServiceImpl extends ServiceImpl<ConsumerPresentationRecordMapper, ConsumerPresentationRecord> implements IConsumerPresentationRecordService {
	/**
	 * 自定義分頁
	 *
	 * @param page
	 * @param consumerPresentationRecordVO
	 */
	@Override
	public IPage<ConsumerPresentationRecordVO> selectConsumerPresentationRecordPage(IPage<ConsumerPresentationRecordVO> page, ConsumerPresentationRecordVO consumerPresentationRecordVO) {
		return page.setRecords(baseMapper.selectConsumerPresentationRecordPage(page,consumerPresentationRecordVO));
	}
}
