package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.operation.entity.FeedbackRecord;
import org.springblade.common.utils.Result;

/**
 * <p>
 * 问题反馈记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface FeedbackRecordService extends IService<FeedbackRecord> {

    /**
     * app保存反饋
     *
     * @param feedback
     * @return
     */
    Result saveAppFeedback(FeedbackRecord feedback);

    /**
     * h5保存反饋
     * @param feedback
     * @return
     */
    Result saveH5Feedback(FeedbackRecord feedback);
}
