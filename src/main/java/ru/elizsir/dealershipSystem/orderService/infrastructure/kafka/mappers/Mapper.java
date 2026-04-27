package ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.orderService.infrastructure.kafka.messages.requests.BaseRequestMessage;

@AllArgsConstructor
@Component
public class Mapper {
    private final ObjectMapper objectMapper;
    public String toJson(BaseRequestMessage message)throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }
}