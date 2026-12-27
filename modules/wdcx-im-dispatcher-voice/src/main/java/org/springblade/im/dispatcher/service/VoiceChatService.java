package org.springblade.im.dispatcher.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/04/06 15:11
 */
@Service
public class VoiceChatService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void updateStartTime(String orderNumber) {
        jdbcTemplate.update("update im_voice_chat_record set start_time = ? where order_number = ?", LocalDateTime.now(), orderNumber);
    }

    public void updateRoom(Long voiceUserId, Long userId) {
        List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from im_voice_chat_room where user_id = ? and voice_user_id = ? limit 1", voiceUserId, userId);
        if (list.size() == 0) {
            jdbcTemplate.update(
                    "insert into im_voice_chat_room (user_id, voice_user_id, create_time, update_time, top_time) values (?,?,?,?,?)",
                    voiceUserId, userId, LocalDateTime.now(), LocalDateTime.now(), 0
            );
        } else {
            Map<String, Object> map = list.get(0);
            long id = Long.parseLong(map.get("id").toString());
            jdbcTemplate.update("update im_voice_chat_room set update_time = ? where id = ?", LocalDateTime.now(), id);
        }
    }
}
