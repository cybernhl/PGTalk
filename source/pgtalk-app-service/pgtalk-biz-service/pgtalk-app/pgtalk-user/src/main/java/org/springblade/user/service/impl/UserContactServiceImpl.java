package org.springblade.user.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.UserContactMapper;
import org.springblade.im.operation.entity.AreaInfo;
import org.springblade.im.operation.feign.IAreaClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserContact;
import org.springblade.user.service.UserContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.toCollection;

/**
 * <p>
 * 用户导入的通讯录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Service
public class UserContactServiceImpl extends ServiceImpl<UserContactMapper, UserContact> implements UserContactService {

	@Autowired
	private IAreaClient areaClient;

    @Override
    public List<Map<String, Object>> myContact(long userId) {
        return baseMapper.selectMyContact(userId);
    }

	/**
	 * 导入手机通讯录
	 *
	 * @param userId
	 * @return
	 * @throws IOException
	 */
	@Transactional
	@Override
	public int importContact(long userId, String contact) {
		JSONArray json = JSONArray.parseArray(contact);
		int row = 0;
		if (json == null) {
			return row;
		}
		ImUser imUser = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(imUser)) {
			return row;
		}
		baseMapper.delete(new QueryWrapper<>(new UserContact().setUserId(userId)));
		List<AreaInfo> areaInfos = new ArrayList<>();
		R<List<AreaInfo>> result = areaClient.getAreaInfoList();
		if (result.isSuccess()) {
			areaInfos = result.getData();
		}
		List<UserContact> list = new ArrayList<>();
		for (int i = 0; i < json.size(); i++) {
			JSONObject user = json.getJSONObject(i);
			String phone = user.getString("phone").replaceAll("\\s*", "");;
			if (StringUtils.isBlank(phone)) {
				continue;
			}
			for (AreaInfo areaInfo: areaInfos) {
				if (phone.startsWith(areaInfo.getCode())) {
					phone = phone.substring(areaInfo.getCode().length());
					break;
				}
			}
			String userName = phone.replaceAll("\\D+", "");
			if (userName.length() < 7) {
				continue;
			}
			if (imUser.getUserName().equals(userName)) {
				continue;
			}
			UserContact uc = new UserContact();
			uc.setUserId(userId);
			uc.setHeader(user.getString("header"));
			uc.setMarkName(user.getString("markName"));
			uc.setPhone(user.getString("phone"));
			uc.setUserName(userName);
			list.add(uc);
			row++;
		}
		if (list.size() > 0) {
			this.saveBatch(list.stream().collect(collectingAndThen(toCollection(() -> new TreeSet<>(comparing(UserContact::getUserName))), ArrayList::new)));
		}
		return row;

	}

}
