package com.example.order;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.order.event.OrderEvent;

@Service
public class OrderEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public OrderEventProducer(RabbitTemplate rabbitTemplate){
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderCreated(Long orderId) {
        OrderEvent event = new OrderEvent();
        event.setOrderId(orderId);
        event.setEventType("ORDER_CREATED");
        
        // can set the event payload later on 
        rabbitTemplate.convertAndSend(
            "order.events",
            "order.created",
            event
        );
    }
}
