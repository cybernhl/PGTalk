package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.PopularizeRecords;

import java.util.List;

public interface PopularizeRecordsService extends IService<PopularizeRecords> {

	PopularizeRecords getRecords(Long popularizeUserId, Long userId);

	Boolean createRecords(Long popularizeUserId, Long userId);

    List<Long> getPopularizeUserList(Long popularizeUserId);

	int getTotalRecordsCount();

	int getMonthRecordsCount(long userId);
}
