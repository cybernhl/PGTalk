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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.SchoolStudentMailDTO;
import org.springblade.im.activity.entity.SchoolStudentMail;
import org.springblade.im.activity.vo.SchoolStudentMailVO;
import org.springblade.im.mapper.SchoolStudentMailMapper;
import org.springblade.im.model.excel.SchoolStudentMailImportExcelVo;
import org.springblade.im.service.ISchoolStudentMailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.SchoolStudentMailExcelVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 校園學生會員郵箱 服务实现类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Service
public class SchoolStudentMailServiceImpl extends ServiceImpl<SchoolStudentMailMapper, SchoolStudentMail> implements ISchoolStudentMailService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Override
	public IPage<SchoolStudentMailVO> selectSchoolStudentMailPage(IPage<SchoolStudentMailVO> page, SchoolStudentMailVO schoolStudentMail) {
		return page.setRecords(baseMapper.selectSchoolStudentMailPage(page, schoolStudentMail));
	}

    @Override
    public List<SchoolStudentMailExcelVo> exportSchoolStudentMail(SchoolStudentMail schoolStudentMail) {
        return baseMapper.exportSchoolStudentMail(Condition.getQueryWrapper(schoolStudentMail));
    }

	/**
	 * 導入
	 *
	 * @param excelVos
	 * @return
	 */
	@RedisLock(value = "ImportStudentMail", leaseTime = 10 * 60)
	@Transactional(rollbackFor = Exception.class)
	@Override
	public R importSchoolStudentMail(List<SchoolStudentMailImportExcelVo> excelVos) {
		if (excelVos.size() == 0) {
			return R.fail("文檔為空");
		}
		SchoolStudentMailDTO studentMailDTO = null;
		String excelKey = "studentMailExcelId";
		Long excelId = Func.toLong(bladeStringRedis.get(excelKey), 0L);
		for (SchoolStudentMailImportExcelVo excelVo : excelVos) {
			studentMailDTO = BeanUtil.copy(excelVo, SchoolStudentMailDTO.class);
			studentMailDTO.setActivityId(excelVo.getActivityId());
			studentMailDTO.setName(excelVo.getName());
			studentMailDTO.setStudentId(excelVo.getStudentId());
			studentMailDTO.setMail(excelVo.getMail());
			save(studentMailDTO);
			excelId++;
		}
		int size = excelVos.size();
		if (size > 0) {
			if (bladeStringRedis.exists(excelKey)) {
				bladeStringRedis.incrBy(excelKey, size);
			} else {
				bladeStringRedis.incrBy(excelKey, excelId + size);
			}
		}
		return R.status(true);
	}
}
