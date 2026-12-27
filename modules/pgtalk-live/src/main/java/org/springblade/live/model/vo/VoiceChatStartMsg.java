package org.springblade.live.model.vo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.mq.entity.ImMessage;

/**
 * @author Tyd
 * @date 2021/03/19 14:52
 */
@Data
@Accessors(chain = true)
public class VoiceChatStartMsg {

    private ImMessage audioUrl;

    private ImMessage videoUrl;

    private ImMessage description;

    private ImMessage welcome;
}
