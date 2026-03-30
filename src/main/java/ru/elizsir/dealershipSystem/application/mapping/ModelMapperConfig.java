package ru.elizsir.dealershipSystem.application.mapping;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.*;
import ru.elizsir.dealershipSystem.domain.enums.*;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.awt.*;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper create(){
        ModelMapper mapper = new ModelMapper();

        mapper.addConverter(ctx -> {
            try {
                return Fuel.valueOf(ctx.getSource().toUpperCase());
            } catch (Exception e){
                throw new DomainValidationException("Fuel is incorrect");
            }
        }, String.class, Fuel.class);

        mapper.addConverter(ctx -> {
            try {
                return VehicleDrive.valueOf(ctx.getSource().toUpperCase());
            }
            catch(Exception e){
                throw new DomainValidationException("VehicleDrive is incorrect");
            }
        }, String.class, VehicleDrive.class);

        mapper.addConverter(ctx -> {
            try {
                return CarColor.valueOf(ctx.getSource().toUpperCase());
            }
            catch(Exception e){
                throw new DomainValidationException("Car color is incorrect");
            }
        }, String.class, CarColor.class);

        mapper.addConverter(ctx -> {
            try {
                return Body.valueOf(ctx.getSource().toUpperCase());
            }
            catch (Exception e){
                throw new DomainValidationException("Body is incorrect");
            }
        }, String.class, Body.class);

        mapper.addConverter(ctx -> {
            try {
                return UserRole.valueOf(ctx.getSource().toUpperCase());
            }
            catch (Exception e){
                throw new DomainValidationException("User role is incorrect");
            }
        }, String.class, UserRole.class);

        mapper.addConverter(ctx -> {
            try{
                return CarTarget.valueOf(ctx.getSource().toUpperCase());
            } catch(Exception e)
            {
                throw new DomainValidationException("CarTarget is incorrect");
            }
        }, String.class, CarTarget.class);

        mapper.addConverter(ctx -> {
            try{
                return OrderTarget.valueOf(ctx.getSource().toUpperCase());
            } catch(Exception e)
            {
                throw new DomainValidationException("Order Target is incorrect");
            }
        }, String.class, OrderTarget.class);

        mapper.addConverter(ctx -> {
            try{
                return SparePartCategory.valueOf(ctx.getSource().toUpperCase());
            }
            catch (Exception e){
                throw new DomainValidationException("SparePartCategory is incorrect");
            }
        }, String.class, SparePartCategory.class);

        mapper.addConverter(ctx -> {
            try{
                return UserRole.valueOf(ctx.getSource().toUpperCase());
            }
            catch (Exception e){
                throw new DomainValidationException("UserRole is incorrect");
            }
        }, String.class, UserRole.class);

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

        mapper.addConverter(ctx -> new Cost(ctx.getSource()), Double.class, Cost.class);
        mapper.addConverter(ctx -> new EngineCapacity(ctx.getSource()), Integer.class, EngineCapacity.class);
        mapper.addConverter(ctx -> new Power(ctx.getSource()), Integer.class, Power.class);
        return mapper;
    }
}