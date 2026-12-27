package org.springblade.finance.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.model.PgPage;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.cache.RedPacketCacheManager;
import org.springblade.finance.model.constants.FinaceConstants;
import org.springblade.finance.service.RedpacketHistoryService;
import org.springblade.finance.service.RedpacketService;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.finance.service.WalletService;
import org.springblade.finance.utils.MessageFactory;
import org.springblade.finance.utils.RedPackageUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.Redpacket;
import org.springblade.im.finance.entity.RedpacketHistory;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.mapper.RedpacketMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.mongo.model.document.MessageObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
@Slf4j
public class RedpacketServiceImpl extends ServiceImpl<RedpacketMapper, Redpacket> implements RedpacketService {

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletHistoryService walletHistoryService;

    @Autowired
    private IGroupClient groupClient;

    @Autowired
    private IFriendClient friendClient;

    @Autowired
    private RedpacketHistoryService redpacketHistoryService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private MessageFactory msgFactory;

    @Autowired
    private MongoTemplate mongoTemplate;
    @Autowired
    private RedPacketCacheManager redPacketCacheManager;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private TransactionTemplate transactionTemplate;

    /**
     * 检测红包有效性
     *
     * @param redPacketId
     * @return true 有效红包 false 无效红包
     */
    @Override
    public boolean checkRedPacket(long redPacketId) {
        Redpacket redpacket = getById(redPacketId);
        return redpacket != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "CreateRedPacket:", param = "#userId")
    public long createRedPacket(int redPacketCount, long userId, BigDecimal redPacketAmount, int destType, long destId, int redPacketType, String redPacketContent, String command, String limit) {
        BigDecimal useAmount = redPacketAmount;
        // 判断余额是否充足
        if (redPacketType == FinaceConstants.RED_PACKET_TYPE_RANDOM || redPacketType == FinaceConstants.RED_PACKET_TYPE_COMMAND) {
            // 随机金额
            if (!walletService.validateBalance(userId, redPacketAmount)) {
                return -1L;
            }
            if (redPacketType == FinaceConstants.RED_PACKET_TYPE_COMMAND) {
                redPacketContent = command;
            }
        }
        if (redPacketType == FinaceConstants.RED_PACKET_TYPE_AVG) {
            // 等额金额
            BigDecimal tempAmount = redPacketAmount.multiply(new BigDecimal(redPacketCount));
            useAmount = tempAmount;
            if (!walletService.validateBalance(userId, tempAmount)) {
                return -1L;
            }
        }

        // 更新wallet
        int row = walletService.updateWallet(userId, useAmount, -1, WalletAccountEnum.普通账户);
        if (row > 0) {
            // 保存到发红包记录
            Redpacket packet = new Redpacket();
            packet.setDestId(destId);
            packet.setUserId(userId);
            packet.setDestType(destType);
            packet.setRedPacketAmount(redPacketAmount);
            packet.setRedPacketCount(redPacketCount);
            packet.setRedPacketType(redPacketType);
            packet.setRedPacketContent(redPacketContent);
            packet.setStatus(1);
            packet.setSendTime(System.currentTimeMillis());
            packet.setCommand(command);
            packet.setLimituser(limit);
            this.save(packet);

            // 保存到交易记录
            WalletHistory walletHis = new WalletHistory();
            walletHis.setAmount(useAmount);
            walletHis.setDestId(packet.getDestId());
            walletHis.setDestType(packet.getDestType());
            walletHis.setMoneyDirect(-1);
            walletHis.setMoneyType(MoneyTypeEnum.FHB.getCode());
            walletHis.setOccurTime(System.currentTimeMillis());
            walletHis.setUserId(userId);
            walletHis.setExtendData(packet.getId().toString());
            walletHistoryService.save(walletHis);

            try {
                if (destType == IMConstants.MSG_FROM_GROUP && (redPacketType == FinaceConstants.RED_PACKET_TYPE_RANDOM
                        || redPacketType == FinaceConstants.RED_PACKET_TYPE_COMMAND)) {
                    // 如果是群的随机红包
                    List<Integer> list = RedPackageUtil.divide(redPacketAmount, redPacketCount);
                    if (list.isEmpty()) {
                        return -2;
                    }
                    BigDecimal b = BigDecimal.ZERO;
                    for (int i = 0; i < list.size(); i++) {
                        BigDecimal m = MoneyFormatUtils.div(new BigDecimal(list.get(i).toString()), new BigDecimal("100"), MoneyFormatUtils.MONEY_PRECISION);
                        b = b.add(m);
                        redPacketCacheManager.lpush(packet.getId(), m);
                        log.debug("第" + (i + 1) + "个红包：" + MoneyFormatUtils.toString(m));
                    }
                } else if (destType == IMConstants.MSG_FROM_GROUP && redPacketType == FinaceConstants.RED_PACKET_TYPE_AVG) {
                    // 如果是群的等额红包
                    for (int i = 0; i < redPacketCount; i++) {
                        redPacketCacheManager.lpush(packet.getId(), redPacketAmount);
                    }
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return 0L;
            }
            return packet.getId();

        }
        return 0L;
    }

    @Override
    @Transactional
    public int checkOpenLimit(long redPacketId, long userId) throws IOException {
        Redpacket packet = getById(redPacketId);
        if (packet == null) {
            return 1;
        }
        String limit = packet.getLimituser();
        if (StringUtils.isBlank(limit) || limit.equals("[]")) {
            return 0;
        }
        JSONArray ids = JSON.parseArray(limit);
        if (ids.size() <= 0) {
            return 0;
        }
        for (Object id : ids) {
            if (Long.parseLong(id.toString()) == userId) {
                return 0;
            }
        }
        return -1;
    }

    @Override
    public PgPage<Map<String, Object>> getGroupRedPacket(long userId, long groupId, Integer pageNo) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String, Object>> mapPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo, 20);
        List<Map<String, Object>> list = baseMapper.selectGroupRedPacket(groupId, mapPage);
		return PgPage.of(mapPage.setRecords(list));
    }

    /**
     * 打开红包
     *
     * @param redPacketId
     * @param user
     * @throws IOException
     */
    @Override
    @Transactional
	@RedisLock(value = "UpdateRedPacketLock:", param = "#redPacketId", type = LockType.REENTRANT)
    public String updateRedPacket(long redPacketId, String msgId, ImUser user) {
		Redpacket redPacket = getById(redPacketId);
		ImUser fromUser = PGTalkUserCache.getImUser(redPacket.getUserId());
		if (redPacket != null) {
			boolean sendNotice = false;
			try {
				// 还是群成员 发送退回通知  不是群成员忽略
				if (redPacket.getDestType() == IMConstants.MSG_FROM_GROUP && groupClient.isGroupMember(redPacket.getUserId(), redPacket.getDestId()).getData()) {
					sendNotice = true;
				} else if (redPacket.getDestType() == IMConstants.MSG_FROM_P2P && friendClient.isFriend(user.getId(), redPacket.getUserId()).getData()) {
					sendNotice = true;
				}
			} catch (Exception e) {
				log.error(e.getMessage());
			}
			// 个人红包
			if (redPacket.getDestType() == IMConstants.MSG_FROM_P2P) {
				if (!redPacket.getDestId().equals(user.getId())) {
					return null;
				}

				//更新余额+
				int rows = walletService.updateWallet(user.getId(), redPacket.getRedPacketAmount(), 1,WalletAccountEnum.普通账户);
				if (rows == 0) {
					new RuntimeException();
					return null;
				} else {
					//保存到交易记录
					WalletHistory walletHis = new WalletHistory();
					walletHis.setAmount(redPacket.getRedPacketAmount());
					walletHis.setDestId(redPacket.getUserId());
					walletHis.setDestType(redPacket.getDestType());
					walletHis.setMoneyDirect(1);
					walletHis.setMoneyType(MoneyTypeEnum.SHB.getCode());
					walletHis.setOccurTime(System.currentTimeMillis());
					walletHis.setUserId(user.getId());
					walletHis.setContent(fromUser.getName());
					walletHis.setRemark(fromUser.getName());
					walletHis.setExtendData(fromUser.getId().toString());
					walletHistoryService.save(walletHis);

					//保存到抢红包历史；
					RedpacketHistory history = new RedpacketHistory();
					history.setAmount(redPacket.getRedPacketAmount());
					history.setCreateTime(System.currentTimeMillis());
					history.setRedPacketId(redPacketId);
					history.setAssociateId(walletHis.getId());
					history.setUserId(user.getId());
					redpacketHistoryService.save(history);

					updateRedPacketStatus(redPacketId, 2, System.currentTimeMillis());
				}
				if (sendNotice) {
					//通知发红包人
					ImMessage msg = msgFactory.receiveRedPacketNotice(user, redPacketId, redPacket.getUserId(), redPacket.getDestType(), redPacket.getRedPacketContent(), fromUser, MoneyFormatUtils.toString(redPacket.getRedPacketAmount()));
					producerManger.sendForwardAndStoreMsg(msg, redPacket.getUserId());
				}

				if (StringUtils.isNotBlank(msgId)) {
					updateRedPacketStatus(user.getId(), msgId, redPacket, true);
				}

				return redPacket.getRedPacketAmount().toString();
			}

			// 群红包
			else if (redPacket.getDestType() == IMConstants.MSG_FROM_GROUP) {

				boolean falg = false;

				boolean isGroupMember = groupClient.isGroupMember(user.getId(), redPacket.getDestId()).getData();
				if (!isGroupMember) {
					return null;
				}
				String amount = redPacketCacheManager.rpop(redPacketId);
				if (amount != null) {

					//更新余额+
					int rows = walletService.updateWallet(user.getId(), new BigDecimal(amount), 1,WalletAccountEnum.普通账户);
					if (rows == 0) {
						new RuntimeException();
						return null;
					} else {
						//保存到交易记录
						WalletHistory walletHis = new WalletHistory();
						walletHis.setAmount(new BigDecimal(amount));
						walletHis.setDestId(redPacket.getDestId());
						walletHis.setDestType(redPacket.getDestType());
						walletHis.setMoneyDirect(1);
						walletHis.setMoneyType(MoneyTypeEnum.SHB.getCode());
						walletHis.setOccurTime(System.currentTimeMillis());
						walletHis.setUserId(user.getId());
						walletHis.setContent(fromUser.getName());
						walletHis.setRemark(fromUser.getName());
						walletHis.setExtendData(fromUser.getId().toString());
						walletHistoryService.save(walletHis);

						//保存到抢红包历史
						RedpacketHistory history = new RedpacketHistory();
						history.setAmount(new BigDecimal(amount));
						history.setCreateTime(System.currentTimeMillis());
						history.setRedPacketId(redPacketId);
						history.setAssociateId(walletHis.getId());
						history.setUserId(user.getId());
						redpacketHistoryService.save(history);
					}

					if (sendNotice) {
						//通知发红包人
						ImMessage msg = msgFactory.receiveRedPacketNotice(user, redPacket.getId(), redPacket.getDestId(), redPacket.getDestType(), redPacket.getRedPacketContent(), fromUser, amount);
						producerManger.sendForwardAndStoreMsg(msg, redPacket.getUserId());
						if (!Objects.equals(user.getId(), redPacket.getUserId())) {
							producerManger.sendForwardAndStoreMsg(msg, user.getId());
						}
					}
					long len = redPacketCacheManager.llen(redPacketId);
					if (len == 0) {
						updateRedPacketStatus(redPacketId, 2, System.currentTimeMillis());
						if (sendNotice) {
							//通知发红包人抢光
							ImMessage finishedMsg = msgFactory.receiveRedFinishedNotice(redPacket.getId(), user.getId(), redPacket.getDestId(), redPacket.getDestType(), System.currentTimeMillis() - redPacket.getSendTime() + "", user);
							producerManger.sendForwardAndStoreMsg(finishedMsg, redPacket.getUserId());
							falg = true;
						}
						// 通知群用户口令红包发送抢光通知
						if (redPacket.getRedPacketType() == FinaceConstants.RED_PACKET_TYPE_COMMAND) {
							//通知发红包人
							ImMessage msgCommand = msgFactory.commandRedPacketNotice(redPacket.getId(), user.getId(), redPacket.getDestId(), redPacket.getDestType(), redPacket.getRedPacketContent(), user);
							producerManger.sendForwardAndStoreMsg(msgCommand, redPacket.getDestId(), IMConstants.MSG_FROM_GROUP);
						}
					}

					if (StringUtils.isNotBlank(msgId)) {
						updateRedPacketStatus(user.getId(), msgId, redPacket, falg);
					}

					return amount;
				}
			}
		}
		return null;
    }

    private boolean updateRedPacketStatus(Long redPacketId, Integer status, Long finishTime) {
        int count = baseMapper.update(new Redpacket().setStatus(status).setFinishTime(finishTime), new QueryWrapper<>(new Redpacket().setId(redPacketId)));
        return count > 0;
    }

    private List<Redpacket> getRedpacketList(int status, Long sendTime) {
        return baseMapper.selectRedpacketList(status, sendTime);
    }


    /**
     * 刷新红包领取状态
     *
     * @param userId
     * @param msgId
     * @param redPacket
     * @param isFinish
     */
    public void updateRedPacketStatus(Long userId, String msgId, Redpacket redPacket, boolean isFinish) {
        Query query = Query.query(Criteria.where("msgId").is(msgId)
                .and("fromId").is(redPacket.getUserId()).and("destId").is(redPacket.getDestId())
                .and("fromType").is(redPacket.getDestType()).and("messageType").is(IMConstants.MSG_TYPE_RED_PACKET));
        if (!isFinish) {
            query.addCriteria(Criteria.where("belongUserId").is(userId));
        }
        MessageObject messageObject = mongoTemplate.findOne(query, MessageObject.class);
        if (Objects.nonNull(messageObject)) {
            String extra;
            if (StringUtils.isNotBlank(messageObject.getExtra())) {
                JSONObject jsonObject = JSONObject.parseObject(messageObject.getExtra());
                jsonObject.put("isRedPacketOpen", "1");
                extra = jsonObject.toJSONString();
            } else {
                Map<String, String> params = Maps.newHashMap();
                params.put("isRedPacketOpen", "1");
                extra = Func.toJson(params);
            }
            mongoTemplate.updateMulti(query, Update.update("extra", extra), MessageObject.class);
        }
    }

    @Override
    public HashMap<String, Object> getRedPacketOpenStatus(long userId, long redPacketId) {
        HashMap<String, Object> userPacket = new HashMap<>();
        userPacket.put("userId", userId);
        userPacket.put("redPacketId", redPacketId);
        userPacket.put("status", 0);
		Redpacket redPacket = this.getById(redPacketId);
		if (Func.isNotEmpty(redPacket)) {
			userPacket.put("status", redPacket.getStatus());
			return userPacket;
		}
		RedpacketHistory history = redpacketHistoryService.getRedpacketHistory(redPacketId, userId);
		if (history != null) {
            userPacket.put("status", 1);
		}
        return userPacket;
    }

    @Override
    public List<Map<String, Object>> getCommandRedpacket(long userId, long destId, int destType) throws IOException {
        List<Map<String, Object>> redpackList = new ArrayList<>();
        String sql = "";
        long whereDestId = 0L;
        long whereUserId = 0L;
        if (destType == IMConstants.MSG_FROM_P2P) {
            whereDestId = userId;
            whereUserId = destId;
        } else if (destType == IMConstants.MSG_FROM_GROUP) {
            whereDestId = destId;
        }
        redpackList = baseMapper.selectCommonRedpacket(userId, whereDestId, whereUserId, destType);
        return redpackList;
    }

	@Override
	@Transactional
    public void checkAndReturnRed(Integer redPacketTimeOut) {
        Long nowTime = System.currentTimeMillis();
        List<Redpacket> redList = getRedpacketList(1, nowTime - redPacketTimeOut);
        if (redList != null) {
            for (Redpacket redPacket : redList) {
                long userId = redPacket.getUserId();
                BigDecimal amount = redPacket.getRedPacketAmount();
                long sendTime = redPacket.getSendTime();
                long id = redPacket.getId();
                int redPacketType = redPacket.getRedPacketType();
                if (System.currentTimeMillis() - sendTime > redPacketTimeOut) {
                    try {
                        //打开剩余的红包
                        String key = "redpacket_" + redPacket.getId();
                        BigDecimal lastAmount = new BigDecimal("0.00");

                        //群红包就去查redis剩余
                        if (redPacket.getDestType() == IMConstants.MSG_FROM_GROUP) {
                            while (bladeStringRedis.lLen(key) > 0) {
                                lastAmount = lastAmount.add(new BigDecimal(bladeStringRedis.<String>rPop(key)));
                            }
                        }

                        //个人红包去查数据库剩余
                        if (redPacket.getDestType() == IMConstants.MSG_FROM_P2P) {
                            lastAmount = redPacket.getRedPacketAmount();
                        }
                        if (lastAmount.compareTo(new BigDecimal("0.00")) == 0) {
                            //	缓存中没有红包时候 查询数据库 已开启红包金额
                            List<RedpacketHistory> redRecordList = redpacketHistoryService.getRedpacketHistory(id);
                            BigDecimal opneAmount = new BigDecimal("0.00");
                            BigDecimal totalAmount = new BigDecimal("0.00");
                            for (RedpacketHistory redRecord : redRecordList) {
                                opneAmount = opneAmount.add(redRecord.getAmount());
                            }
                            if (redPacketType == FinaceConstants.RED_PACKET_TYPE_RANDOM || redPacketType == FinaceConstants.RED_PACKET_TYPE_COMMAND) {
                                // 随机金额
                                totalAmount = amount;
                            }
                            if (redPacketType == FinaceConstants.RED_PACKET_TYPE_AVG) {
                                // 等额金额
                                totalAmount = amount.multiply(new BigDecimal(redPacket.getRedPacketCount()));
                            }
                            log.info("数据库查询红包总额：" + totalAmount);
                            log.info("数据库查询红包开启金额：" + opneAmount);
                            lastAmount = totalAmount.subtract(opneAmount).setScale(2);
                        }
                        log.info("红包ID：" + id);
                        log.info("红包返还金额：" + lastAmount);
                        // 更新红包状态
                        boolean success = false;
                        if (lastAmount.compareTo(new BigDecimal("0.00")) > 0) {
                            success = updateRedPacketStatus(id, 3, nowTime);
                        } else {
                            log.info("没有剩余金额，标记红包开启完成");
                            success = updateRedPacketStatus(id, 2, nowTime);
                            continue;
                        }
                        //	更新返还状态
                        if (success) {
                            // 保存到交易记录
                            WalletHistory history = new WalletHistory();
                            history.setAmount(lastAmount);
                            history.setDestId(redPacket.getDestId());
                            history.setMoneyDirect(1);
                            history.setDestType(redPacket.getDestType());
                            history.setMoneyType(MoneyTypeEnum.HBTH.getCode());
                            history.setOccurTime(System.currentTimeMillis());
                            history.setUserId(userId);
                            history.setExtendData(String.valueOf(id));
                            walletHistoryService.save(history);

                            //修改余额
                            int rows = walletService.updateWallet(userId, lastAmount, 1,WalletAccountEnum.普通账户);
                            if (rows == 0) {
                                new RuntimeException();
                            }
                            boolean sendNotice = false;
                            try {
                                // 还是群成员 发送退回通知  不是群成员忽略
                                if (redPacket.getDestType() == 2 && groupClient.isGroupMember(userId, redPacket.getDestId()).getData()) {
                                    sendNotice = true;
                                } else if (redPacket.getDestType() == 1 && friendClient.isFriend(userId, redPacket.getDestId()).getData()) {
                                    sendNotice = true;
                                }
                            } catch (Exception e) {
                                // TODO: handle exception
                                e.printStackTrace();
                                log.error("===========================发送返还通知失败", e);
                            }
                            if (sendNotice) {
                                // 通知红包发起人，钱已经退回
                                String fromName = redPacket.getDestId().toString();
                                String imageIconUrl = "";
                                if (redPacket.getDestType() == IMConstants.MSG_FROM_GROUP) {
                                    Map<String, Object> group = groupClient.getGroupInfo(redPacket.getUserId(), redPacket.getDestId()).getData();
                                    if (group != null) {
                                        fromName = group.get("name") != null ? group.get("name").toString() : "";
                                        imageIconUrl = group.get("headUrl") != null ? group.get("headUrl").toString() : "";
                                    }
                                } else if (redPacket.getDestType() == IMConstants.MSG_FROM_P2P) {
                                    ImUser user = PGTalkUserCache.getImUser(redPacket.getDestId());
                                    if (user != null) {
                                        fromName = user.getNickName();
                                        imageIconUrl = user.getHeadUrl();
                                    }
                                }
                                ImMessage message = msgFactory.redPacketBackNotice(redPacket, lastAmount, fromName, imageIconUrl);
                                producerManger.sendForwardAndStoreMsg(message, userId);
                            }

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        log.error("处理红包退回失败：" + e.getMessage(), e);
                    }
                }

            }
        }
    }

	/**
	 * 過年紅包清零
	 */
	@Override
	public void newYearRedEnvelopesClear() {
		List<Wallet> list = walletService.lambdaQuery().gt(Wallet::getPtMoney, BigDecimal.ZERO).orderByAsc(Wallet::getUserId).list();
		list.stream().forEach(wallet -> {
			BigDecimal ptMoney = wallet.getPtMoney();
			Long userId = wallet.getUserId();
			transactionTemplate.execute(new TransactionCallbackWithoutResult() {
				@Override
				protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
					int updateWallet = walletService.updateWallet(userId, ptMoney, -1, WalletAccountEnum.PT账户);
					if (updateWallet > 0) {
						WalletHistory fromWalletHis = new WalletHistory();
						fromWalletHis.setAmount(ptMoney);
						fromWalletHis.setDestId(userId);
						fromWalletHis.setDestType(IMConstants.MSG_FROM_P2P);
						fromWalletHis.setMoneyDirect(-1);
						fromWalletHis.setMoneyType(MoneyTypeEnum.PT活動清零.getCode());
						fromWalletHis.setOccurTime(System.currentTimeMillis());
						fromWalletHis.setUserId(userId);
						fromWalletHis.setContent("活動逾期,PT歸零失效");
						String fromRemark = "活動逾期,扣除PT點數: %s";
						fromWalletHis.setRemark(String.format(fromRemark, MoneyFormatUtils.toString(ptMoney)));
						fromWalletHis.setWalletType(WalletAccountEnum.PT账户.getCode());
						walletHistoryService.save(fromWalletHis);
					}
				}
			});
		});
	}
}
