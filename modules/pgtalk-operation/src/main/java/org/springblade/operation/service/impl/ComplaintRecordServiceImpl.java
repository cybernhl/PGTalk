package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.ComplaintRecordMapper;
import org.springblade.im.operation.entity.ComplaintRecord;
import org.springblade.operation.service.ComplaintRecordService;
import org.springblade.common.utils.Result;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 投诉记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class ComplaintRecordServiceImpl extends ServiceImpl<ComplaintRecordMapper, ComplaintRecord> implements ComplaintRecordService {

    /**
     * 提交投诉记录
     *
     * @author Tyd
     * @date 2020/4/10 10:45
     */
    @Override
    public Result saveComplaintRecord(ComplaintRecord complaint) {

        if (Objects.isNull(complaint.getType())) {
            return Result.createFail(TipConstant.COMPLAINT_TYPE_EMPTY);
        }

        if (StringUtils.isBlank(complaint.getDescription())) {
            return Result.createFail(TipConstant.COMPLAINT_DESC_EMPTY);
        }

        if (StringUtils.isBlank(complaint.getImage())) {

            String[] images = StringUtils.split(complaint.getImage(), ",");

            if (images.length > 3) {
                return Result.createFail(TipConstant.ONLY_UPLOAD_UP_TO_3_PICTURES);
            }
        }
        complaint.setCreateTime(DateUtil.now());
		complaint.setUpdateTime(DateUtils.now());
		complaint.setStatus(0);
        this.save(complaint);

        return Result.createSimpleSuccess(TipConstant.COMPLAIN_SUCCESS);
    }

    @Override
    public Result getComplaintType() {
        Map<String, Object> hashMap = Maps.newHashMap();
        hashMap.put("complaintTypeList", baseMapper.getComplaintType());
        return Result.createSuccessData(hashMap);
    }
}
