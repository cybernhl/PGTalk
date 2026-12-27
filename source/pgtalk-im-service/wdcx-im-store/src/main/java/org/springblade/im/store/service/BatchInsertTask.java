package org.springblade.im.store.service;

import lombok.extern.slf4j.Slf4j;
import org.springblade.im.store.document.MessageObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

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
	private MongoTemplate mongoTemplate;

	public void batchInsert(List<MessageObject> list, int batchNum) throws InterruptedException {
		int listSize = list.size();
		int runSize = (listSize / batchNum) + 1;
		List<MessageObject> newlist = null;
		ExecutorService executor = Executors.newFixedThreadPool(runSize);
		//创建两个个计数器
		CountDownLatch begin = new CountDownLatch(1);
		CountDownLatch end = new CountDownLatch(runSize);
		//循环创建线程
		for (int i = 0; i < runSize; i++) {
			//计算每个线程执行的数据
			if ((i + 1) == runSize) {
				int startIndex = (i * batchNum);
				int endIndex = list.size();
				newlist = list.subList(startIndex, endIndex);
			} else {
				int startIndex = (i * batchNum);
				int endIndex = (i + 1) * batchNum;
				newlist = list.subList(startIndex, endIndex);
			}
			InsertTask insertTask = new InsertTask(newlist, begin, end);
			executor.execute(insertTask);
		}

		begin.countDown();
		end.await();

		//执行完关闭线程池
		executor.shutdown();
	}

	class InsertTask implements Runnable {
		private List<MessageObject> list;
		private CountDownLatch begin;
		private CountDownLatch end;

		public InsertTask(List<MessageObject> list, CountDownLatch begin, CountDownLatch end) {
			this.list = list;
			this.begin = begin;
			this.end = end;
		}

		@Override
		public void run() {
			try {
				mongoTemplate.insertAll(list);
				log.info("{}插入数据操作完成", Thread.currentThread().getName());
				begin.await();
			} catch (DuplicateKeyException e) {
				log.error("批量插入异常：{}", e.getMessage(), e);
			} catch (InterruptedException e) {
				log.error("批量插入线程异常：{}", e.getMessage(), e);
			} finally {
				// 发出线程任务完成的信号
				end.countDown();
			}
		}
	}


}
