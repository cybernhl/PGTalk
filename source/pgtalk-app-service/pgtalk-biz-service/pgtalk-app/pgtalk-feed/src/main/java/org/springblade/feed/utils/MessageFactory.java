package org.springblade.feed.utils;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.entity.FeedComment;
import org.springblade.im.feed.entity.FeedPraise;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageFactory {

	/**
	 * 给好友推送@消息
	 * @param feed
	 * @param destId
	 * @param user
	 * @return
	 */
    public ImMessage remindFeedNotice(Feed feed, long destId, ImUser user) {
		Kv content = Kv.create()
			.set("feedId", feed.getId())
			.set("feedmsg", feed.getFeedText())
			.set("imgs", Func.toStr(feed.getFeedImgs(), ""))
			.set("feedVideo", Func.toStr(feed.getFeedVideo(), ""))
			.set("msg", "");
		ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(feed.getUserId());
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_CALL_ICE);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

	/**
	 * 評論 或 回復通知
	 * @param dbFeed
	 * @param feedComment
	 * @param destId
	 * @param user
	 * @param commentType  1評論  2回復
	 * @return
	 */
    public ImMessage referFeedCommentNotice(Feed dbFeed, FeedComment feedComment, long destId, ImUser user, int commentType) {
		Kv content = Kv.create()
			.set("feedId", feedComment.getFeedId())
			.set("feedmsg", dbFeed.getFeedText())
			.set("imgs", Func.toStr(dbFeed.getFeedImgs(), ""))
			.set("feedVideo", Func.toStr(dbFeed.getFeedVideo(), ""))
			.set("commentType", commentType)
			.set("commentId", feedComment.getId())
			.set("msg", feedComment.getCommentText());
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(feedComment.getUserId());
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_REFER_FEED);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

	/**
	 * 點贊通知
	 * @param feedPraise
	 * @param feed
	 * @param destId
	 * @param user
	 * @return
	 */
    public ImMessage referFeedPraiseNotice(FeedPraise feedPraise, Feed feed, long destId, ImUser user) {
		Kv content = Kv.create()
			.set("feedId", feed.getId())
			.set("feedmsg", feed.getFeedText())
			.set("imgs", Func.toStr(feed.getFeedImgs(), ""))
			.set("feedVideo", Func.toStr(feed.getFeedVideo(), ""));
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(feedPraise.getUserId());
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(Func.toJson(content));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_REFER_PRAISE);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

	/**
	 * 新貼文通知
	 * @param feed
	 * @param destId
	 * @param user
	 * @param userIdList
	 * @return
	 */
	public ImMessage newFeedNotice(Feed feed, Long destId, ImUser user, List<Long> userIdList) {
		Kv content = Kv.create()
			.set("feedId", feed.getId())
			.set("feedmsg", feed.getFeedText())
			.set("imgs", Func.toStr(feed.getFeedImgs(), ""))
			.set("feedVideo", Func.toStr(feed.getFeedVideo(), ""))
			.set("msg", feed.getFeedText());
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(feed.getUserId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_NEW_FEED);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		msg.setExtra(JSONObject.toJSONString(userIdList));
		return msg;
	}


	public ImMessage deleteFeedNotice(ImUser user, Long destId, Long feedId, List<Long> userIdList) {
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(destId);
		msg.setContent(feedId.toString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_DELETE_FEED_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		msg.setExtra(JSONObject.toJSONString(userIdList));
		return msg;
	}


	public ImMessage deleteCommentNotice(ImUser user, Long destId, Long commentId) {
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(destId);
		msg.setContent(commentId.toString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_DELETE_COMMENT_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

}
