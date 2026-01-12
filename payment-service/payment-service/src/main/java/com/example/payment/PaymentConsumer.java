package com.example.payment;

import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;

@Service
public class PaymentConsumer {

    private final RabbitTemplate rabbitTemplate;

    private static final int MAX_RETRY = 3;
    private final PaymentProducer paymentProducer;
    private static final Map<Integer, String> RETRY_MAP = 
    Map.of(
        1, "5s",
        2, "30s",
        3, "5m"
    );
    

    public PaymentConsumer(PaymentProducer paymentProducer, RabbitTemplate rabbitTemplate){
        this.paymentProducer = paymentProducer;
        this.rabbitTemplate = rabbitTemplate;
    }

    
    @RabbitListener(
        queues = "payment.queue",
        containerFactory = "manualAckContainerFactory")
    public void handleOrderCreated(
        OrderEvent orderEvent,
        Channel channel,
        Message message
    ) throws Exception  {
        long tag = message.getMessageProperties().getDeliveryTag();

        //get retry count
        Integer retryCount = (Integer) message.getMessageProperties()
        .getHeaders()
        .getOrDefault("x-retry-count", 0);

        boolean isPaid = true;
        int httpStatus = 200;
        try {
            System.out.println("Processing payment for order "+orderEvent.getOrderId()+" retry= "+retryCount);

            // simulate failure
            if (false){ //orderEvent.getOrderId() % 2 == 0
                // use this if you want demonstrade fail process and you want this message to be re queue
                System.out.println("Processing payment failed for order "+orderEvent.getOrderId());
                // channel.basicAck(tag, false);
                isPaid = false;

                // make it error 5xx from api gateway
                httpStatus = 503;
                throw new RuntimeException("Payment Failed");
            }

            // success
            channel.basicAck(tag, false);
            // this create order-paid that goes to email queue
            paymentProducer.publishOrderPaid(orderEvent.getOrderId());
            System.out.println("Payment process finished for order "+orderEvent.getOrderId());
        } catch (Exception e) {

            // if Processing payment succeed but get error from publish Order Paid
            if (isPaid) {
                System.out.println("Failed publish order paid to email queue for order "+orderEvent.getOrderId()+" error: "+e.getMessage());
                channel.basicNack(tag, false, false);
            }

            // only retry when below max retry
            if(retryCount < MAX_RETRY){

                if (httpStatus >400 && httpStatus < 500) {
                    System.out.println("Payment failed bad request for order "+orderEvent.getOrderId());
                    // Send to DLQ, no need to retry
                    channel.basicNack(tag, false, false);
                    return;
                }

                if (httpStatus >= 500){
                    System.out.println("Payment failed API payment gateway error for order "+orderEvent.getOrderId());
                    // send to retry
                    retryCount++;
                    sendToRetry(message, retryCount, orderEvent);
                    channel.basicAck(tag, false); // ✅ IMPORTANT
                    return;
                }

                System.out.println("Retrying payment for order "+orderEvent.getOrderId());

                // increment the retry count
                // message.getMessageProperties().getHeaders().put("x-retry-count", retryCount+1);

                // AMQP.BasicProperties newProps = 
                //         new AMQP.BasicProperties().builder()
                //                 .headers(message.getMessageProperties().getHeaders())
                //                 .contentType(message.getMessageProperties().getContentType())
                //                 .contentEncoding(message.getMessageProperties().getContentEncoding())
                //                 .deliveryMode(2) // persistence (message stored on disk) , 1 message stored in memory only
                //                 .build();

                // // re-publish message 
                // channel.basicPublish(
                //     message.getMessageProperties().getReceivedExchange(), 
                //     message.getMessageProperties().getReceivedRoutingKey(),
                //     newProps,
                //     message.getBody());

                // // ACK original message
                // channel.basicAck(tag, false);
            }else {
                System.out.println("Max retry reached, sending to DLQ for order: "+orderEvent.getOrderId());
                
                // Send to DLQ
                channel.basicNack(tag, false, false);
            }
        }
    }


    private void sendToRetry(Message original, int retryCount, OrderEvent orderEvent) { 
        System.out.println("Retry payment for order "+orderEvent.getOrderId()+" with retry count "+retryCount);
        String internvalName = RETRY_MAP.get(retryCount);
        System.out.println("routing key payment.retry."+internvalName);
        try {
            rabbitTemplate.convertAndSend(
            "payment.dlx",
            "payment.retry."+internvalName, // routing key must match with rabbit config file
            orderEvent,
            msg -> {
                copyHeaders(original, msg);
                msg.getMessageProperties().getHeaders()
                .put("x-retry-count", retryCount);
                return msg;
            }
        );
        } catch (Exception e) {
           e.printStackTrace();
        }
        
    }

private void copyHeaders(Message from, Message to) {
    to.getMessageProperties().getHeaders()
        .putAll(from.getMessageProperties().getHeaders());
}

}
