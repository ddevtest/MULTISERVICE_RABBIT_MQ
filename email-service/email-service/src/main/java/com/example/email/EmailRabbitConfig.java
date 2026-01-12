package com.example.email;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmailRabbitConfig {

    @Bean
    public TopicExchange orderExchange () {
        return new TopicExchange("order.events", true, false);
    }
    
    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable("email.queue").build();
    }
    
    @Bean
    public Binding emailBinding(Queue emailQueue, TopicExchange exchange){
        return BindingBuilder
        .bind(emailQueue)
        .to(exchange)
        .with("order.paid");
    }
}
