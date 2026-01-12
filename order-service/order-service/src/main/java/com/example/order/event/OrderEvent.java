package com.example.order.event;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
public class OrderEvent implements Serializable {

    private static final long serialVersionUID = 1L;
    private Long orderId;
    private String eventType;
    private String payload;
}
