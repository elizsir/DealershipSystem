package ru.elizsir.infrastructure.kafka.consumers.handlers.events;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class OrderEventHandlerChainConfig {
    private final CheckOrderCarHandler checkOrderCarHandler;
    private final AssemblingProductionCarHandler assemblingProductionCarHandler;
    private final AssemblingStockCarHandler assemblingStockCarHandler;
    private final CheckTestDriveCarHandler checkTestDriveCarHandler;
    private final CheckSparePartsHandler checkSparePartsHandler;

    @Bean(name = "storageEventHandlerChain")
    public StorageEventHandler createEventHandlerChain(){
        checkOrderCarHandler
                .setNext(assemblingProductionCarHandler)
                .setNext(checkTestDriveCarHandler)
                .setNext(checkSparePartsHandler)
                .setNext(assemblingStockCarHandler);

        return checkOrderCarHandler;
    }
}
