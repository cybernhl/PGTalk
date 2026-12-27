package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.ComplaintRecord;
import org.springblade.common.utils.Result;

/**
 * <p>
 * 投诉记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface ComplaintRecordService extends IService<ComplaintRecord> {

    /**
     * 获取投诉类型
     *
     * @return
     */
    Result getComplaintType();

    /**
     * 提交投诉
     *
     * @param complaint
     * @return
     */
    Result saveComplaintRecord(ComplaintRecord complaint);

}
