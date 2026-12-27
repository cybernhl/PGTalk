package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang.StringUtils;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.FeedbackRecordMapper;
import org.springblade.im.operation.entity.FeedbackRecord;
import org.springblade.operation.service.FeedbackRecordService;
import org.springblade.common.utils.Result;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 * 问题反馈记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class FeedbackRecordServiceImpl extends ServiceImpl<FeedbackRecordMapper, FeedbackRecord> implements FeedbackRecordService {

    /**
     * 原生提交反馈
     *
     * @author Tyd
     * @date 2020/4/10 10:45
     */
    @Override
    public Result saveAppFeedback(FeedbackRecord feedback) {

        if (StringUtils.isBlank(feedback.getModel())) {
            return Result.createFail(TipConstant.MOBILE_MODEL_EMPTY);
        }

        if (StringUtils.isBlank(feedback.getVersion())) {
            return Result.createFail(TipConstant.MOBILE_OS_EMPTY);
        }

        if (Objects.isNull(feedback.getType())) {
            return Result.createFail(TipConstant.QUESTION_TYPE_EMPTY);
        }

        if (StringUtils.isBlank(feedback.getDescription())) {
            return Result.createFail(TipConstant.QUESTION_DESC_EMPTY);
        }

        if (StringUtils.isBlank(feedback.getImage())) {

            String[] images = StringUtils.split(feedback.getImage(), ",");

            if (images.length > 3) {
                return Result.createFail(TipConstant.QUESTION_IMAGE_UPLOAD_LIMIT);
            }
        }
        feedback.setSource(0);
		feedback.setCreateTime(DateUtils.now());
		feedback.setUpdateTime(DateUtils.now());
        this.save(feedback);
        return Result.createSimpleSuccess(TipConstant.FEEDBACK_SUCCESS);
    }

    /**
     * H5提交反馈
     *
     * @author Tyd
     * @date 2020/4/10 10:45
     */
    @Override
    public Result saveH5Feedback(FeedbackRecord feedback) {

        if (StringUtils.isBlank(feedback.getPhone()) && StringUtils.isBlank(feedback.getEmail())) {
            return Result.createFail("請填寫妳的聯系信息");
        }

        if (StringUtils.isBlank(feedback.getName())) {
            return Result.createFail("請輸入妳的名字");
        }

        if (StringUtils.isBlank(feedback.getModel())) {
            return Result.createFail("請填寫手機型號");
        }

        if (StringUtils.isBlank(feedback.getVersion())) {
            return Result.createFail("請填寫手機系統版本");
        }

        if (Objects.isNull(feedback.getType())) {
            return Result.createFail("請選擇問題類型");
        }

        if (StringUtils.isBlank(feedback.getDescription())) {
            return Result.createFail("請填寫問題描述");
        }

        if (StringUtils.isBlank(feedback.getImage())) {

            String[] images = StringUtils.split(feedback.getImage(), ",");

            if (images.length > 3) {
                return Result.createFail("最多只能上傳3張圖片");
            }
        }
        feedback.setSource(1);
		feedback.setCreateTime(DateUtils.now());
		feedback.setUpdateTime(DateUtils.now());
        this.save(feedback);


        return Result.createSimpleSuccess("提交成功感謝您的反饋");
    }
}
