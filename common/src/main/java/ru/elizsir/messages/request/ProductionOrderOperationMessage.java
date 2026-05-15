package ru.elizsir.messages.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.messages.BaseMessage;

import java.util.UUID;

@SuperBuilder
@Getter
@NoArgsConstructor
public class ProductionOrderOperationMessage extends BaseMessage {
    UUID carModelId;
    UUID wheelsId;
    UUID transmissionId;
    UUID rudderId;
    UUID interiorId;
    String color;
    UUID orderId;
}