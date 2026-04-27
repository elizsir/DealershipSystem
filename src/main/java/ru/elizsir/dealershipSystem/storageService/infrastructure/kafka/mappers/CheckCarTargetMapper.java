package ru.elizsir.dealershipSystem.storageService.infrastructure.kafka.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.storageService.infrastructure.kafka.messages.CheckCarTargetMessage;

@Component
@AllArgsConstructor
public class CheckCarTargetMapper {
    private final ObjectMapper objectMapper;

    public CheckCarTargetMessage toMessage(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, CheckCarTargetMessage.class);
    }
}