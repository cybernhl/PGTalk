package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.vo.PgpPurchasePresentationVO;

import java.util.List;

public interface PgpPurchasePresentationMapper extends BaseMapper<PgpPurchasePresentation> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param
	 * @return
	 */
	List<PgpPurchasePresentationVO> selectPresentationPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<PgpPurchasePresentation> wrapper);

	/**
	 * 獲取全部活動
	 * @return
	 */
	List<PgpPurchasePresentation> selectPgpPurchasePresentationList();
}
