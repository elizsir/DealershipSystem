package ru.elizsir.application.mapping;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.elizsir.domain.entities.orders.orderStates.*;
import ru.elizsir.domain.enums.CarColor;
import ru.elizsir.domain.exceptions.DomainValidationException;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper create(){
        ModelMapper mapper = new ModelMapper();

        mapper.addConverter( ctx -> {
            String state = ctx.getSource().toUpperCase();

            return switch (state) {
                case "APPROVE" -> new ApprovedOrderState();
                case "AWAIT_PAYMENT" -> new AwaitPaymentOrderState();
                case "CANCEL" -> new CancelledOrderState();
                case "COMPLETE" -> new CompletedOrderState();
                case "CREATE" -> new CreatedOrderState();
                case "PAID" -> new PaidOrderState();
                case "READY" -> new ReadyOrderState();
                default -> throw new DomainValidationException("OrderState is incorrect");
            };
        }, String.class, BaseOrderState.class);

        mapper.addConverter( ctx -> {
            BaseOrderState state = ctx.getSource();

            return switch (state) {
                case ApprovedOrderState approvedOrderState -> "APPROVE";
                case AwaitPaymentOrderState awaitPaymentOrderState -> "AWAIT_PAYMENT";
                case CancelledOrderState cancelledOrderState -> "CANCEL";
                case CompletedOrderState completedOrderState -> "COMPLETE";
                case CreatedOrderState createdOrderState -> "CREATE";
                case PaidOrderState paidOrderState -> "PAID";
                case ReadyOrderState readyOrderState -> "READY";
                case null, default -> throw new DomainValidationException("OrderState is incorrect");
            };
        }, BaseOrderState.class, String.class);

        mapper.addConverter(ctx -> {
            try {
                return CarColor.valueOf(ctx.getSource().toUpperCase());
            }
            catch(Exception e){
                throw new DomainValidationException("Car color is incorrect");
            }
        }, String.class, CarColor.class);

        return mapper;
    }
}