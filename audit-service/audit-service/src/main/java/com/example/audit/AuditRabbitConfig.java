package com.example.audit;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AuditRabbitConfig {

    @Bean
    public TopicExchange orderExchange () {
        return new TopicExchange("order.events", true, false);
    }
    
    @Bean
    public Queue auditQueue (){
        return QueueBuilder.durable("audit.queue").build();
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, TopicExchange exchange){
        return BindingBuilder
        .bind(auditQueue)
        .to(exchange)
        .with("order.*");
    }
}
