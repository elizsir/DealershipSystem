package ru.elizsir.dealershipSystem.storageService.infrastructure.kafka.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.storageService.infrastructure.kafka.messages.UpdateCarTargetMessage;

@Component
@AllArgsConstructor
public class UpdateCarTargetMapper {
    private final ObjectMapper objectMapper;

    public  UpdateCarTargetMessage toMessage(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, UpdateCarTargetMessage.class);
    }
}