package com.tomato.tomatoadmin.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.ConsumerAwareListenerErrorHandler;

/**
 * @ClassName: KafkaInitialConfiguration
 * @Author: wujs
 * @Time: 2022/1/23 16:34
 */
@Configuration
public class KafkaInitialConfiguration {
    // 创建一个名为transferTopic的Topic并设置分区数为8，分区副本数为2
    @Bean
    public NewTopic initialTopic() {
        return new NewTopic("transferTopic1", 8, (short) 1);
    }

    @Bean
    public NewTopic initialTopic2() {
        return new NewTopic("productCreateTopic", 8, (short) 1);
    }

    // 如果要修改分区数，只需修改配置值重启项目即可
    // 修改分区数并不会导致数据的丢失，但是分区数只能增大不能减小
    @Bean
    public NewTopic updateTopic() {
        return new NewTopic("transferTopic1", 10, (short) 1);
    }


    @Bean
    public ConsumerAwareListenerErrorHandler consumerAwareErrorHandler() {
        return (message, exception, consumer) -> {
            System.out.println("消费异常：" + message.getPayload());
            return null;
        };
    }
}

