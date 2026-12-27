package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.dto.ActivityDTO;
import org.springblade.im.activity.dto.PgpPurchasePresentationDTO;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.vo.ActivityVO;
import org.springblade.im.activity.vo.PgpPurchasePresentationVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 購買PGP滿贈活動 實現類
 */
public interface IPgpPurchasePresentationService extends IService<PgpPurchasePresentation> {

	/**
	 * 详情
	 * @param presentation
	 * @return
	 */
	R<PgpPurchasePresentationVO> detail(PgpPurchasePresentation presentation);

	/**保存或修改提交
	 * @param activity
	 * @return
	 */
	R submit(PgpPurchasePresentationDTO activity);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param presentationActivity
	 * @return
	 */
	IPage<PgpPurchasePresentationVO> selectPresentationPage(IPage<PgpPurchasePresentationVO> page, PgpPurchasePresentationDTO presentationActivity);

}
