package ru.elizsir.messages.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.elizsir.messages.BaseMessage;

import java.util.UUID;

@SuperBuilder
@Getter
@NoArgsConstructor
public class FailureTestDriveOperationMessage extends BaseMessage {
    UUID orderId;
    String exception;
    String comment;
}
