package org.springblade.im.connnection.notice;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 *
 * </p>
 *
 * @author azx
 * @since 2021-01-07
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class AnnouncementMessage {

    private Long id;

    private String msgId;

    private Long announcementId;

    private Boolean isDelete;

    private String content;

    private Long sendTime;

    private Long fromId;

    private String fromName;

    private String imageIconUrl;

    private Integer fromType;

    private Integer announcementType;

}
