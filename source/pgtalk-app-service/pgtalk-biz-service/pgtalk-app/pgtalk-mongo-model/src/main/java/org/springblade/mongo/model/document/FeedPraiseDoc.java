package org.springblade.mongo.model.document;
// Generated 2017-6-7 12:07:25 by Hibernate Tools 5.2.1.Final

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

/**
 * 朋友圈点赞
 *
 * @author Tyd
 * @date 2020-07-16 14:20
 */
@Data
@Document("ImFeedPraise")
@ApiModel(value = "FeedPraise对象", description = "朋友圈点赞")
public class FeedPraiseDoc implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	private Long id;
	private Long feedId;
	private Long userId;
	private String userName;
	private String userHeadUrl;
	private Long createTime;

}
