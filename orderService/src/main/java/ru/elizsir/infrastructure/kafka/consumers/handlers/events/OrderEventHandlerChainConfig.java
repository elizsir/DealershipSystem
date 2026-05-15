package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class OrderEventHandlerChainConfig {
    private final CancelOrderHandler cancelOrderHandler;
    private final ReadyOrderHandler readyOrderHandler;
    private final CancelTestDriveHandler cancelTestDriveHandler;

    @Bean(name = "orderEventHandlerChain")
    public OrderEventHandler createEventHandlerChain(){
        cancelOrderHandler
                .setNext(readyOrderHandler)
                .setNext(cancelTestDriveHandler);

        return cancelOrderHandler;
    }
}
