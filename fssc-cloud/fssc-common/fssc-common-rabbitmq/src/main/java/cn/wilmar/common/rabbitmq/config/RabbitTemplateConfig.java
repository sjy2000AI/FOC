package cn.wilmar.common.rabbitmq.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.TimeZone;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: RabbitTemplate配置类
 * @date 2024/3/21 17:28
 */
@Configuration
public class RabbitTemplateConfig {

    @Bean
    @Scope("prototype")
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：yml需要配置 publisher-returns: true
         */
        template.setMandatory(true);

        // 设置东八区时区
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        //设置消息转换为JSON格式
        template.setMessageConverter(converter);
        return template;
    }
}
