import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Maps;
import org.junit.runner.RunWith;
import org.springblade.core.test.BladeBootTest;
import org.springblade.core.test.BladeSpringRunner;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.ImAdminApplication;
import org.springblade.im.feign.VoiceUserClient;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.vo.ImUserVO;
import org.springblade.im.util.AgoraUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Tyd
 * @date 2020/12/15 16:02
 */
@RunWith(BladeSpringRunner.class)
@SpringBootTest(classes = ImAdminApplication.class)
@BladeBootTest(appName = "pgTalk-admin", profile = "dev", enableLoader = true)
public class Test {

	@Autowired
	private AgoraUtil agoraUtil;

	@Autowired
	private VoiceUserClient voiceUserClient;

	@Autowired
	private ITaxiTransactionRecordService taxiTransactionRecordService;

	@Autowired
	private IUserPayOrdersService userPayOrdersService;

	@Autowired
	private IUserService userService;

	@Autowired
	private IWalletHistoryService walletHistoryService;

	@Autowired
	private ITalkMoneyActivityService talkMoneyActivityService;

	@Autowired
	private IPopularizeSettlementRecordService popularizeSettlementRecordService;

	@Autowired
	private IPopularizeRecordsService popularizeRecordsService;

	@Autowired
	private ILiveWithdrawService liveWithdrawService;

	@Autowired
	private ILiveUserService liveUserService;

	@Autowired
	private ILiveAgentWithdrawService liveAgentWithdrawService;

	@Autowired
	private ILineRechargeRecordService lineRechargeRecordService;

	@Autowired
	private IGroupMemberService groupMemberService;

	@Autowired
	private IFeedService feedService;

	@Autowired
	private IElectronInvoiceService electronInvoiceService;

	@Autowired
	private ICreditCardConsumerRecordService creditCardConsumerRecordService;


	@org.junit.Test
	public void test () {
//		agoraUtil.cancelKicking("123");
		voiceUserClient.updateYesterdayIncome();
	}

	@org.junit.Test
	public void 大巴士取消订单 () {
		taxiTransactionRecordService.cancelExpiredOrders(24);
	}

	@org.junit.Test
	public void PG支付取消订单 () {
		userPayOrdersService.cancelExpiredPaymentOrder();
	}

	@org.junit.Test
	public void 生成用户测试 () {
		long startTime  = System.currentTimeMillis();
		userService.generateUser(10000);
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}

	@org.junit.Test
	public void 消費統計 () {
		long startTime  = System.currentTimeMillis();
		List<Map<String, Object>> list = walletHistoryService.sumConsumptionMoney(null, null, new BigDecimal("100"), new ArrayList<>());
		System.out.println(list);
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}

	@org.junit.Test
	public void 推廣人員測試() {
		long startTime  = System.currentTimeMillis();
		IPage<ImUser> page = new Page<>(1, 10000);
		Map<String, Object> map = Maps.newHashMap();
		IPage<ImUserVO> iPage = userService.selectSpreadUserList(page, map);
		System.out.println(Func.toJson(iPage));
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}

	@org.junit.Test
	public void 消費統計1 () {
		long startTime  = System.currentTimeMillis();
		List<Long> list = new ArrayList<>();
		list.add(21920L);
		BigDecimal bigDecimal = walletHistoryService.sumConsumptionMoney(list, 1617206400000L, 1622390400000L);
		System.out.println(bigDecimal);
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}


	@org.junit.Test
	public void TalkMoney() {
		long startTime  = System.currentTimeMillis();
		System.out.println(talkMoneyActivityService.processingConsumptionAward("2021-03-01 00:00:00"));
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}

	@org.junit.Test
	public void PopularizeActivity() {
		long startTime  = System.currentTimeMillis();
		System.out.println(popularizeSettlementRecordService.settlementPopularizeReward("2021-05-01 00:00:00"));
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}

	@org.junit.Test
	public void GivePopularizeActivity() {
		long startTime  = System.currentTimeMillis();
		System.out.println(popularizeSettlementRecordService.giveOutRewards());
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}

	@org.junit.Test
	public void 测试() {
		long startTime  = System.currentTimeMillis();
		System.out.println(popularizeRecordsService.getPopularizeRecordByEndTime(LocalDateTime.now()));
		System.out.println("耗时=====" + (System.currentTimeMillis() - startTime));
	}

	@org.junit.Test
	public void 直播钻石提现() {
		System.out.println(liveWithdrawService.automaticLiveSettlement("2021-07-05"));
	}

	@org.junit.Test
	public void 直播代理商钻石提现() {
		System.out.println(liveAgentWithdrawService.automaticAgentLiveSettlement(0, 1, "2021-07-05"));
	}


	@org.junit.Test
	public void 测试发票() {
		System.out.println(lineRechargeRecordService.liveCreateInvoice(1L));
	}

	@org.junit.Test
	public void 测试刷新朋友圈官方账号标识() {
		feedService.updateFeedOfficial(21912L, 1);

	}

	@org.junit.Test
	public void 测试刷新群用户官方账号标识() {
		groupMemberService.refreshGroupMemberCache(21912L, 1);
	}

	@org.junit.Test
	public void 生成核销单() {
		creditCardConsumerRecordService.automaticGenerateSettlement("2021-09-07", "sinopac", 7);
	}

}
