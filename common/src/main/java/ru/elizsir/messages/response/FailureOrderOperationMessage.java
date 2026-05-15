package ru.elizsir.messages.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.messages.BaseMessage;

import java.util.UUID;

@SuperBuilder
@Getter
@NoArgsConstructor
public class FailureOrderOperationMessage extends BaseMessage {
    UUID orderId;
    String comment;
    String orderType;
}