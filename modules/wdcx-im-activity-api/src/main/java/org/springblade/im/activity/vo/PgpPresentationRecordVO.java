package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.PgpPresentationRecord;

/**
 * 購點贈送活动記錄视图实体类
 *
 * @author BladeX
 * @since 2021-09-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "PgpPresentationRecord对象", description = "Pgp活动")
public class PgpPresentationRecordVO extends PgpPresentationRecord {

	private static final long serialVersionUID = 1L;

}
