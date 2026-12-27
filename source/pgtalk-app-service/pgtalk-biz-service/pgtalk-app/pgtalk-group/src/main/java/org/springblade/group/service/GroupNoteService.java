package org.springblade.group.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.im.group.entity.GroupNote;
import org.springblade.im.user.entity.ImUser;

import java.io.IOException;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface GroupNoteService extends IService<GroupNote> {

    // 发布群公告
    Boolean createNote(String title, String content, ImUser user, Long groupId) throws IOException;

    boolean deleteGroupNote(long noteId);

    PgPage<Map<String, Object>> getNoteList(long userId, long groupId, int pageNo);

    int updateGroupNote(ImUser user, long noteId, String content, String title);
}
