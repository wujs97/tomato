package com.tomato.tomatoadmin.controller;

import com.tomato.common.annotation.LoginUser;
import com.tomato.common.api.CommonResult;
import com.tomato.tomatoadmin.service.SysDataService;
import com.tomato.tomatobean.entity.LoginUserInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.concurrent.ListenableFutureCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @ClassName: KafkaController
 * @Author: wujs
 * @Time: 2022/1/23 16:38
 */

@RestController
@RequestMapping("/kafka")
public class KafkaController {
	Logger logger = LoggerFactory.getLogger(KafkaController.class);

	@Autowired
	private SysDataService sysDataService;
	@Autowired
	private KafkaTemplate<String, Object> kafkaTemplate;

	//
	@RequestMapping("/test-easy")
	@Transactional
	public CommonResult<String> sendMessage1(@LoginUser LoginUserInfo user) {
		for (int i = 0; i <= 100; i++) {
			kafkaTemplate.send("transferTopic1", user.toString());
		}

		return CommonResult.success("操作成功");
	}

	/**
	 * @param user
	 * @return com.tomato.common.api.CommonResult<java.lang.String>
	 * @description: 远程接口调用测试
	 * @author wujs
	 * @date 2022/1/24 21:54
	 */
	@RequestMapping("/test-remote-call")
	public CommonResult<String> remoteCall(@LoginUser LoginUserInfo user) {

		sysDataService.remoteCall(user);

		return CommonResult.success("remote-call  success");
	}

	//带回调的生产者
	//kafkaTemplate提供了一个回调方法addCallback，我们可以在回调方法中监控消息是否发送成功 或 失败时做补偿处理，有两种写法，
	@RequestMapping("/test-callback")
	public CommonResult<String> sendMessage2(@LoginUser LoginUserInfo user) {
		String ms = "";
		kafkaTemplate.send("transferTopic1", user.toString()).addCallback(success -> {
			// 消息发送到的topic
			String topic = success.getRecordMetadata().topic();
			// 消息发送到的分区
			int partition = success.getRecordMetadata().partition();
			// 消息在分区内的offset
			long offset = success.getRecordMetadata().offset();
			System.out.println("发送消息成功:" + topic + "-" + partition + "-" + offset);
		}, failure -> {
			System.out.println("发送消息失败:" + failure.getMessage());
		});
		return CommonResult.success("操作成功");
	}

	@RequestMapping("/test-callback2")
	@Transactional
	public CommonResult<String> sendMessage3(@LoginUser LoginUserInfo user) {
		kafkaTemplate.send("transferTopic1", user.toString()).addCallback(new ListenableFutureCallback<SendResult<String, Object>>() {
			@Override
			public void onFailure(Throwable ex) {
				System.out.println("发送消息失败：" + ex.getMessage());
			}

			@Override
			public void onSuccess(SendResult<String, Object> result) {
				System.out.println("发送消息成功：" + result.getRecordMetadata().topic() + "-"
						+ result.getRecordMetadata().partition() + "-" + result.getRecordMetadata().offset());
			}
		});
		return CommonResult.success("操作成功");
	}

	@GetMapping("/test-transaction")
	public void sendMessage7() {
		// 声明事务：后面报错消息不会发出去
		kafkaTemplate.executeInTransaction(operations -> {
			operations.send("transferTopic1", "test executeInTransaction");
			throw new RuntimeException("fail");
		});
		// 不声明事务：后面报错但前面消息已经发送成功了
		kafkaTemplate.send("transferTopic1", "test executeInTransaction");
		throw new RuntimeException("fail");
	}
}
