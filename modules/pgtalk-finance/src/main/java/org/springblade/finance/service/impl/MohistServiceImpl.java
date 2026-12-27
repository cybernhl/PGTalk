package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import lombok.extern.log4j.Log4j2;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.utils.AESUtil;
import org.springblade.common.utils.ApiResult;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.finance.config.MohistConfig;
import org.springblade.finance.model.dto.MohistDTO;
import org.springblade.finance.model.vo.MohistResultVO;
import org.springblade.finance.service.MohistRecordService;
import org.springblade.finance.service.MohistService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 水位对接
 *
 * @author Tyd
 * @date 2020/12/16 16:59
 */
@Log4j2
@Service
public class MohistServiceImpl implements MohistService {

    @Autowired
    private MohistConfig mohistConfig;

	@Autowired
	private MohistRecordService mohistRecordService;

	/**
	 * 获取卡号
	 * @return
	 */
	private String getBarCode() {
		return ParamCache.getValue(ParamConstant.MOHIST_BARCODE);
	}

	@Override
	public void save(BigDecimal money) {
		String barcode = getBarCode();
		MohistDTO mohistDTO = new MohistDTO();
		mohistDTO.setBarcode(barcode);
		mohistDTO.setTrMoney(money.stripTrailingZeros().toPlainString());
		mohistDTO.setMethod("Save");
		String result = sendRequest(mohistDTO);
		MohistResultVO mohistApiResultVO = JSONObject.parseObject(result, MohistResultVO.class);
		if (!mohistApiResultVO.isOk()) {
			log.error("储值失败====={}", mohistApiResultVO.getStatusDesc());
		}
	}

    @Override
	public void save(Long userId, String transactionId, BigDecimal money, Integer tradeType) {
		try {
			String barcode = getBarCode();
			MohistDTO mohistDTO = new MohistDTO();
			mohistDTO.setBarcode(barcode);
			mohistDTO.setTrMoney(money.stripTrailingZeros().toPlainString());
			mohistDTO.setMethod("Save");
			String result = sendRequest(mohistDTO);
			MohistResultVO mohistApiResultVO = JSONObject.parseObject(result, MohistResultVO.class);
			if (!mohistApiResultVO.isOk()) {
				log.error("储值失败====={}", mohistApiResultVO.getStatusDesc());
				mohistRecordService.saveMohistRecord(userId, transactionId, money, tradeType, "Save", 2, mohistApiResultVO.getStatusDesc());
			} else {
				mohistRecordService.saveMohistRecord(userId, transactionId, money, tradeType, "Save", 1, "成功");
			}
		} catch (Exception e) {
			mohistRecordService.saveMohistRecord(userId, transactionId, money, tradeType, "Save", 2, e.getMessage());
		}
	}

    @Override
	public void use(Long userId, String transactionId, BigDecimal money, Integer tradeType) {
		try {
			String barcode = getBarCode();
			MohistDTO mohistDTO = new MohistDTO();
			mohistDTO.setBarcode(barcode);
			mohistDTO.setTrMoney(money.stripTrailingZeros().toPlainString());
			mohistDTO.setMethod("Use");
			String result = sendRequest(mohistDTO);
			MohistResultVO mohistApiResultVO = JSONObject.parseObject(result, MohistResultVO.class);
			if (!mohistApiResultVO.isOk()) {
				log.error("消费失败====={}", mohistApiResultVO.getStatusDesc());
				mohistRecordService.saveMohistRecord(userId, transactionId, money, tradeType, "Use", 2, mohistApiResultVO.getStatusDesc());
			} else {
				mohistRecordService.saveMohistRecord(userId, transactionId, money, tradeType, "Use", 1, "成功");
			}
		} catch (Exception e) {
			mohistRecordService.saveMohistRecord(userId, transactionId, money, tradeType, "Use", 2, e.getMessage());
		}
	}

    @Override
	public void refund(BigDecimal money) {
		String barcode = getBarCode();
        MohistDTO mohistDTO = new MohistDTO();
        mohistDTO.setBarcode(barcode);
        mohistDTO.setTrMoney(money.stripTrailingZeros().toPlainString());
        mohistDTO.setMethod("Refund");
        String result = sendRequest(mohistDTO);
        MohistResultVO mohistApiResultVO = JSONObject.parseObject(result, MohistResultVO.class);
		if (!mohistApiResultVO.isOk()) {
			log.error("消费退费失败====={}", mohistApiResultVO.getStatusDesc());
		}
    }

    @Override
	public void saveRefund(BigDecimal money) {
		String barcode = getBarCode();
        MohistDTO mohistDTO = new MohistDTO();
        mohistDTO.setBarcode(barcode);
        mohistDTO.setTrMoney(money.stripTrailingZeros().toPlainString());
        mohistDTO.setMethod("Refund");
        String result = sendRequest(mohistDTO);
        MohistResultVO mohistApiResultVO = JSONObject.parseObject(result, MohistResultVO.class);
		if (!mohistApiResultVO.isOk()) {
			log.error("储值退费失败====={}", mohistApiResultVO.getStatusDesc());
		}
    }

    @Override
	public ApiResult open(String account) {
        MohistDTO mohistDTO = new MohistDTO();
        mohistDTO.setVirtual("1");
        mohistDTO.setMethod("Open");
        mohistDTO.setAccountID(account);
        String result = sendRequest(mohistDTO);
        MohistResultVO mohistApiResultVO = JSONObject.parseObject(result, MohistResultVO.class);
		if (!mohistApiResultVO.isOk()) {
			log.error("开卡失败====={}", mohistApiResultVO.getStatusDesc());
		}
		return ApiResult.data(mohistApiResultVO.getBarcode());
    }

	@Override
	public ApiResult query() {
		String barcode = getBarCode();
		MohistDTO mohistDTO = new MohistDTO();
		mohistDTO.setMethod("Query");
		mohistDTO.setBarcode(barcode);
		String result = sendRequest(mohistDTO);
		MohistResultVO mohistApiResultVO = JSONObject.parseObject(result, MohistResultVO.class);
		if (!mohistApiResultVO.isOk()) {
			log.error("查询失败====={}", mohistApiResultVO.getStatusDesc());
		}
		return ApiResult.data(mohistApiResultVO.getTrMoney());
	}

    /**
     * 发送请求
     * @param mohistDTO
     * @return
     */
    private String sendRequest(MohistDTO mohistDTO) {
        try {
            mohistDTO.setStoreSernum(mohistConfig.getStoreSernum());
            mohistDTO.setPlatForm(mohistConfig.getPlatForm());
            mohistDTO.setWorkID(mohistConfig.getWorkId());
            mohistDTO.setUID(mohistConfig.getUid());
            mohistDTO.setPID(mohistConfig.getPid());
            String body = new Gson().toJson(mohistDTO);
            String encrypt = AESUtil.encrypt(body, mohistConfig.getSecretKey(), mohistConfig.getSecretIV());
            String merchantCode = mohistConfig.getMerchantCode();
            String moduleName = mohistConfig.getModuleName();
            String content = merchantCode + body + moduleName;
            String CheckValue = DigestUtil.sha256Hex(content);
            Map<String, String> params = Maps.newHashMap();
            params.put("MerchantCode", merchantCode);
            params.put("ModuleName", moduleName);
            params.put("RSAData", encrypt);
            params.put("CheckValue", CheckValue);
			String result = HttpRequest.post(mohistConfig.getRequestUrl()).disableSslValidation().bodyJson(params).execute().asString();
            return result;
        } catch (Exception e) {
            log.error("墨攻请求失败:" + e.getMessage(), e);
        }
        return "";
    }
}
