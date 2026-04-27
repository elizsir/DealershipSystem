package ru.elizsir.dealershipSystem.storageService.application.mapping;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.elizsir.dealershipSystem.storageService.domain.enums.*;
import ru.elizsir.dealershipSystem.storageService.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Cost;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.EngineCapacity;
import ru.elizsir.dealershipSystem.storageService.domain.valueObjects.Power;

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

        mapper.addConverter(ctx -> new Cost(ctx.getSource()), Double.class, Cost.class);
        mapper.addConverter(ctx -> new EngineCapacity(ctx.getSource()), Integer.class, EngineCapacity.class);
        mapper.addConverter(ctx -> new Power(ctx.getSource()), Integer.class, Power.class);
        return mapper;
    }
}