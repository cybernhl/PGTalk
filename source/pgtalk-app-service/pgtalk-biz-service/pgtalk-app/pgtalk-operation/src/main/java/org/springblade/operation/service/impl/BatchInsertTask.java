package org.springblade.operation.service.impl;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springblade.im.operation.entity.NoticeUser;
import org.springblade.operation.service.NoticeUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 批量插入
 *
 * @author Tyd
 * @date 2020/08/18 16:15
 */
@Slf4j
@Service
public class BatchInsertTask {

    @Autowired
    private NoticeUserService noticeUserService;

    public void batchInsert(Long userId, List<Long> list, int batchNum) throws InterruptedException {
        int listSize = list.size();
        int runSize = (listSize/batchNum)+1;
        List<Long> newlist = null;
        ExecutorService executor = Executors.newFixedThreadPool(runSize);
        //创建两个个计数器
        CountDownLatch begin = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(runSize);
        //循环创建线程
        for (int i = 0; i < runSize ; i++) {
            //计算每个线程执行的数据
            if((i+1)==runSize){
                int startIndex = (i*batchNum);
                int endIndex = list.size();
                newlist= list.subList(startIndex, endIndex);
            }else{
                int startIndex = (i*batchNum);
                int endIndex = (i+1)*batchNum;
                newlist= list.subList(startIndex, endIndex);
            }
            InsertTask insertTask = new InsertTask(userId, newlist, begin, end);
            executor.execute(insertTask);
        }

        begin.countDown();
        end.await();

        //执行完关闭线程池
        executor.shutdown();
    }

    class InsertTask implements Runnable {
        private Long userId;
        private List<Long> list;
        private CountDownLatch begin;
        private CountDownLatch end;

        public InsertTask(Long userId, List<Long> list, CountDownLatch begin, CountDownLatch end) {
            this.userId = userId;
            this.list = list;
            this.begin = begin;
            this.end = end;
        }

        @Override
        public void run() {
            try {
                List<NoticeUser> noticeUserList = Lists.newArrayList();
                LocalDateTime now = LocalDateTime.now();
                NoticeUser noticeUser = null;
                for (Long announcementId : list) {
                    noticeUser = new NoticeUser();
                    noticeUser.setNoticeId(announcementId);
                    noticeUser.setReadFlag(1);
                    noticeUser.setUserId(userId);
                    noticeUser.setCreateTime(now);
                    noticeUser.setUpdateTime(now);
                    noticeUserList.add(noticeUser);
                }
                noticeUserService.saveBatch(noticeUserList);
                log.info("{}插入数据操作完成", Thread.currentThread().getName());
                begin.await();
            } catch (InterruptedException e) {
                log.error("批量插入线程异常：{}", e.getMessage(), e);
            } finally {
                // 发出线程任务完成的信号
                end.countDown();
            }
        }
    }


}
