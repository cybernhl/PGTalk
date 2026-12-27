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
package org.springblade.im.service;

import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.SchoolStudentMail;
import org.springblade.im.activity.vo.SchoolStudentMailVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.SchoolStudentMailExcelVo;
import org.springblade.im.model.excel.BusinessImportExcelVo;
import org.springblade.im.model.excel.SchoolStudentMailImportExcelVo;

import java.util.List;

/**
 * 校園學生會員郵箱 服务类
 *
 * @author BladeX
 * @since 2022-02-09
 */
public interface ISchoolStudentMailService extends IService<SchoolStudentMail> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param schoolStudentMail
	 * @return
	 */
	IPage<SchoolStudentMailVO> selectSchoolStudentMailPage(IPage<SchoolStudentMailVO> page, SchoolStudentMailVO schoolStudentMail);

    /**
     * 导出
     *
     * @param schoolStudentMail
     * @return
     */
    List<SchoolStudentMailExcelVo> exportSchoolStudentMail(SchoolStudentMail schoolStudentMail);

	/**
	 * 導入
	 * @param excelVos
	 * @return
	 */
	R importSchoolStudentMail(List<SchoolStudentMailImportExcelVo> excelVos);
}
