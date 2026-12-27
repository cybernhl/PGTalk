package org.springblade.im.activity.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.PgpPresentationRecord;

/**
 * 購點贈送记录数据传输对象实体类
 *
 * @author BladeX
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PgpPresentationRecordDTO extends PgpPresentationRecord {
	private static final long serialVersionUID = 1L;
}
