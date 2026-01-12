package com.example.order;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/orders")
public class OrderController {
    
    private final OrderEventProducer producer;

    private OrderController (OrderEventProducer producer){
        this.producer = producer ;
    }

    @PostMapping
    public ResponseEntity<String> postMethodName(@RequestBody String entity) {
        try {
            Long orderId = System.currentTimeMillis();
            System.out.println("order post just get hit");
            
            producer.publishOrderCreated(orderId); // turn this on
            return ResponseEntity.ok("Order created order id: "+orderId);
        } catch (Exception e) {
            Throwable cause = e;
            while (cause != null) {
                if (cause instanceof java.net.ConnectException) {
                    return ResponseEntity
                            .status(HttpStatus.SERVICE_UNAVAILABLE)
                            .body("RabbitMQ service is down");
                }
                cause = cause.getCause();
            }

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body("Internal service error "+e.getMessage());
        }
        
        
        
    }
    
}
