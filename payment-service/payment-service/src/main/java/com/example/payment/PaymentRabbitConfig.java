package com.example.payment;



import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentRabbitConfig {

    public static final String ORDER_EXCHANGE = "order.events";
    public static final String PAYMENT_QUEUE = "payment.queue";
    public static final String PAYMENT_DLX = "payment.dlx";
    public static final String PAYMENT_DLQ = "payment.dlq";

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(ORDER_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange paymentDLX() {
        return new TopicExchange(PAYMENT_DLX, true, false);
    }

    @Bean
    public Queue paymentQueue() {
        return QueueBuilder.durable(PAYMENT_QUEUE)
                .withArgument("x-dead-letter-exchange", PAYMENT_DLX)
                .withArgument("x-dead-letter-routing-key", "payment.failed")
                .build();
    }

    @Bean
    public Queue paymentDLQ() {
        return QueueBuilder.durable(PAYMENT_DLQ).build();
    }

    @Bean
    public Binding paymentBinding() {
        return BindingBuilder
                .bind(paymentQueue())
                .to(orderExchange())
                .with("order.created");
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder
                .bind(paymentDLQ())
                .to(paymentDLX())
                .with("payment.failed");
    }

         @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter jsonMessageConverter
    ) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }

        @Bean(name = "manualAckContainerFactory")
    public SimpleRabbitListenerContainerFactory manualAckContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter jsonMessageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);

        return factory;
    }

    // make retry stages queue 

    // create payment retry 5s queue
    // with time to live (ttl) 5 second
    // message that in this queue after 5 second, will send to order event again with routing key payment process
    // then paymentProcessBinding method will pick and sent the message again to be requeue on payment.queue
    @Bean
    public Queue paymentRetry5sQueue() {
        return QueueBuilder.durable("payment.retry.5s.queue")
            .ttl(5_000)
            .deadLetterExchange("order.events")
            .deadLetterRoutingKey("payment.process")
            .build();
    }

    @Bean
    public Binding paymentRetry5sBinding() {
        return BindingBuilder
            .bind(paymentRetry5sQueue())
            .to(paymentDLX())
            .with("payment.retry.5s");
    }

    @Bean
    public Queue paymentRetry30sQueue() {
        return QueueBuilder.durable("payment.retry.30s.queue")
            .ttl(30_000)
            .deadLetterExchange("order.events")
            .deadLetterRoutingKey("payment.process")
            .build();
    }

    @Bean
    public Binding paymentRetry30sBinding() {
        return BindingBuilder
            .bind(paymentRetry30sQueue())
            .to(paymentDLX())
            .with("payment.retry.30s");
    }

    @Bean
    public Queue paymentRetry5mQueue() {
        return QueueBuilder.durable("payment.retry.5m.queue")
            .ttl(60_000)// 300_000
            .deadLetterExchange("order.events")
            .deadLetterRoutingKey("payment.process")
            .build();
    }

    @Bean
    public Binding paymentRetry5mBinding() {
        return BindingBuilder
            .bind(paymentRetry5mQueue())
            .to(paymentDLX())
            .with("payment.retry.5m");
    }

    //this binding that makes retry possible 
    // this find on order exchange with routing key payment process
    // if exists sent them into payment queue ( fire the retry)
    @Bean 
    public Binding paymentProcessBinding() {
        return BindingBuilder
            .bind(paymentQueue())
            .to(orderExchange())
            .with("payment.process");
    }



    
}

