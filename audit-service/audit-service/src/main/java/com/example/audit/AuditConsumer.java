package com.example.audit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class AuditConsumer {
    
    @RabbitListener(
        queues = "audit.queue")
    public void audit(OrderEvent event){
        System.out.println("Audit log: "+ event.getEventType()+" order id: "+event.getOrderId());
    }

}
