package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.senders;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.mappers.Mapper;
import ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.messages.requests.BaseRequestMessage;

@AllArgsConstructor
@Component
public class SenderToStorage implements Sender{
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic = "storage-service";
    private final Mapper mapper;

    public void send(BaseRequestMessage message) throws JsonProcessingException {
        kafkaTemplate.send(topic, mapper.toJson(message));
    }
}