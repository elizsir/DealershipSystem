package ru.elizsir.messages;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Getter
@SuperBuilder
@NoArgsConstructor
public abstract class BaseMessage{
    protected UUID traceId;
}