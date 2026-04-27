package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.listeners;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StorageServiceListener implements Listener{
    @KafkaListener(topics = "storage-service")
    public void listen(String json){

    }
}