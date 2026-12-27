package org.springblade.mongo.model.document;
// Generated 2017-6-7 12:07:25 by Hibernate Tools 5.2.1.Final

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

/**
 * 朋友圈评论
 *
 * @author Tyd
 * @date 2020-07-16 14:18
 */
@Data
@Document("ImFeedComment")
@ApiModel(value = "FeedComment对象", description = "朋友圈评论")
public class FeedCommentDoc implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private Long id;
	private Long feedId;
	private Long userId;
	private String userName;
	private String userHeadUrl;
	private Long replyUserId;
	private String replyUserName;
	private String replyUserHeadUrl;
	private String commentText;
	private Long createTime;

}
