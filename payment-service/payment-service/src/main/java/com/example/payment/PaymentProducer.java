package com.example.payment;

import java.util.Random;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentProducer {

    private static final String[] METHODS = {"CREDIT_CARD", "VA", "QRIS", "OVO", "GOPAY", "DANA"};
    private static final Random RANDOM = new Random();
    
    private final RabbitTemplate rabbitTemplate;

    public PaymentProducer(RabbitTemplate rabbitTemplate){
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderPaid(Long orderId) {
        System.out.println("Processing Order Paid for order "+orderId);
        OrderPaidEvent paidEvent =  new OrderPaidEvent();
        paidEvent.setOrderId(orderId);
        paidEvent.setPaymentId("p_"+orderId);
        paidEvent.setEventType("ORDER_PAID");
        paidEvent.setMethod(randomPaymentMethod());

        rabbitTemplate.convertAndSend(
            "order.events",
            "order.paid",
            paidEvent
        );
        System.out.println("Success publish order paid with payment_id "+paidEvent.getPaymentId());
    }
    
    private static String randomPaymentMethod() {
        int index = RANDOM.nextInt(METHODS.length);
        return METHODS[index];
    }


}
