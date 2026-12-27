package org.springblade.im.controller;

/**
 * @author Tyd
 * @date 2021/09/23 11:35
 */

import com.alibaba.excel.util.CollectionUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.activity.entity.RegisterActivitySmsRecords;
import org.springblade.im.activity.entity.RegisterActivitySmsRecordsDetail;
import org.springblade.im.excel.FriendExcelVo;
import org.springblade.im.excel.WalletHistoryReportExcelVO;
import org.springblade.im.finance.dto.WalletHistoryReportDTO;
import org.springblade.im.finance.vo.WalletHistoryReportVO;
import org.springblade.im.friend.dto.FriendDTO;
import org.springblade.im.model.dto.SmsDTO;
import org.springblade.im.service.IRegisterActivitySmsRecordsDetailService;
import org.springblade.im.service.IRegisterActivitySmsRecordsService;
import org.springblade.im.service.IUserService;
import org.springblade.im.service.IWalletHistoryService;
import org.springblade.im.user.entity.ImUser;
import org.springblade.resource.utils.SmsUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消费转账统计 控制器
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/registeractivityreport")
@Api(value = "活动赠送通知管理", tags = "活动赠送通知管理接口")
public class RegisterActivityReportController extends BladeController {

	private final IWalletHistoryService walletHistoryService;
	private final IUserService userService;
	private final IRegisterActivitySmsRecordsService registerActivitySmsRecordsService;
	private final IRegisterActivitySmsRecordsDetailService registerActivitySmsRecordsDetailService;

	/**
	 * 自定义分页 商家營業額報表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入consumerTransferRecord")
	public R<IPage<WalletHistoryReportVO>> page(WalletHistoryReportDTO walletHistoryReport, Query query) throws ParseException {
		IPage<WalletHistoryReportVO> pages = walletHistoryService.getWalletHistoryReport(Condition.getPage(query), walletHistoryReport);
		return R.data(pages);
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出活动赠送通知", notes = "传入friend")
	public void export(WalletHistoryReportDTO walletHistoryReport, HttpServletResponse response) throws ParseException {
		List<WalletHistoryReportExcelVO> list = walletHistoryService.exportWalletHistoryReport(walletHistoryReport);
		ExcelUtil.export(response, "活动赠送通知" + DateUtil.time(), "活动赠送通知", list, WalletHistoryReportExcelVO.class);
	}

	@GetMapping("/getSerialNumber")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "獲取上傳序號數", notes = "文件URL")
	public R getSerialNumber(@RequestParam String fileUrl) throws IOException {
		List<String> list = readSerialNumber(fileUrl);
		return R.data(list.size());
	}

	@PostMapping("/sendSms")
	@ApiOperation("发送短信")
	public R sendSms(@Valid @RequestBody SmsDTO smsDTO) throws IOException {
		String userIds = smsDTO.getUserIds();
		if (StringUtil.isBlank(userIds)) {
			return R.fail("未勾選用戶");
		}
		List<Long> userIdList = Func.toLongList(userIds);
		List<ImUser> userList = userService.getUserList(userIdList);

		List<String> serialNumberList = readSerialNumber(smsDTO.getFileUrl());
		if (serialNumberList.size() != userIdList.size()) {
			return R.fail("傳序號數和已選取人數不一致");
		}

		String smsContent = smsDTO.getSmsContent();

		RegisterActivitySmsRecords smsRecords = registerActivitySmsRecordsService.saveRegisterActivitySmsRecords(smsDTO.getName(), smsContent, serialNumberList.size());
		if (smsRecords.getId() == null) {
			return R.fail("發送失敗");
		}

		List<RegisterActivitySmsRecordsDetail> details = new ArrayList<>();
		for (int i = 0; i < userList.size(); i++) {
			ImUser user = userList.get(i);
			String nickName = user.getNickName();
			if (nickName.length() > 2) {
				String firstName = nickName.substring(0, 1);
				String lastName = nickName.substring(nickName.length() - 1);
				nickName = firstName + "*" + lastName;
			}

			String content = getContent(i, nickName, smsContent, serialNumberList);
			Map<String, String> params = new HashMap<String, String>() {{
				put("content", content);
			}};
			String mobile = getPhone(user);
			SmsResponse smsResponse = SmsUtil.sendMessage("shanyi_activity", params, mobile);
			log.info("smsResponse:{}", smsResponse);
			RegisterActivitySmsRecordsDetail detail = buildDetail(user.getId(), mobile, content, smsRecords.getId());
			if (smsResponse.isSuccess()) {
				detail.setStatus(1);
			} else {
				detail.setStatus(0);
			}
			details.add(detail);
			registerActivitySmsRecordsDetailService.saveBatch(details);
		}

		return R.status(true);
	}

	private RegisterActivitySmsRecordsDetail buildDetail(Long userId, String mobile, String content, Long recordsId) {
		RegisterActivitySmsRecordsDetail detail = new RegisterActivitySmsRecordsDetail();
		detail.setUserId(userId);
		detail.setContent(content);
		detail.setMobile(mobile);
		detail.setRecordsId(recordsId);
		return detail;
	}

	private String getContent(int index, String nickName, String smsContent, List<String> serialNumberList) {
		String serialNumber = serialNumberList.get(index);
		Map<String, String> params = new HashMap<>();
		params.put("serialNumber", serialNumber);
		params.put("nickName", nickName);
		return PlaceholderUtil.getDefaultResolver().resolveByMap(
			smsContent, Kv.create().setAll(params));
	}

	private String getPhone(ImUser user) {
		String nationalCode = user.getContryCode();
		//临时的区号，因为有些通道 不支持有 +
		String tmpNationalCode = nationalCode;
		//去掉 + 号，阿里不支持带加号
		if (StringUtils.isNotBlank(nationalCode) && nationalCode.contains("+")) {
			tmpNationalCode = nationalCode.substring(1);
		}
		String mobile = user.getUserName();
		return tmpNationalCode.concat(mobile);
	}

	private List<String> readSerialNumber(String fileUrl) throws IOException {
		List<String> list = new ArrayList<>();
		URL httpUrl = new URL(fileUrl);
		URLConnection urlConnection = httpUrl.openConnection();
		try (InputStream is = urlConnection.getInputStream()) {
			BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
			// 读取csv文件
			CSVParser parser = getCsvRecords(reader);
			//遍历每一行数据
			List<CSVRecord> csvRecords = parser.getRecords();
			//第一行数据是字段名称   跳过
			if (CollectionUtils.isEmpty(csvRecords)) {
				return list;
			}
			for (CSVRecord record : csvRecords) {
				list.add(record.get(0));
			}
			// 数据读取完成后，获取的流必须关闭，否则会造成连接泄漏，导致请求无连接可用，程序无法正常工作。
		} catch (Exception e) {
			log.error(e.getMessage(),e);
			throw new RuntimeException();
		}
		return list;
	}

	private CSVParser getCsvRecords(BufferedReader reader) throws IOException {
		return CSVFormat.DEFAULT.parse(reader);
	}
}
