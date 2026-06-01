package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tomato.common.api.HttpSendResult;
import com.tomato.common.utils.DingMsgUtil;
import com.tomato.tomatoadmin.mapper.SysDataMapper;
import com.tomato.tomatoadmin.microservice.consumer.TransferService;
import com.tomato.tomatobean.entity.LoginUserInfo;
import com.tomato.tomatobean.entity.SysData;
import com.tomato.tomatobean.entity.dto.SysDataDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.support.KafkaUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2022-01-24
 */
@Service
public class SysDataService extends ServiceImpl<SysDataMapper, SysData> {
	Logger logger = LoggerFactory.getLogger(SysDataService.class);

	@Autowired
	private TransferService transferService;

	@Autowired
	private KafkaTemplate<String, SysDataDto> kafkaTemplateSysData;

	@Autowired
	private SysDataMapper sysDataMapper;

	@Autowired
	private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

	@Autowired
	private DingMsgUtil dingMsgUtil;

	@Async
	public void remoteCall(LoginUserInfo user) {

		long time = new Date().getTime();
		SysData data = sysDataMapper.selectOne(new QueryWrapper<SysData>().last(" order by id desc limit 1"));
		if (null == data) {
			data = new SysData();
			data.setId(0);
		}
		for (int i = data.getId() + 1; i <= data.getId() + 100; i++) {
			SysDataDto sysData = new SysDataDto();
			sysData.setId(i);
			sysData.setContent("这是内容：" + i);
			sysData.setCreateTime(new Date());
			sysData.setCreateUserId(Integer.parseInt(user.getId().toString()));
			sysData.setCreateUserName(user.getReal_name());
			sysData.setNumber((int) ((Math.random() * 9 + 1) * 100000));
			//往kafka中加入消息
			kafkaTemplateSysData.send("transferTopic1", sysData);
		}
		Date date = new Date();
		long endTime = date.getTime();
		logger.info("处理完成，用时:" + (endTime - time));
		logger.info("group_id:" + KafkaUtils.getConsumerGroupId());

	}

	/***
	 * @Description: 处理消息
	 * @Author: wujs
	 * @Date: 2022-1-25 16:01
	 */
/*	@KafkaListener(topics = {"transferTopic1"},
			id = "transfer-topic-id",
			idIsGroup = false,
			containerFactory = "delayContainerFactory")*/
	public void sysDataConsumerListener(SysDataDto sysDataDto) {

		sysDataDto.setRecTime(new Date());
		HttpSendResult<Map<String, String>> result = new HttpSendResult<>();
		try {
			result = transferService.simulationRec(sysDataDto);

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("暂停消费:transferTopic1");
			//暂停消费
			sysDataConsumerListenerStop();
			//发送钉钉消息,告知管理员远程接口出现问题
			dingMsgUtil.sendMsg("SysData数据推送失败,请检查tomato-transfer服务是否正常;失败数据详情" + sysDataDto.toString());
			return;
		}
		if (result.getCode() != 200) {
			//TODO 再次消费消息,定时任务扫描 或者手动开启消费
			logger.error("暂停消费:transferTopic1");
			//暂停消费
			sysDataConsumerListenerStop();
			//发送钉钉消息,告知管理员远程接口出现问题
			dingMsgUtil.sendMsg("SysData数据推送失败,请检查第三方接口是否可以正常连接;失败数据详情" + sysDataDto.toString());
			return;
		}
		SysData sysData = new SysData();
		if (result.isSuccess()) {
			BeanUtils.copyProperties(sysDataDto, sysData);
			sysData.setRecStatus(0);//0 成功 1、失败
			sysData.setRecResult(result.getData().get("result"));
		} else {
			BeanUtils.copyProperties(sysDataDto, sysData);
			sysData.setRecStatus(1);//0 成功 1、失败
			sysData.setRecResult(result.getData().get("result"));
		}
		sysDataMapper.insert(sysData);
	}

	/**
	 * @param
	 * @return void
	 * @description: 暂停消息消费
	 * @author wujs
	 * @date 2022/1/25 22:41
	 */
	private void sysDataConsumerListenerStop() {
		logger.info("group_id:" + KafkaUtils.getConsumerGroupId());
		MessageListenerContainer listenerContainer = kafkaListenerEndpointRegistry.getListenerContainer("transfer-topic-id");
		logger.error("暂停消费:transferTopic1");
		listenerContainer.stop();
	}

	/**
	 * @param
	 * @return void
	 * @description: 重新开启消息消费
	 * @author wujs
	 * @date 2022/1/25 22:43
	 */
	public void sysDataConsumerListenerStart() {
		logger.info("group_id:" + KafkaUtils.getConsumerGroupId());
		MessageListenerContainer listenerContainer = kafkaListenerEndpointRegistry.getListenerContainer("transfer-topic-id");
		listenerContainer.start();
		logger.info("继续消费:transferTopic1");
	}
}
