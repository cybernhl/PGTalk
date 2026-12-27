package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.Emoticons;

import java.util.List;

/**
 * <p>
 * 表情 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface EmoticonsService extends IService<Emoticons> {

	List<Emoticons> getEmoticonsList();
}
