package org.springblade.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.IndexModelType;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.node.ForestNodeMerger;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.BusinessMapper;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springblade.im.operation.feign.IndexConfigClient;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.vo.AppRegionVO;
import org.springblade.im.user.vo.BusinessDetailVO;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springblade.system.feign.ISysClient;
import org.springblade.user.cache.BusinessCacheManager;
import org.springblade.user.model.vo.BusinessCategoryInfoVO;
import org.springblade.user.model.vo.RegionVO;
import org.springblade.user.service.BusinessCategoryService;
import org.springblade.user.service.BusinessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 商家表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class BusinessServiceImpl extends ServiceImpl<BusinessMapper, Business> implements BusinessService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private ISysClient sysClient;

	@Autowired
	private IndexConfigClient indexConfigClient;

	@Autowired
	private BusinessCategoryService businessCategoryService;

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private BusinessCacheManager businessCacheManager;

	@Override
	public List<Business> getBusinessList(Integer status) {
		return this.lambdaQuery().eq(Business::getStatus, status).list();
	}

	@Override
	public Business getBusinessByUserId(Long userId, Integer status) {
		return this.lambdaQuery().eq(Business::getUserId, userId).eq(Business::getStatus, status).one();
	}

	@Override
	public com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String, Object>> getBusinessPage(String name, Set<String> memberIdList, com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String, Object>> businessPage) {
		List<Map<String, Object>> list = baseMapper.selectBusiness(name, memberIdList, businessPage);
		businessPage.setRecords(list);
		return businessPage;
	}

	@Override
	public List<Map<String, Object>> getBusinessPage(String name, Set<String> memberIdList, Integer pageNo) {
		Page<Map<String, Object>> businessPage = new Page<>(pageNo, 10);
		List<Map<String, Object>> list = baseMapper.selectBusiness(name, memberIdList, businessPage);
		return list;
	}

	@Override
	public Result businessDetail(long userId) {
		if (userId > 0) {
			ImUser user = PGTalkUserCache.getImUser(userId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.QR_CODE_INFO_NO_EXIST);
			}
			//查詢數據
			Map<String, Object> businessUser = baseMapper.businessDetail(userId);
			if (Func.isEmpty(businessUser)) {
				return Result.error(605, TipConstant.BUSINESS_NOT_EXISTS);
			}
			//商家类型缓存
			Map<Long, String> businessTypeCache = getBusinessTypeCache();
			//value為获取商家类型
			businessUser.put("type", getBusinessTypeName(Func.toStr(businessUser.get("type")), businessTypeCache));
			return Result.createSuccessData(businessUser);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Override
	public Result businessUpdate(Long loginUserId, String introduce, String images, String contact) {
		Business business = getBusinessByUserId(loginUserId, 1);
		if (Objects.isNull(business)) {
			return Result.createFail(TipConstant.BUSINESS_NOT_EXISTS);
		}
		if (StringUtils.isBlank(introduce)) {
			return Result.createFail(TipConstant.BUSINESS_INTRODUCE_EMPTY);
		}
		if (StringUtils.isBlank(images)) {
			return Result.createFail(TipConstant.BUSINESS_IMAGE_EMPTY);
		}
		if (StringUtils.isBlank(contact)) {
			return Result.createFail(TipConstant.BUSINESS_CONTACT_EMPTY);
		}
		business.setContact(contact);
		business.setIntroduce(introduce);
		business.setImages(images);
		updateById(business);
		return Result.createSimpleSuccess(TipConstant.UPDATE_SUCCESS);
	}

	/**
	 * 商家类型缓存
	 * @return
	 */
	public Map<Long, String> getBusinessTypeCache() {
		List<BusinessCategoryInfoVO> businessCategoryList = businessCategoryService.getBusinessCategoryList();
		return businessCategoryList.stream().collect(Collectors.toMap(BusinessCategoryInfoVO::getCateId, BusinessCategoryInfoVO::getCateName));
	}

	/**
	 * 获取商家类型
	 * @param type
	 * @param businessTypeCache
	 * @return
	 */
	public String getBusinessTypeName(String type, Map<Long, String> businessTypeCache) {
		List<Long> list = Func.toLongList(type);
		StringJoiner stringJoiner = new StringJoiner(",");
		for (Long typeL : list) {
			String element = businessTypeCache.getOrDefault(typeL, "");
			if (Func.isBlank(element)) {
				continue;
			}
			stringJoiner.add(element);
		}
		return stringJoiner.toString();
	}

	@Override
	public IPage findNearbyBusinesses(NearbyBusinessSearchDTO nearbyBusinessSearchDTO, List<Long> memberIds) {
		Double longitude = nearbyBusinessSearchDTO.getLongitude();
		Double latitude = nearbyBusinessSearchDTO.getLatitude();
		Integer pageNo = nearbyBusinessSearchDTO.getPageNo();
		Integer pageSize = nearbyBusinessSearchDTO.getPageSize();
		Boolean isAll = nearbyBusinessSearchDTO.getIsAll();
		String name = nearbyBusinessSearchDTO.getName();
		String type = nearbyBusinessSearchDTO.getType();
		String country = nearbyBusinessSearchDTO.getCountry();
		String province = nearbyBusinessSearchDTO.getProvince();
		String district = nearbyBusinessSearchDTO.getDistrict();
		IPage<Map<String, Object>> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page(pageNo, pageSize);
		QueryWrapper<Business> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq("status", IsEnable.enabled.getCode())
			.like(StringUtils.isNotBlank(name), "nick_name", name)
			.eq(StringUtils.isNotBlank(country), "country_name", country)
			.eq(StringUtils.isNotBlank(province), "province_name", province)
			.eq("is_app_show", IsEnable.enabled.getCode())
			.eq(StringUtils.isNotBlank(district) && !StringUtils.equals("全區", district), "district_name", district)
			.in(!isAll, "user_id", memberIds)
			.apply(Func.isNotEmpty(type), "FIND_IN_SET({0},type)", type)
			.orderByAsc(!isAll, "distance")
		;
		Map<Long, String> businessTypeCache = getBusinessTypeCache();
		List<Map<String, Object>> businesses = baseMapper.findNearbyBusinesses(latitude, longitude, page, queryWrapper);
		for (Map<String, Object> business : businesses) {
			business.put("typeName", getBusinessTypeName(Func.toStr(business.get("type")), businessTypeCache));
		}
		return page.setRecords(businesses);
	}

	@Override
	public List<BusinessDetailVO> nearbyBusinessMap(Double latitude, Double longitude) {
		List<Long> memberIds = businessCacheManager.getBusinessGeoMember(longitude, latitude, 1D);
		if (memberIds.size() == 0) {
			return new ArrayList<>();
		}
		QueryWrapper<Business> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq("status", IsEnable.enabled.getCode())
			.eq("is_app_show", IsEnable.enabled.getCode())
			.in("user_id", memberIds);
		Map<Long, String> businessTypeCache = getBusinessTypeCache();
		List<BusinessDetailVO> businessList = baseMapper.getIndexBusinessList(0D, 0D, "", null, queryWrapper);
		for (BusinessDetailVO business : businessList) {
			business.setType(getBusinessTypeName(business.getType(), businessTypeCache));
		}
		return businessList;
	}

	@Override
	public Result getBusinessType() {
		List<Dict> businessType = DictCache.getList("business_type");
		Map<String, Object> hashMap = Maps.newHashMap();
		hashMap.put("businessTypeList", businessType);
		return Result.createSuccessData(hashMap);
	}

	@Override
	public Result<List<RegionVO>> region() {
		R<List<Map<String, Object>>> regionList = sysClient.getRegionList();
		if (!regionList.isSuccess()) {
			return Result.createSuccessData(new ArrayList<>());
		}
		List<RegionVO> arrayList = Lists.newArrayList();
		for (Map<String, Object> map : regionList.getData()) {
			arrayList.add(JSON.parseObject(JSON.toJSONString(map), RegionVO.class));
		}
		List<RegionVO> tns = ForestNodeMerger.merge(arrayList);
		return Result.createSuccessData(tns);
	}

	@Override
	public Result<List<AppRegionVO>> appRegion() {
		String key = "RegionCache";
		String cache = bladeStringRedis.get(key);
		if (StringUtils.isNotBlank(cache)) {
			return Result.createSuccessData(JSONArray.parseArray(cache, AppRegionVO.class));
		}
		R<List<Map<String, Object>>> regionList = sysClient.getRegionList();
		if (!regionList.isSuccess()) {
			return Result.createSuccessData(new ArrayList<>());
		}
		List<AppRegionVO> result = Lists.newArrayList();
		List<RegionVO> arrayList = Lists.newArrayList();
		for (Map<String, Object> map : regionList.getData()) {
			arrayList.add(JSON.parseObject(JSON.toJSONString(map), RegionVO.class));
		}
		List<RegionVO> tns = ForestNodeMerger.merge(arrayList);
		for (RegionVO regionVO : tns) {
			AppRegionVO appRegionVO = new AppRegionVO();
			appRegionVO.setName(regionVO.getTitle());
			if (regionVO.getHasChildren()) {
				List<RegionVO> cityList = regionVO.getChildren();
				appRegionVO.setCity(processingArea(cityList));
			} else {
				appRegionVO.setCity(Lists.newArrayList());
			}
			result.add(appRegionVO);
		}
		bladeStringRedis.setEx(key, JSON.toJSONString(result), TimeUnit.HOURS.toSeconds(24));
		return Result.createSuccessData(result);
	}

	public List<AppRegionVO.CityVO> processingArea(List<RegionVO> cityList) {
		List<AppRegionVO.CityVO> cityResult = Lists.newArrayList();
		for (RegionVO city : cityList) {
			AppRegionVO.CityVO cityVo = new AppRegionVO.CityVO();
			cityVo.setName(city.getTitle());
			List<String> areaList = Lists.newArrayList();
			if (!("海外".equals(city.getTitle()) || "大陸".equals(city.getTitle()))) {
				areaList.add("全區");
			}
			if (city.getHasChildren()) {
				for (RegionVO area : city.getChildren()) {
					areaList.add(area.getTitle());
				}
				cityVo.setArea(areaList);
			} else {
				cityVo.setArea(areaList);
			}
			cityResult.add(cityVo);
		}
		return cityResult;
	}

	@Override
	public IPage<Map<String, Object>> merchantOpenApi(NearbyBusinessSearchDTO nearbyBusinessSearchDTO) {
		Integer pageNo = nearbyBusinessSearchDTO.getPageNo();
		Integer pageSize = nearbyBusinessSearchDTO.getPageSize();
		String type = nearbyBusinessSearchDTO.getType();
		String country = nearbyBusinessSearchDTO.getCountry();
		String province = nearbyBusinessSearchDTO.getProvince();
		String district = nearbyBusinessSearchDTO.getDistrict();
		IPage<Map<String, Object>> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page(pageNo, pageSize);
		QueryWrapper<Business> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq("status", IsEnable.enabled.getCode())
			.eq(StringUtils.isNotBlank(country), "country_name", country)
			.eq(StringUtils.isNotBlank(province), "province_name", province)
			.eq(StringUtils.isNotBlank(district) && !StringUtils.equals("全區", district), "district_name", district)
			.apply(Func.isNotEmpty(type), "FIND_IN_SET({0},type)", type)
		;
		Map<Long, String> businessTypeCache = getBusinessTypeCache();
		List<Map<String, Object>> businesses = baseMapper.selectBusinessList(page, queryWrapper);
		for (Map<String, Object> business : businesses) {
			business.put("type", getBusinessTypeName(Func.toStr(business.get("type")), businessTypeCache));
		}
		return page.setRecords(businesses);
	}

	@Override
	public List<BusinessDetailVO> availableBusiness(String userIds) {
		List<Business> list = this.lambdaQuery()
			.in(Business::getUserId, Func.toLongList(userIds))
			.eq(Business::getStatus, IsEnable.enabled.getCode())
			.orderByDesc(Business::getCreateTime).list();
		return list.parallelStream().map(item -> {
			BusinessDetailVO businessDetailVO = new BusinessDetailVO();
			BeanUtil.copyProperties(item, businessDetailVO);
			return businessDetailVO;
		}).collect(Collectors.toList());
	}

	@Override
	public Boolean updateBusinessStatus(Long userId) {
		return this.lambdaUpdate().eq(Business::getUserId, userId).set(Business::getStatus, 0).update();
	}

	/**
	 * 首頁商家信息
	 *
	 * @return
	 */
	@Override
	public PgPage<BusinessDetailVO> getIndexBusinessList(NearbyBusinessSearchDTO nearbyBusinessSearchDTO) {
		Double longitude = nearbyBusinessSearchDTO.getLongitude();
		Double latitude = nearbyBusinessSearchDTO.getLatitude();
		Integer pageNo = nearbyBusinessSearchDTO.getPageNo();
		Integer pageSize = nearbyBusinessSearchDTO.getPageSize();
		String type = nearbyBusinessSearchDTO.getType();
		IPage<BusinessDetailVO> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page(pageNo, pageSize);
		R<IndexPublicModule> getIndexPublicModule = indexConfigClient.getIndexPublicModule(IndexModelType.線下商家.getCode());
		Integer contentSorting = 1;
		String searchType = "";
		List<Long> participants = new ArrayList<>();
		if (getIndexPublicModule.isSuccess()) {
			IndexPublicModule indexPublicModule = getIndexPublicModule.getData();
			searchType = indexPublicModule.getSearchType();
			contentSorting = indexPublicModule.getContentSorting();
			R<List<Long>> allParticipant = financeClient.getAllParticipant(searchType);
			if (allParticipant.isSuccess()) {
				participants = allParticipant.getData();
			}
		}
		QueryWrapper<Business> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq("status", IsEnable.enabled.getCode())
			.eq("is_app_show", IsEnable.enabled.getCode())
			.apply(Func.isNotEmpty(type), "FIND_IN_SET({0},type)", type)
			.in(contentSorting == 2 && (Func.isNotEmpty(participants) && participants.size() > 0), "user_id", participants)
			.orderByAsc(longitude > 0 && latitude > 0, "distance")
			.orderByDesc(Func.isNotEmpty(participants) && participants.size() > 0, "is_discount")
			.orderByDesc("handling_fee")
			.orderByAsc("id")
		;
		List<BusinessDetailVO> indexBusinessList = baseMapper.getIndexBusinessList(latitude, longitude, Func.join(participants), page, queryWrapper);
		return PgPage.of(page.setRecords(indexBusinessList));
	}
}
