package org.springblade.im.feed.vo;

import lombok.Data;
import org.springblade.im.feed.entity.Feed;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/03/24 11:15
 */
@Data
public class FeedDetailVO extends Feed implements Serializable {

    /**
     * 是否追踪：0： 否， 1： 已追踪 2: 自己的life或者好友
     */
    private int subscribeStatus;

    private Long feedId;

	private List<FeedPraiseVO> imFeedPraises = new ArrayList<>(0);

	private List<FeedCommentVO> imFeedComments = new ArrayList<>(0);

	private Integer praiseTotal;

	//0 點贊 1 未點贊
	private Integer isPraise;

	private Integer commentTotal;

	private String officialStarIcon;

}
