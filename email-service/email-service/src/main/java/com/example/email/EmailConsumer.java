package com.example.email;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EmailConsumer {
    
    @RabbitListener(
        queues = "email.queue")
    public void handleEmail(OrderPaidEvent paidOrder) {
        System.out.println("Sending email for paid order "+paidOrder.getPaymentId());
    }
}
