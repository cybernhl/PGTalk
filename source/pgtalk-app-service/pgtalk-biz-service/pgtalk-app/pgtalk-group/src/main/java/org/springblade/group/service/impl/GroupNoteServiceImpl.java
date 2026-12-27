package org.springblade.group.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.group.entity.GroupNote;
import org.springblade.im.mapper.GroupNoteMapper;
import org.springblade.im.user.entity.ImUser;
import org.springblade.group.service.GroupNoteService;
import org.springblade.group.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class GroupNoteServiceImpl extends ServiceImpl<GroupNoteMapper, GroupNote> implements GroupNoteService {

    @Autowired
    private GroupService groupService;

    @Override
    public Boolean createNote(String title, String content, ImUser user, Long groupId) {

        if (user.getId() == null || groupId == null) {
            return false;
        }
        GroupNote note = new GroupNote();
        note.setContent(content == null ? "" : content);
        note.setGroupId(groupId);
        note.setTitle(title == null ? "" : title);
        note.setUserId(user.getId());
        save(note);
        groupService.sendNoticeToMembers(user, groupId, JSONObject.toJSONString(note), IMConstants.MSG_TYPE_CALL_OFFER);
        return true;
    }

    /**
     * 获取群公告列表
     *
     * @param userId
     * @return
     */
    @Override
    public PgPage<Map<String, Object>> getNoteList(long userId, long groupId, int pageNo) {
        IPage<Map<String, Object>> mapPage = new Page<>(pageNo, 20);
        return PgPage.of(mapPage.setRecords(baseMapper.selectGroupNoteList(mapPage,groupId, userId)));
    }

    @Override
    public int updateGroupNote(ImUser user, long noteId, String content, String title) {
        int row = 0;
        GroupNote note = getById(noteId);
        if (note == null) {
            return row;
        }
        if (title == null) {
            title = note.getTitle();
        } else {
            note.setTitle(title);
        }
        if (content == null) {
            content = note.getContent();
        } else {
            note.setContent(content);
        }
        note.setUpdateTime(LocalDateTime.now());
        row = baseMapper.update(new GroupNote().setContent(content).setTitle(title), new QueryWrapper<>(new GroupNote().setId(noteId)));
        if (row > 0) {
            groupService.sendNoticeToMembers(user, note.getGroupId(), JSONObject.toJSONString(note), IMConstants.MSG_TYPE_CALL_ANSWER);
        }
        return row;
    }

    @Override
    public boolean deleteGroupNote(long noteId) {
        GroupNote note = getById(noteId);
        if (note == null) {
            return false;
        }
        return removeById(noteId);
    }

}
