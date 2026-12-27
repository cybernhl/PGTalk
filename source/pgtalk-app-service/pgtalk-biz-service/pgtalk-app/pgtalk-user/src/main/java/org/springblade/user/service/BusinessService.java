package org.springblade.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.vo.AppRegionVO;
import org.springblade.im.user.vo.BusinessDetailVO;
import org.springblade.user.model.vo.RegionVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 商家表 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface BusinessService extends IService<Business> {

    /**
     * 根据状态获取商家
     *
     * @param status
     * @return
     */
    List<Business> getBusinessList(Integer status);

    /**
     * 根据用户id和状态获取商家
     *
     * @param userId
     * @param status
     * @return
     */
    Business getBusinessByUserId(Long userId, Integer status);

    Page<Map<String, Object>> getBusinessPage(String name, Set<String> memberIdList, Page<Map<String, Object>> businessPage);

	List<Map<String, Object>> getBusinessPage(String name, Set<String> memberIdList, Integer pageNo);

	/**
     * 商家详情
     *
     * @param userId
     * @return
     */
    Result businessDetail(long userId);

    /**
     * 商家修改详情
     *
     * @param loginUserId
     * @param introduce
     * @param images
     * @param contact
     * @return
     */
    Result businessUpdate(Long loginUserId, String introduce, String images, String contact);

    IPage findNearbyBusinesses(NearbyBusinessSearchDTO nearbyBusinessSearchDTO, List<Long> memberIds);

	List<BusinessDetailVO> nearbyBusinessMap(Double latitude, Double longitude);

	Result getBusinessType();

	Result<List<RegionVO>> region();

	Result<List<AppRegionVO>> appRegion();

    IPage<Map<String, Object>> merchantOpenApi(NearbyBusinessSearchDTO nearbyBusinessSearchDTO);

    List<BusinessDetailVO> availableBusiness(String userIds);

    //賬號刪除后，凍結商家賬戶
	Boolean updateBusinessStatus(Long userId);

	/**
	 * 首頁商家信息
	 * @return
	 */
	PgPage<BusinessDetailVO> getIndexBusinessList(NearbyBusinessSearchDTO nearbyBusinessSearchDTO);

}
