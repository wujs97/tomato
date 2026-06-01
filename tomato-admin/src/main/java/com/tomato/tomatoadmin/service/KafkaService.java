package com.tomato.tomatoadmin.service;

import com.tomato.tomatobean.entity.dto.SysDataDto;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.PartitionOffset;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.stereotype.Component;

/**
 * @ClassName: KafkaService
 * @Author: wujs
 * @Time: 2022/1/23 16:42
 */
@Component
public class KafkaService {
	// 消费监听
 /*   @KafkaListener(topics = {"transferTopic2"})
    public void onMessage1(ConsumerRecord<?, ?> record){
        SysDataDto sysDataDto = (SysDataDto) record.value();

        System.out.println("消息消费："+record.topic()+"-"+record.partition()+"-"+record.value());
    }*/


	/**
	 * @Title 指定topic、partition、offset消费
	 * @Description 同时监听topic1和topic2，监听topic1的0号分区、topic2的 "0号和1号" 分区，指向1号分区的offset初始值为8
	 **/
   /* @KafkaListener(id = "consumer1",groupId = "felix-group",containerFactory = "filterContainerFactory",topicPartitions = {
            @TopicPartition(topic = "transferTopic1", partitions = { "0" }),
            @TopicPartition(topic = "transferTopic2", partitions = "0", partitionOffsets = @PartitionOffset(partition = "1", initialOffset = "8"))
    })
    public void onMessage2(ConsumerRecord<?, ?> record) {
        System.out.println("topic:"+record.topic()+"|partition:"+record.partition()+"|offset:"+record.offset()+"|value:"+record.value());
    }*/

    /*// 将这个异常处理器的BeanName放到@KafkaListener注解的errorHandler属性里面
    @KafkaListener(topics = {"transferTopic1"},errorHandler = "consumerAwareErrorHandler")
    public void onMessage4(ConsumerRecord<?, ?> record) throws Exception {
        throw new Exception("简单消费-模拟异常");
    }
    // 批量消费也一样，异常处理器的message.getPayload()也可以拿到各条消息的信息
    @KafkaListener(topics = "transferTopic1",errorHandler="consumerAwareErrorHandler")
    public void onMessage5(List<ConsumerRecord<?, ?>> records) throws Exception {
        System.out.println("批量消费一次...");
        throw new Exception("批量消费-模拟异常");
    }*/

/*    // 消息过滤监听
    @KafkaListener(topics = {"transferTopic1"},containerFactory = "filterContainerFactory")
    public void onMessage6(ConsumerRecord<?, ?> record) {
        System.out.println(record.value());
    }*/

}
