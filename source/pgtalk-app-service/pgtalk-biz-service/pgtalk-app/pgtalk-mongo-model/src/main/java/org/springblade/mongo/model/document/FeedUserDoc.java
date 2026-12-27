package org.springblade.mongo.model.document;
// Generated 2017-6-7 12:07:25 by Hibernate Tools 5.2.1.Final


import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

/**
 * 朋友圈提醒查看用户记录实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@Document(collection = "ImFeedUser")
@ApiModel(value = "FeedUser对象", description = "朋友圈提醒查看用户记录")
public class FeedUserDoc implements Serializable {

	private static final long serialVersionUID = 1L;
	private Long userId;
	private String userName;
	private String userHeadUrl;
	private Long feedId;

}
