package ru.elizsir.dealershipSystem.application.mapping;

import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.domain.entities.orders.orderStates.*;
import ru.elizsir.dealershipSystem.domain.enums.*;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.domain.valueObjects.Power;

import java.awt.*;

public class ModelMapperConfig {
    public static ModelMapper create(){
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
                return Body.valueOf(ctx.getSource().toUpperCase());
            }
            catch (Exception e){
                throw new DomainValidationException("Body is incorrect");
            }
        }, String.class, Body.class);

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
                return SparePartCategory.valueOf(ctx.getSource().toUpperCase());
            }
            catch (Exception e){
                throw new DomainValidationException("SparePartCategory is incorrect");
            }
        }, String.class, SparePartCategory.class);

        mapper.addConverter(ctx -> {
            try{
                return OrderTarget.valueOf(ctx.getSource().toUpperCase());
            }
            catch (Exception e){
                throw new DomainValidationException("SparePartCategory is incorrect");
            }
        }, String.class, OrderTarget.class);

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

            switch (state){
                case "APPROVE" : return new ApprovedOrderState();
                case "AWAIT_PAYMENT" : return new AwaitPaymentOrderState();
                case "CANCEL" : return new CancelledOrderState();
                case "COMPLETE" : return new CompletedOrderState();
                case "CREATE" : return new CreatedOrderState();
                case "PAID" : return new PaidOrderState();
                case "READY" : return new ReadyOrderState();
                default: throw new DomainValidationException("OrderState is incorrect");
            }
        }, String.class, BaseOrderState.class);

        mapper.addConverter( ctx -> {
            BaseOrderState state = ctx.getSource();

                if (state instanceof ApprovedOrderState)
                {
                    return "APPROVE";
                }
                else if (state instanceof AwaitPaymentOrderState)
                {
                    return "AWAIT_PAYMENT";
                }
                else if (state instanceof CancelledOrderState)
                {
                    return "CANCEL";
                }
                else if (state instanceof CompletedOrderState)
                {
                    return "COMPLETE" ;
                }
                else if (state instanceof CreatedOrderState)
                {
                    return "CREATE";
                }
                else if (state instanceof PaidOrderState)
                {
                    return "PAID";
                }
                else if (state instanceof ReadyOrderState){
                    return "READY";
                }
                else{
                    throw new DomainValidationException("OrderState is incorrect");
                }
        }, BaseOrderState.class, String.class);

        mapper.addConverter(ctx -> new Cost(ctx.getSource()), Double.class, Cost.class);
        mapper.addConverter(ctx -> new EngineCapacity(ctx.getSource()), Integer.class, EngineCapacity.class);
        mapper.addConverter(ctx -> new Power(ctx.getSource()), Integer.class, Power.class);
        mapper.addConverter(ctx -> {
            int[] color = ctx.getSource();

            if (color.length != 3){
                throw new DomainValidationException("Color must has 3 arguments");
            }

            return new Color(color[0], color[1], color[2]);
        }, int[].class, Color.class);

        return mapper;
    }
}