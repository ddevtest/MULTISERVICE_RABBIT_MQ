package com.example.payment;



import java.io.Serializable;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
public class OrderPaidEvent implements Serializable {

    private static final long serialVersionUID = 1L;
    private Long orderId;
    private String paymentId;
    private String eventType;
    private Long paidAt = System.currentTimeMillis();
    private String method; 
}
